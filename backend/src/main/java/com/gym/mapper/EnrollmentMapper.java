package com.gym.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gym.entity.Enrollment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface EnrollmentMapper extends BaseMapper<Enrollment> {

    @Select("SELECT en.*, m.name as member_name, c.name as course_name " +
            "FROM enrollment en " +
            "LEFT JOIN member m ON en.member_id = m.id " +
            "LEFT JOIN course c ON en.course_id = c.id " +
            "ORDER BY en.create_time DESC")
    List<Enrollment> selectListWithDetails();

    @Select("SELECT COUNT(*) FROM enrollment WHERE course_id = #{courseId} AND status = 'ENROLLED'")
    int countEnrolledByCourseId(Long courseId);
}
