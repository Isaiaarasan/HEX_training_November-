package com.dao.impl;

import com.dao.InstructorDao;
import com.dto.CourseDto;
import com.exception.InvalidInputException;
import com.repository.InstructorRepository;

import java.util.List;

public class InstructorDaoImpl implements InstructorDao {
    InstructorRepository instructorRepository = new InstructorRepository();

    @Override
    public List<CourseDto> getInstructorCourses(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return instructorRepository.getCoursesByInstructorUsername(username.trim());
    }

    @Override
    public void updateProfile(String username, String email, String contact) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (email == null || email.isBlank()) {
            throw new InvalidInputException("Email cannot be blank");
        }
        if (contact == null || contact.isBlank()) {
            throw new InvalidInputException("Contact cannot be blank");
        }
        instructorRepository.updateProfile(username.trim(), email.trim(), contact.trim());
    }
}
