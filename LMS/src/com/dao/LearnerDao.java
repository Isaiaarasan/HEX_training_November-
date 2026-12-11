
package com.dao;

import com.dto.CourseDto;

import java.util.List;
import java.util.Map;

public interface LearnerDao {

    Map<String, List<CourseDto>> viewCoursesByInstructorV1();

    List<CourseDto> getEnrolledCourses(String username);
}
