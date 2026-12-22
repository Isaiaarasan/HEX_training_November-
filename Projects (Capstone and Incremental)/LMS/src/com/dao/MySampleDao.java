package com.dao;

import com.dto.CourseDto;
import com.enums.SortDirection;
import com.model.Student;

import java.util.List;

public interface MySampleDao {
    int sum(int x,int y);

    String computeGrade(List<Double> list);

    List<String> getCityFromStudentList(List<Student> list);
    long countStudentsByCity(List<Student> list, String city);
    List<Student>  sortStudentByAge(List<Student> list, SortDirection direction);
}
