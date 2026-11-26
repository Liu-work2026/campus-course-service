package com.campus.course.course;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.course.common.BusinessException;
import com.campus.course.common.PageResult;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CourseService {

    private final CourseMapper courseMapper;
    private final CourseCategoryMapper categoryMapper;

    public CourseService(CourseMapper courseMapper, CourseCategoryMapper categoryMapper) {
        this.courseMapper = courseMapper;
        this.categoryMapper = categoryMapper;
    }

    public PageResult<CourseEntity> list(
            long page,
            long size,
            String keyword,
            Long categoryId,
            Integer status
    ) {
        IPage<CourseEntity> result = courseMapper.selectPage(
                Page.of(page, size),
                Wrappers.<CourseEntity>lambdaQuery()
                        .like(StringUtils.isNotBlank(keyword), CourseEntity::getName, keyword)
                        .eq(categoryId != null, CourseEntity::getCategoryId, categoryId)
                        .eq(status != null, CourseEntity::getStatus, status)
                        .orderByDesc(CourseEntity::getCreatedAt)
                        .orderByAsc(CourseEntity::getId)
        );
        return new PageResult<>(result.getTotal(), result.getCurrent(), result.getSize(), result.getRecords());
    }

    public CourseEntity get(long id) {
        CourseEntity course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException(404, "course not found");
        }
        return course;
    }

    public List<CourseEntity> hot(int limit) {
        return courseMapper.selectHot(Math.max(1, Math.min(limit, 20)));
    }

    public CourseEntity create(CourseCommand command) {
        validateCategory(command.categoryId());
        CourseEntity course = toEntity(command);
        courseMapper.insert(course);
        return course;
    }

    public CourseEntity update(long id, CourseCommand command) {
        get(id);
        validateCategory(command.categoryId());
        CourseEntity course = toEntity(command);
        course.setId(id);
        courseMapper.updateById(course);
        return get(id);
    }

    private void validateCategory(long categoryId) {
        if (categoryMapper.selectById(categoryId) == null) {
            throw new BusinessException(400, "course category does not exist");
        }
    }

    private CourseEntity toEntity(CourseCommand command) {
        CourseEntity course = new CourseEntity();
        course.setCategoryId(command.categoryId());
        course.setName(command.name());
        course.setSummary(command.summary());
        course.setDescription(command.description());
        course.setTeacherName(command.teacherName());
        course.setCapacity(command.capacity());
        course.setStatus(command.status());
        return course;
    }

    public record CourseCommand(
            Long categoryId,
            String name,
            String summary,
            String description,
            String teacherName,
            Integer capacity,
            Integer status
    ) {
    }
}
