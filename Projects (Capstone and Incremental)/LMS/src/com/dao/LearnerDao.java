package com.dao;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;

import java.util.List;
import java.util.Map;

public interface LearnerDao {
    Map<String, List<CourseDto>> viewCoursesByInstructorV1();

    List<CourseInstructorStatDto> viewCoursesByInstructorV2();

    List<CourseDto> getAvailableCourses();

    int getLearnerIdByUsername(String username);

    void enrollInCourse(int learnerId, int courseId, double amountPaid, String coupon);

    List<CourseDto> getEnrolledCourses(int learnerId);
}
