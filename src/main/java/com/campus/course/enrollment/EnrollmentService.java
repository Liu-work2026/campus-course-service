package com.campus.course.enrollment;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.campus.course.common.BusinessException;
import com.campus.course.course.CourseEntity;
import com.campus.course.course.CourseMapper;
import java.util.Collections;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentMapper enrollmentMapper;
    private final CourseMapper courseMapper;

    public EnrollmentService(EnrollmentMapper enrollmentMapper, CourseMapper courseMapper) {
        this.enrollmentMapper = enrollmentMapper;
        this.courseMapper = courseMapper;
    }

    @Transactional
    public EnrollmentEntity enroll(long userId, long courseId) {
        CourseEntity course = courseMapper.selectForUpdate(courseId);
        if (course == null || course.getStatus() == null || course.getStatus() != 1) {
            throw new BusinessException(409, "course is not open for enrollment");
        }

        long existing = enrollmentMapper.selectCount(
                Wrappers.<EnrollmentEntity>lambdaQuery()
                        .eq(EnrollmentEntity::getUserId, userId)
                        .eq(EnrollmentEntity::getCourseId, courseId)
        );
        if (existing > 0) {
            throw new BusinessException(409, "duplicate enrollment");
        }

        long enrolled = enrollmentMapper.selectCount(
                Wrappers.<EnrollmentEntity>lambdaQuery()
                        .eq(EnrollmentEntity::getCourseId, courseId)
        );
        if (enrolled >= course.getCapacity()) {
            throw new BusinessException(409, "course is full");
        }

        EnrollmentEntity enrollment = new EnrollmentEntity();
        enrollment.setUserId(userId);
        enrollment.setCourseId(courseId);
        try {
            enrollmentMapper.insert(enrollment);
        } catch (DuplicateKeyException exception) {
            throw new BusinessException(409, "duplicate enrollment");
        }
        return enrollment;
    }

    @Transactional
    public void drop(long userId, long courseId) {
        int deleted = enrollmentMapper.delete(
                Wrappers.<EnrollmentEntity>lambdaQuery()
                        .eq(EnrollmentEntity::getUserId, userId)
                        .eq(EnrollmentEntity::getCourseId, courseId)
        );
        if (deleted == 0) {
            throw new BusinessException(404, "enrollment not found");
        }
    }

    public List<CourseEntity> listMine(long userId) {
        List<Long> courseIds = enrollmentMapper.selectList(
                Wrappers.<EnrollmentEntity>lambdaQuery()
                        .eq(EnrollmentEntity::getUserId, userId)
                        .orderByDesc(EnrollmentEntity::getCreatedAt)
        ).stream().map(EnrollmentEntity::getCourseId).toList();

        if (courseIds.isEmpty()) {
            return Collections.emptyList();
        }
        return courseMapper.selectBatchIds(courseIds);
    }
}
