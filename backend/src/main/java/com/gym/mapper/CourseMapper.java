package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CourseMapper extends BaseMapper<Course> {

    @Select("SELECT c.*, e.name as coach_name, " +
            "(SELECT COUNT(*) FROM enrollment en WHERE en.course_id = c.id AND en.status = 'ENROLLED') as enrolled_count " +
            "FROM course c LEFT JOIN employee e ON c.coach_id = e.id")
    java.util.List<Course> selectListWithDetails();
}
