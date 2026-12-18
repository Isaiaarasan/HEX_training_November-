package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.dto.InstructorDto;
import com.dto.LearnerDto;
import com.dto.ProductInfoDto;
import com.enums.Role;
import com.exception.InvalidInputException;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;
import com.model.Product;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class AdminController {

    Scanner sc = new Scanner(System.in);
    AdminDao adminDao = new AdminDaoImpl();

    public void displayMenu() {
        IO.println("----------ADMIN------------");
        IO.println("1 to onboard instructor"); // -- u guys do it
        IO.println("2 to view course info"); // done
        IO.println("3 to view learner info"); // done
        IO.println("4 to view instructor info");// -- u guys do it
        IO.println("5 to view course info for specific department"); // done
        IO.println("6 to view course info with sorting options");
        IO.println("7 to assign instructor to course");
        IO.println("8 to view Product Info");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    public void instructorSignUp() {
        try {
            IO.println("Enter instructor name:");
            String name = sc.nextLine();
            IO.println("Enter salary:");
            double salary = Double.parseDouble(sc.nextLine().trim());
            IO.println("Enter username:");
            String username = sc.nextLine();
            IO.println("Enter password:");
            String password = sc.nextLine();
            IO.println("Enter primary contact:");
            String phone = sc.nextLine();
            IO.println("Enter main email:");
            String email = sc.nextLine();

            User user = new User(username, password, Role.INSTRUCTOR, true);
            Contact contact = new Contact();
            contact.setPrimaryContact(phone);
            contact.setPrimaryEmail(email);

            Instructor instructor = new Instructor();
            instructor.setName(name);
            instructor.setSalary(salary);
            instructor.setUser(user);
            instructor.setContact(contact);

            adminDao.instructorSignUp(instructor);
            IO.println("Instructor onboarded successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid salary. Please enter a numeric value.");
        } catch (InvalidInputException e) {
            IO.println("Onboarding failed: " + e.getMessage());
        }
    }

    public List<CourseDto> getCoursesInfo() {
        return adminDao.getCourseInfo();
    }

    public List<LearnerDto> getLearnerInfo() {
        return adminDao.getLearnerInfo();
    }

    public List<ProductInfoDto> getProductInfo() {
        return adminDao.getProductInfo();
    }

    public List<CourseDto> getCourseInfoByDepartment() {
        return adminDao.getCourseInfoByDepartment();

    }

    public List<CourseDto> getCourseInfoWithSorting() {
        return adminDao.getCourseInfoWithSorting();
    }

    public List<InstructorDto> getInstructorInfo() {
        return adminDao.getInstructorInfo();
    }

    public void assignInstructorToCourse() {
        List<CourseDto> courses = adminDao.getCourseInfo();
        if (courses.isEmpty()) {
            IO.println("No courses available.");
            return;
        }
        IO.println("----------COURSES----------");
        courses.forEach(System.out::println);

        List<InstructorDto> instructors = adminDao.getInstructorInfo();
        if (instructors.isEmpty()) {
            IO.println("No instructors available.");
            return;
        }
        IO.println("--------INSTRUCTORS--------");
        instructors.forEach(System.out::println);

        try {
            IO.println("Enter course ID:");
            int courseId = Integer.parseInt(sc.nextLine().trim());
            IO.println("Enter instructor ID:");
            int instructorId = Integer.parseInt(sc.nextLine().trim());

            adminDao.assignInstructorToCourse(courseId, instructorId);
            IO.println("Instructor assigned to course successfully!");
        } catch (NumberFormatException e) {
            IO.println("Invalid ID. Please enter a numeric value.");
        } catch (InvalidInputException e) {
            IO.println("Assignment failed: " + e.getMessage());
        }
    }
}
