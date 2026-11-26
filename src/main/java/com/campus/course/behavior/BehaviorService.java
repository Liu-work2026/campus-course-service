package com.campus.course.behavior;

import com.campus.course.common.BusinessException;
import com.campus.course.course.CourseService;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class BehaviorService {

    private static final Set<String> ALLOWED_TYPES = Set.of("VIEW", "FAVORITE");
    private final BehaviorMapper behaviorMapper;
    private final CourseService courseService;

    public BehaviorService(BehaviorMapper behaviorMapper, CourseService courseService) {
        this.behaviorMapper = behaviorMapper;
        this.courseService = courseService;
    }

    public BehaviorEntity record(long userId, long courseId, String behaviorType) {
        if (!ALLOWED_TYPES.contains(behaviorType)) {
            throw new BusinessException(400, "behavior type must be VIEW or FAVORITE");
        }
        courseService.get(courseId);

        BehaviorEntity behavior = new BehaviorEntity();
        behavior.setUserId(userId);
        behavior.setCourseId(courseId);
        behavior.setBehaviorType(behaviorType);
        behaviorMapper.insert(behavior);
        return behavior;
    }
}
