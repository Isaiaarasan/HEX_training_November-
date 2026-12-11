
package com.dao;

import com.dto.CourseDto;
import com.dto.LearnerDto;
import com.dto.InstructorDto;
import com.model.Instructor;

import java.util.List;

public interface AdminDao {

    List<CourseDto> getCourseInfo();

    List<LearnerDto> getLearnerInfo();

    List<CourseDto> getCourseInfoByDepartment();

    List<CourseDto> getCourseInfoWithSorting();

    void onboardInstructor(Instructor instructor);

    List<InstructorDto> getInstructorInfo();
}
