package com.campus.course.enrollment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.campus.course.common.BusinessException;
import com.campus.course.course.CourseEntity;
import com.campus.course.course.CourseMapper;
import org.junit.jupiter.api.Test;

class EnrollmentServiceTest {

    @Test
    void rejectsDuplicateEnrollment() {
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        CourseMapper courseMapper = mock(CourseMapper.class);
        CourseEntity course = new CourseEntity();
        course.setId(1L);
        course.setStatus(1);
        course.setCapacity(30);
        when(courseMapper.selectForUpdate(1L)).thenReturn(course);
        when(enrollmentMapper.selectCount(any())).thenReturn(1L);

        EnrollmentService service = new EnrollmentService(enrollmentMapper, courseMapper);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.enroll(2L, 1L)
        );
        assertEquals("duplicate enrollment", exception.getMessage());
    }

    @Test
    void rejectsEnrollmentWhenCourseIsFull() {
        EnrollmentMapper enrollmentMapper = mock(EnrollmentMapper.class);
        CourseMapper courseMapper = mock(CourseMapper.class);
        CourseEntity course = new CourseEntity();
        course.setId(1L);
        course.setStatus(1);
        course.setCapacity(1);
        when(courseMapper.selectForUpdate(1L)).thenReturn(course);
        when(enrollmentMapper.selectCount(any())).thenReturn(0L, 1L);

        EnrollmentService service = new EnrollmentService(enrollmentMapper, courseMapper);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> service.enroll(2L, 1L)
        );
        assertEquals("course is full", exception.getMessage());
    }
}
