
package com.dao.impl;

import com.dao.AdminDao;
import com.dto.CourseDto;
import com.dto.LearnerDto;
import com.dto.InstructorDto;
import com.model.Instructor;
import com.repository.AdminRepository;
import com.utility.CourseSortUtility;

import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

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

        List<CourseDto> list = adminRepository.getCourseInfo();

        List<String> listDept =
                list.stream()
                        .map(c -> c.departmentName())
                        .distinct()
                        .toList();

        int count = 1;

        for (String dept : listDept) {
            System.out.println("Press " + count++ + " for " + dept);
        }

        int input = sc.nextInt();

        if (input < 1 || input > listDept.size()) {
            System.out.println("Invalid dept..");
            return List.of();
        }

        List<CourseDto> filteredList =
                list.stream()
                        .filter(dto -> dto.departmentName()
                                .equals(listDept.get(input - 1)))
                        .toList();

        return filteredList;
    }

    @Override
    public List<CourseDto> getCourseInfoWithSorting() {

        List<CourseDto> list = adminRepository.getCourseInfo();

        System.out.println("1 for Sorting by fee ASC");
        System.out.println("2 for Sorting by fee DESC");
        System.out.println("3 for Sorting by natural order of Id");
        System.out.println("4 for Sorting by course name");

        int input = sc.nextInt();

        switch (input) {

            case 1 -> {
                return list.stream()
                        .sorted(new CourseSortUtility())
                        .toList();
            }

            case 2 -> {
                return list.stream()
                        .sorted((c1, c2) ->
                                Double.compare(c2.fee(), c1.fee()))
                        .toList();
            }

            case 3 -> {
                return list.stream()
                        .sorted(Comparator.comparing(CourseDto::courseId))
                        .toList();
            }

            case 4 -> {
                return list.stream()
                        .sorted((c1, c2) ->
                                c1.courseName().compareToIgnoreCase(
                                        c2.courseName()))
                        .toList();
            }

            default -> {
                System.out.println("invalid input..");
                return List.of();
            }
        }
    }

    // NEW: Onboard instructor
    @Override
    public void onboardInstructor(Instructor instructor) {
        adminRepository.onboardInstructor(instructor);
    }

    // NEW: View instructor information
    @Override
    public List<InstructorDto> getInstructorInfo() {
        return adminRepository.getInstructorInfo();
    }
}
