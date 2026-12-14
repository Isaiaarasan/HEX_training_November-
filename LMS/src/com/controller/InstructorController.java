package com.controller;

import com.dao.InstructorDao;
import com.dao.impl.InstructorDaoImpl;
import com.dto.CourseDto;
import com.exception.InvalidInputException;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class InstructorController {
    Scanner sc = new Scanner(System.in);
    InstructorDao instructorDao = new InstructorDaoImpl();

    public void process(String username) {
        while (true) {
            IO.println("--------------Instructor Dashboard-----------");
            IO.println("1. Show my courses");
            IO.println("2. Edit profile (email and contact)");
            IO.println("0. Exit");
            IO.println("---------------------------------------------");

            int input;
            try {
                input = sc.nextInt();
                sc.nextLine(); // consume trailing newline
            } catch (InputMismatchException e) {
                sc.nextLine();
                IO.println("Invalid input. Please enter a number.");
                continue;
            }

            if (input == 0) {
                break;
            }

            switch (input) {
                case 1 -> showInstructorCourses(username);
                case 2 -> editProfile(username);
                default -> IO.println("Invalid input");
            }
        }
    }

    private void showInstructorCourses(String username) {
        try {
            List<CourseDto> courses = instructorDao.getInstructorCourses(username);
            if (courses.isEmpty()) {
                IO.println("No courses assigned.");
                return;
            }
            IO.println("-----------My Courses-----------");
            courses.forEach(System.out::println);
        } catch (InvalidInputException e) {
            IO.println("Error: " + e.getMessage());
        }
    }

    private void editProfile(String username) {
        try {
            IO.println("Enter new email:");
            String email = sc.nextLine();
            IO.println("Enter new contact:");
            String contact = sc.nextLine();

            instructorDao.updateProfile(username, email, contact);
            IO.println("Profile updated successfully!");
        } catch (InvalidInputException e) {
            IO.println("Profile update failed: " + e.getMessage());
        }
    }
}
