package com.dao;

import com.dto.CourseDto;
import com.dto.LearnerDto;

import java.util.List;

public interface AdminDao {
    List<CourseDto> getCourseInfo();

    List<LearnerDto> getLearnerInfo();

    List<CourseDto> getCourseInfoByDepartment();

    List<CourseDto> getCourseInfoWithSorting();
}
