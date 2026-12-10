package com.controller;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.dto.LearnerDto;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Stream;

public class AdminController {

    Scanner sc = new Scanner(System.in);
    AdminDao adminDao = new AdminDaoImpl();

    public void displayMenu(){
        IO.println("----------ADMIN------------");
        IO.println("1 to onboard instructor"); //-- u guys do it
        IO.println("2 to view course info"); // done
        IO.println("3 to view learner info"); // done
        IO.println("4 to view instructor info");//-- u guys do it
        IO.println("5 to view course info for specific department"); // done
        IO.println("6 to view course info with sorting options");
        IO.println("0 to Exit");
        IO.println("---------------------------");
    }

    public void instructorSignUp() {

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
}
