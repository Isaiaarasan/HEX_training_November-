package com.dao.impl;

import com.dao.LearnerDao;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LearnerDaoImpl implements LearnerDao {
    AdminRepository adminRepository = new AdminRepository();
    LearnerRepository learnerRepository = new LearnerRepository();

    @Override
    public Map<String, List<CourseDto>> viewCoursesByInstructorV1() { // group by using streams
        List<CourseDto> listCourses = adminRepository.getCourseInfo();

        return listCourses.stream()
                .collect(Collectors.groupingBy(CourseDto::instructorName));
    }

    @Override
    public List<CourseInstructorStatDto> viewCoursesByInstructorV2() { // group by using SQL
        List<CourseInstructorStatDto> list = adminRepository.getCourseInstructorStat();
        return list;
    }
    // do one group by using sql

    @Override
    public List<CourseDto> getAvailableCourses() {
        return adminRepository.getCourseInfo();
    }

    @Override
    public int getLearnerIdByUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return learnerRepository.getLearnerIdByUsername(username);
    }

    @Override
    public void enrollInCourse(int learnerId, int courseId, double amountPaid, String coupon) {
        if (learnerId <= 0) {
            throw new InvalidInputException("Learner id must be positive");
        }
        if (courseId <= 0) {
            throw new InvalidInputException("Course id must be positive");
        }
        if (amountPaid < 0) {
            throw new InvalidInputException("Amount paid cannot be negative");
        }
        String normalizedCoupon = (coupon == null || coupon.isBlank()) ? null : coupon.trim();
        learnerRepository.enroll(learnerId, courseId, amountPaid, normalizedCoupon);
    }

    @Override
    public List<CourseDto> getEnrolledCourses(int learnerId) {
        if (learnerId <= 0) {
            throw new InvalidInputException("Learner id must be positive");
        }
        return learnerRepository.getEnrolledCourses(learnerId);
    }
}
