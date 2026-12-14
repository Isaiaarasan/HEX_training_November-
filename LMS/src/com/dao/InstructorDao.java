package com.dao;

import com.dto.CourseDto;

import java.util.List;

public interface InstructorDao {
    List<CourseDto> getInstructorCourses(String username);
    void updateProfile(String username, String email, String contact);
}
