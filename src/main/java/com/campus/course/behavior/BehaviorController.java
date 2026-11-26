package com.campus.course.behavior;

import com.campus.course.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/behaviors")
public class BehaviorController {

    private final BehaviorService behaviorService;

    public BehaviorController(BehaviorService behaviorService) {
        this.behaviorService = behaviorService;
    }

    @PostMapping
    public ApiResponse<BehaviorEntity> record(
            @Valid @RequestBody BehaviorRequest request,
            HttpServletRequest servletRequest
    ) {
        long userId = (long) servletRequest.getAttribute("authUserId");
        return ApiResponse.success(
                behaviorService.record(userId, request.courseId(), request.behaviorType())
        );
    }

    public record BehaviorRequest(
            @NotNull(message = "courseId is required") Long courseId,
            @NotBlank(message = "behaviorType is required") String behaviorType
    ) {
    }
}
