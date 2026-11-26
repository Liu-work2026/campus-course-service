package com.campus.course.enrollment;

import com.campus.course.common.ApiResponse;
import com.campus.course.course.CourseEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ApiResponse<EnrollmentEntity> enroll(
            @Valid @RequestBody EnrollmentRequest request,
            HttpServletRequest servletRequest
    ) {
        long userId = (long) servletRequest.getAttribute("authUserId");
        return ApiResponse.success(enrollmentService.enroll(userId, request.courseId()));
    }

    @DeleteMapping("/{courseId}")
    public ApiResponse<Void> drop(
            @PathVariable long courseId,
            HttpServletRequest servletRequest
    ) {
        long userId = (long) servletRequest.getAttribute("authUserId");
        enrollmentService.drop(userId, courseId);
        return ApiResponse.success(null);
    }

    @GetMapping("/my")
    public ApiResponse<List<CourseEntity>> myCourses(HttpServletRequest servletRequest) {
        long userId = (long) servletRequest.getAttribute("authUserId");
        return ApiResponse.success(enrollmentService.listMine(userId));
    }

    public record EnrollmentRequest(@NotNull(message = "courseId is required") Long courseId) {
    }
}
