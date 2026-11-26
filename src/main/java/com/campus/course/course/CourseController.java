package com.campus.course.course;

import com.campus.course.common.ApiResponse;
import com.campus.course.common.BusinessException;
import com.campus.course.common.PageResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/courses")
    public ApiResponse<PageResult<CourseEntity>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status
    ) {
        long safePage = Math.max(1, page);
        long safeSize = Math.max(1, Math.min(size, 50));
        return ApiResponse.success(courseService.list(
                safePage, safeSize, keyword, categoryId, status
        ));
    }

    @GetMapping("/courses/{id}")
    public ApiResponse<CourseEntity> detail(@PathVariable long id) {
        return ApiResponse.success(courseService.get(id));
    }

    @PostMapping("/admin/courses")
    public ApiResponse<CourseEntity> create(
            @Valid @RequestBody CourseRequest request,
            HttpServletRequest servletRequest
    ) {
        requireAdmin(servletRequest);
        return ApiResponse.success(courseService.create(request.toCommand()));
    }

    @PutMapping("/admin/courses/{id}")
    public ApiResponse<CourseEntity> update(
            @PathVariable long id,
            @Valid @RequestBody CourseRequest request,
            HttpServletRequest servletRequest
    ) {
        requireAdmin(servletRequest);
        return ApiResponse.success(courseService.update(id, request.toCommand()));
    }

    private void requireAdmin(HttpServletRequest request) {
        if (!"ADMIN".equals(request.getAttribute("authRole"))) {
            throw new BusinessException(403, "administrator permission required");
        }
    }

    public record CourseRequest(
            @NotNull(message = "categoryId is required") Long categoryId,
            @NotBlank(message = "course name is required") String name,
            String summary,
            String description,
            @NotBlank(message = "teacher name is required") String teacherName,
            @NotNull(message = "capacity is required")
            @Min(value = 1, message = "capacity must be positive")
            @Max(value = 1000, message = "capacity must not exceed 1000") Integer capacity,
            @NotNull(message = "status is required")
            @Min(value = 0, message = "status must be 0 or 1")
            @Max(value = 1, message = "status must be 0 or 1") Integer status
    ) {
        CourseService.CourseCommand toCommand() {
            return new CourseService.CourseCommand(
                    categoryId, name, summary, description, teacherName, capacity, status
            );
        }
    }
}
