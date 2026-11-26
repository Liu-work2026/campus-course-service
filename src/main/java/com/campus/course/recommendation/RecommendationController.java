package com.campus.course.recommendation;

import com.campus.course.common.ApiResponse;
import com.campus.course.course.CourseEntity;
import com.campus.course.course.CourseService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final CourseService courseService;

    public RecommendationController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/hot")
    public ApiResponse<List<CourseEntity>> hot(@RequestParam(defaultValue = "6") int limit) {
        return ApiResponse.success(courseService.hot(limit));
    }
}
