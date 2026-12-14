package com.dao.impl;

import com.dao.LearnerDao;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.repository.AdminRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LearnerDaoImpl implements LearnerDao {
    AdminRepository adminRepository = new AdminRepository();

    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() { // group by using streams
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                .collect(Collectors.groupingBy(CourseDto::instructorName));
   }

    @Override
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() { // group by using SQL
        List<CourseInstructorStatDto> list =  adminRepository.getCourseInstructorStat();
        return list;
    }
    // do one group by using sql


    // call enroll proc
}
