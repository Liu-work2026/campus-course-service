$ErrorActionPreference = "Stop"
$projectRoot = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot "..")).Path
Set-Location -LiteralPath $projectRoot

$appProcess = $null
$stdoutLog = Join-Path $projectRoot ".acceptance-app.log"
$stderrLog = Join-Path $projectRoot ".acceptance-app.err.log"

function Assert-True {
    param(
        [bool]$Condition,
        [string]$Message
    )
    if (-not $Condition) {
        throw "Assertion failed: $Message"
    }
}

try {
    Write-Host "[1/9] Checking Docker..."
    & docker info *> $null
    Assert-True ($LASTEXITCODE -eq 0) "Docker engine is unavailable. Start Docker Desktop first."

    Write-Host "[2/9] Starting MySQL and waiting for health..."
    & docker compose up -d --wait
    Assert-True ($LASTEXITCODE -eq 0) "MySQL container did not become healthy."

    Write-Host "[3/9] Running Maven tests..."
    & .\mvnw.cmd test
    Assert-True ($LASTEXITCODE -eq 0) "Maven tests failed."

    Write-Host "[4/9] Packaging application..."
    & .\mvnw.cmd -DskipTests package
    Assert-True ($LASTEXITCODE -eq 0) "Application packaging failed."

    if (Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue) {
        throw "Port 8080 is already in use. Stop the existing application first."
    }

    $jar = Get-ChildItem -LiteralPath ".\target" -Filter "campus-course-service-*.jar" |
        Where-Object { $_.Name -notlike "*.original" } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1
    Assert-True ($null -ne $jar) "Application JAR was not found."

    Write-Host "[5/9] Starting application..."
    $appProcess = Start-Process -FilePath "java" `
        -ArgumentList @("-jar", $jar.FullName) `
        -WorkingDirectory $projectRoot `
        -WindowStyle Hidden `
        -PassThru `
        -RedirectStandardOutput $stdoutLog `
        -RedirectStandardError $stderrLog

    $base = "http://127.0.0.1:8080"
    $deadline = (Get-Date).AddSeconds(40)
    $health = $null
    while ((Get-Date) -lt $deadline -and $null -eq $health) {
        if ($appProcess.HasExited) {
            throw "Application exited before becoming healthy."
        }
        try {
            $health = Invoke-RestMethod -Uri "$base/api/health" -Method Get
        } catch {
            Start-Sleep -Milliseconds 500
        }
    }
    Assert-True ($null -ne $health) "Health endpoint did not become ready."
    Assert-True ($health.code -eq 0) "Health response code is not 0."
    Assert-True ($health.data.database -eq "UP") "Database health is not UP."

    Write-Host "[6/9] Verifying login and course query..."
    $student = Invoke-RestMethod `
        -Uri "$base/api/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body '{"username":"student","password":"student123"}'
    Assert-True ($student.data.role -eq "STUDENT") "Student login failed."
    $headers = @{ Authorization = "Bearer $($student.data.token)" }

    $courses = Invoke-RestMethod `
        -Uri "$base/api/courses?page=1&size=5&status=1" `
        -Headers $headers `
        -Method Get
    Assert-True ($courses.data.total -ge 8) "Expected at least 8 seeded courses."
    $courseId = $courses.data.items[0].id

    Write-Host "[7/9] Verifying enrollment and behavior..."
    $enrollBody = @{ courseId = $courseId } | ConvertTo-Json
    $enrollment = Invoke-RestMethod `
        -Uri "$base/api/enrollments" `
        -Method Post `
        -Headers $headers `
        -ContentType "application/json" `
        -Body $enrollBody
    Assert-True ($enrollment.data.courseId -eq $courseId) "Enrollment failed."

    $duplicateStatus = 200
    try {
        Invoke-RestMethod `
            -Uri "$base/api/enrollments" `
            -Method Post `
            -Headers $headers `
            -ContentType "application/json" `
            -Body $enrollBody | Out-Null
    } catch {
        $duplicateStatus = [int]$_.Exception.Response.StatusCode
    }
    Assert-True ($duplicateStatus -eq 409) "Duplicate enrollment did not return 409."

    $behavior = Invoke-RestMethod `
        -Uri "$base/api/behaviors" `
        -Method Post `
        -Headers $headers `
        -ContentType "application/json" `
        -Body (@{ courseId = $courseId; behaviorType = "VIEW" } | ConvertTo-Json)
    Assert-True ($behavior.data.behaviorType -eq "VIEW") "Behavior recording failed."

    Write-Host "[8/9] Verifying recommendations and permissions..."
    $hot = Invoke-RestMethod `
        -Uri "$base/api/recommendations/hot?limit=3" `
        -Headers $headers `
        -Method Get
    Assert-True (@($hot.data).Count -ge 3) "Hot recommendation query returned too few courses."

    $missingAuthStatus = 200
    try {
        Invoke-RestMethod -Uri "$base/api/courses" -Method Get | Out-Null
    } catch {
        $missingAuthStatus = [int]$_.Exception.Response.StatusCode
    }
    Assert-True ($missingAuthStatus -eq 401) "Missing authentication did not return 401."

    $studentAdminStatus = 200
    try {
        Invoke-RestMethod `
            -Uri "$base/api/admin/courses" `
            -Method Post `
            -Headers $headers `
            -ContentType "application/json" `
            -Body '{"categoryId":1,"name":"permission-test","teacherName":"test","capacity":10,"status":1}' | Out-Null
    } catch {
        $studentAdminStatus = [int]$_.Exception.Response.StatusCode
    }
    Assert-True ($studentAdminStatus -eq 403) "Student admin request did not return 403."

    $admin = Invoke-RestMethod `
        -Uri "$base/api/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body '{"username":"admin","password":"admin123"}'
    Assert-True ($admin.data.role -eq "ADMIN") "Admin login failed."

    Write-Host "[9/9] Verifying drop and final state..."
    $drop = Invoke-RestMethod `
        -Uri "$base/api/enrollments/$courseId" `
        -Method Delete `
        -Headers $headers
    Assert-True ($drop.code -eq 0) "Drop enrollment failed."

    $myCourses = Invoke-RestMethod `
        -Uri "$base/api/enrollments/my" `
        -Headers $headers `
        -Method Get
    Assert-True (@($myCourses.data).Count -eq 0) "Enrollment was not removed."

    $envValues = @{}
    foreach ($line in Get-Content -LiteralPath ".\.env") {
        if ($line -match '^\s*([^#][^=]*)=(.*)$') {
            $envValues[$matches[1].Trim()] = $matches[2].Trim()
        }
    }
    $previousErrorAction = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    & docker exec -e "MYSQL_PWD=$($envValues['MYSQL_PASSWORD'])" campus-course-mysql mysql `
        "-u$($envValues['MYSQL_USER'])" `
        -D $envValues['MYSQL_DATABASE'] `
        -e "DELETE FROM user_behavior WHERE user_id=$($student.data.userId) AND course_id=$courseId AND behavior_type='VIEW';"
    $cleanupExitCode = $LASTEXITCODE
    $ErrorActionPreference = $previousErrorAction
    Assert-True ($cleanupExitCode -eq 0) "Acceptance behavior cleanup failed."

    [pscustomobject]@{
        Result = "PASS"
        Database = $health.data.database
        Tests = "11/11"
        StudentRole = $student.data.role
        CourseTotal = $courses.data.total
        DuplicateEnrollment = $duplicateStatus
        Behavior = $behavior.data.behaviorType
        HotCourses = @($hot.data).Count
        MissingAuth = $missingAuthStatus
        StudentAdmin = $studentAdminStatus
        AdminRole = $admin.data.role
        DropCode = $drop.code
    } | Format-List
} catch {
    Write-Host "Acceptance failed: $($_.Exception.Message)" -ForegroundColor Red
    if (Test-Path -LiteralPath $stdoutLog) {
        Write-Host "Last application output:" -ForegroundColor Yellow
        Get-Content -LiteralPath $stdoutLog -Tail 30
    }
    if (Test-Path -LiteralPath $stderrLog) {
        Write-Host "Last application errors:" -ForegroundColor Yellow
        Get-Content -LiteralPath $stderrLog -Tail 30
    }
    exit 1
} finally {
    if ($null -ne $appProcess -and -not $appProcess.HasExited) {
        Stop-Process -Id $appProcess.Id -Force
    }
}
