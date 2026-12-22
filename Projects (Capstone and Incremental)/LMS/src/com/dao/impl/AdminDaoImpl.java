package com.dao.impl;

import com.dao.AdminDao;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ProductInfoDto;
import com.exception.InvalidInputException;
import com.model.Instructor;
import com.repository.AdminRepository;
import com.utility.CourseSortUtility;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.function.ToIntFunction;
import java.util.stream.Collectors;

public class AdminDaoImpl implements AdminDao {
    AdminRepository adminRepository = new AdminRepository();
    Scanner sc = new Scanner(System.in);

    @Override
    public List<CourseDto> getCourseInfo() {
        return adminRepository.getCourseInfo();
    }

    @Override
    public List<LearnerDto> getLearnerInfo() {
        return adminRepository.getLearnerInfo();
    }

    @Override
    public List<CourseDto> getCourseInfoByDepartment() {
        List<CourseDto> list = adminRepository.getCourseInfo(); // this comes from DB
        // I want to show only department names from this list using stream's map op

        List<String> listDept = list.stream() // convert List to stream
                .map(c -> c.departmentName()) // reduce list to only department names
                .distinct() // ignore duplicates
                .toList(); // re-convert back to List

        int count = 1;
        for (String dept : listDept) {
            IO.println("Press " + count++ + " for " + dept);
        }
        int input = sc.nextInt();
        if (input < 1 || input > listDept.size()) {
            IO.println("Invalid dept..");
            return List.of();
        }
        List<CourseDto> filteredList = list.stream() // Only those elements that satisfy the condition stay in the list.
                .filter(dto -> dto.departmentName().equals(listDept.get(input - 1)))
                .toList();

        return filteredList;
    }

    @Override
    public List<CourseDto> getCourseInfoWithSorting() {
        List<CourseDto> list = adminRepository.getCourseInfo(); // this comes from DB
        // list.forEach(System.out :: println);
        IO.println("1 for Sorting by fee ASC");
        IO.println("2 for Sorting by fee DESC");
        IO.println("3 for Sorting by natural order of Id");
        IO.println("4. for Sorting by course name");
        int input = sc.nextInt();

        switch (input) {
            case 1 -> {
                IO.println("-----------All Courses sorted by fee ASC order---------");
                return list.stream()
                        .sorted(new CourseSortUtility())
                        // .sorted((CourseDto c1, CourseDto c2) -> (int)(c1.fee() - c2.fee())) // here
                        // the compare logic of fee in ASC order must go
                        .toList();
            }
            case 2 -> {
                return list.stream()
                        .sorted((CourseDto c1, CourseDto c2) -> { // here the compare logic of fee in DESC order must go
                            return (int) (c2.fee() - c1.fee()); // 400 300
                        })
                        .toList();
            }
            case 3 -> {
                return list.stream()
                        // .sorted((CourseDto c1, CourseDto c2) -> c1.courseId() - c2.courseId() )
                        .sorted(Comparator.comparing(CourseDto::courseId))
                        .toList();
            }
            case 4 -> {
                return list.stream()
                        .sorted((CourseDto c1, CourseDto c2) -> c1.courseName().compareToIgnoreCase(c2.courseName()))
                        .toList();
            }
            case 5 -> {
                List<ProductInfoDto> products = adminRepository.getProductInfo();
                products.forEach(p -> IO.println(p));
                return List.of();
            }
            default -> {
                IO.println("invalid input..");
                return List.of();
            }
        }

    }

    @Override
    public List<InstructorDto> getInstructorInfo() {
        return adminRepository.getInstructorInfo();
    }

    @Override
    public List<ProductInfoDto> getProductInfo() {
        return adminRepository.getProductInfo();
    }

    @Override
    public void instructorSignUp(Instructor instructor) {
        if (instructor == null || instructor.getName() == null || instructor.getName().isBlank()) {
            throw new InvalidInputException("Instructor name cannot be blank");
        }
        if (instructor.getSalary() <= 0) {
            throw new InvalidInputException("Instructor salary must be positive");
        }
        if (instructor.getUser() == null || instructor.getUser().getUsername() == null
                || instructor.getUser().getUsername().isBlank()
                || instructor.getUser().getPassword() == null
                || instructor.getUser().getPassword().isBlank()) {
            throw new InvalidInputException("Username and password cannot be blank");
        }
        if (instructor.getContact() == null || instructor.getContact().getPrimaryContact() == null
                || instructor.getContact().getPrimaryContact().isBlank()
                || instructor.getContact().getPrimaryEmail() == null
                || instructor.getContact().getPrimaryEmail().isBlank()) {
            throw new InvalidInputException("Contact and email cannot be blank");
        }
        adminRepository.instructorSignUp(instructor);
    }

    @Override
    public void assignInstructorToCourse(int courseId, int instructorId) {
        if (courseId <= 0) {
            throw new InvalidInputException("Course ID must be positive");
        }
        if (instructorId <= 0) {
            throw new InvalidInputException("Instructor ID must be positive");
        }
        adminRepository.assignInstructorToCourse(courseId, instructorId);
    }
}
