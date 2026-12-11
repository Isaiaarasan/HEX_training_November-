
package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.dto.LearnerDto;
import com.dto.InstructorDto;
import com.enums.Role;
import com.model.Contact;
import com.model.Instructor;
import com.model.User;

import java.util.List;
import java.util.Scanner;

public class AdminController {

    Scanner sc = new Scanner(System.in);
    AdminDao adminDao = new AdminDaoImpl();

    public void displayMenu() {
        System.out.println("----------ADMIN------------");
        System.out.println("1 to onboard instructor");
        System.out.println("2 to view course info");
        System.out.println("3 to view learner info");
        System.out.println("4 to view instructor info");
        System.out.println("5 to view course info for specific department");
        System.out.println("6 to view course info with sorting options");
        System.out.println("0 to Exit");
        System.out.println("---------------------------");
    }

    public void instructorSignUp() {

        System.out.println("Enter instructor name:");
        String name = sc.nextLine();

        System.out.println("Enter username:");
        String username = sc.nextLine();

        System.out.println("Enter password:");
        String password = sc.nextLine();

        System.out.println("Enter salary:");
        double salary = sc.nextDouble();
        sc.nextLine();

        System.out.println("Enter primary contact:");
        String phone = sc.nextLine();

        System.out.println("Enter main email:");
        String email = sc.nextLine();

        // Create User object
        User user = new User(
                username,
                password,
                Role.INSTRUCTOR,
                true
        );

        // Create Contact object
        Contact contact = new Contact();
        contact.setPrimaryContact(phone);
        contact.setPrimaryEmail(email);

        // Create Instructor object
        Instructor instructor = new Instructor();

        instructor.setName(name);
        instructor.setSalary(salary);
        instructor.setUser(user);
        instructor.setContact(contact);

        // Pass instructor object to DAO
        adminDao.onboardInstructor(instructor);
    }

    public List<CourseDto> getCoursesInfo() {
        return adminDao.getCourseInfo();
    }

    public List<LearnerDto> getLearnerInfo() {
        return adminDao.getLearnerInfo();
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
}
