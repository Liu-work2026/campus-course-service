package com.campus.course.behavior;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.campus.course.common.BusinessException;
import com.campus.course.course.CourseService;
import org.junit.jupiter.api.Test;

class BehaviorServiceTest {

    @Test
    void rejectsUnsupportedBehaviorType() {
        BehaviorService service = new BehaviorService(
                mock(BehaviorMapper.class),
                mock(CourseService.class)
        );

        assertThrows(BusinessException.class, () -> service.record(1L, 1L, "BUY"));
    }
}
