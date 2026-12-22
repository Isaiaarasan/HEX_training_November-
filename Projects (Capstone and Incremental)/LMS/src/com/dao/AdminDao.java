package com.dao;

import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ProductInfoDto;
import com.model.Instructor;

import java.util.List;

public interface AdminDao {
    List<CourseDto> getCourseInfo();

    List<LearnerDto> getLearnerInfo();

    List<CourseDto> getCourseInfoByDepartment();

    List<CourseDto> getCourseInfoWithSorting();

    List<InstructorDto> getInstructorInfo();

    List<ProductInfoDto> getProductInfo();

    void instructorSignUp(Instructor instructor);

    void assignInstructorToCourse(int courseId, int instructorId);
}
