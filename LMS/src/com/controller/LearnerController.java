package com.controller;

import com.dao.LearnerDao;
import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.exception.InvalidInputException;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class LearnerController {
    Scanner sc = new Scanner(System.in);
    LearnerDao learnerDao = new LearnerDaoImpl();

    public void process() {
        process(null);
    }

    public void process(String username) {
        while (true) {
            IO.println("--------------Learner Dashboard-----------");
            IO.println("1 to see all enrolled courses"); // do this
            IO.println("2 to enroll in a course");
            IO.println("3. View Courses by Instructor"); // done
            IO.println("4. View Courses & Instructor Stat"); // done
            IO.println("0. Exit");
            IO.println("------------------------------------------");
            int input = sc.nextInt();
            if (input == 0)
                break;

            switch (input) {
                case 1 -> viewEnrolledCourses(username);
                case 2 -> enrollInCourse(username);

                case 3 -> {
                    Map<String, List<CourseDto>> map = learnerDao.viewCoursesByInstructorV1();
                    for (String key : map.keySet()) { // key is instructor_name
                        IO.println("Instructor: " + key.toUpperCase());
                        List<CourseDto> list = map.get(key);
                        IO.println("--courses taught by instructor " + key);
                        list.forEach(System.out::println);
                    }
                }
                case 4 -> {
                    List<CourseInstructorStatDto> listDto = learnerDao.viewCoursesByInstructorV2();
                    listDto.forEach(System.out::println);
                }
                default -> {
                    IO.println("Invalid input");
                }
            }
        }
    }

    private void viewEnrolledCourses(String username) {
        try {
            int learnerId = (username != null && !username.isBlank())
                    ? learnerDao.getLearnerIdByUsername(username)
                    : promptInt("Enter Learner ID:");

            List<CourseDto> courses = learnerDao.getEnrolledCourses(learnerId);
            if (courses.isEmpty()) {
                IO.println("No enrolled courses found.");
                return;
            }
            IO.println("-----------My Enrolled Courses-----------");
            courses.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        } catch (InputMismatchException e) {
            sc.nextLine();
            IO.println("Invalid input. Please enter a numeric Learner ID.");
        }
    }

    private void enrollInCourse(String username) {
        try {
            List<CourseDto> courses = learnerDao.getAvailableCourses();
            if (courses.isEmpty()) {
                IO.println("No courses available for enrollment.");
                return;
            }
            IO.println("-----------Available Courses-----------");
            courses.forEach(System.out::println);

            int learnerId = (username != null && !username.isBlank())
                    ? learnerDao.getLearnerIdByUsername(username)
                    : promptInt("Enter Learner ID:");

            int courseId = promptInt("Enter Course ID to enroll:");
            IO.println("Enter amount paid:");
            double amountPaid = sc.nextDouble();
            sc.nextLine(); // consume trailing newline
            IO.println("Enter coupon code (leave blank if none):");
            String coupon = sc.nextLine();

            learnerDao.enrollInCourse(learnerId, courseId, amountPaid, coupon);
            IO.println("Enrolled in course successfully!");
        } catch (InvalidInputException e) {
            IO.println("Enrollment failed: " + e.getMessage());
        } catch (InputMismatchException e) {
            sc.nextLine(); // clear invalid token
            IO.println("Invalid input. Please enter numeric values for ID and amount.");
        }
    }

    private int promptInt(String prompt) {
        IO.println(prompt);
        return sc.nextInt();
    }
}
