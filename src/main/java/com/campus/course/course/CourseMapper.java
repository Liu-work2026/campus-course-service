package com.campus.course.course;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CourseMapper extends BaseMapper<CourseEntity> {

    @Select("SELECT * FROM course WHERE id = #{id} FOR UPDATE")
    CourseEntity selectForUpdate(@Param("id") long id);

    @Select("""
            SELECT c.*
            FROM course c
            WHERE c.status = 1
            ORDER BY (SELECT COUNT(*) FROM enrollment e WHERE e.course_id = c.id) DESC,
                     c.id ASC
            LIMIT #{limit}
            """)
    List<CourseEntity> selectHot(@Param("limit") int limit);
}
