package com.controller;

import com.dao.LearnerDao;
import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class LearnerController {
    Scanner sc = new Scanner(System.in);
    LearnerDao learnerDao = new LearnerDaoImpl();

    public void process() {
        while(true){
            IO.println("--------------Learner Dashboard-----------");
            IO.println("1 to see all enrolled courses"); // do this
            IO.println("2 to enroll in a course");
            IO.println("3. View Courses by Instructor"); // done
            IO.println("4. View Courses & Instructor Stat"); //done
            IO.println("0. Exit");
            IO.println("------------------------------------------");
            int input = sc.nextInt();
            if(input == 0) break;

            switch(input){
                case 1->{}
                case 2->{}

                case 3->{
                    Map<String, List<CourseDto>> map = learnerDao.viewCoursesByInstructorV1();
                    for(String key :map.keySet()){ // key is instructor_name
                        IO.println("Instructor: " + key.toUpperCase());
                        List<CourseDto> list = map.get(key);
                        IO.println("--courses taught by instructor " + key);
                        list.forEach(System.out :: println);
                    }
                }
                case 4->{
                    List<CourseInstructorStatDto> listDto = learnerDao.viewCoursesByInstructorV2();
                    listDto.forEach(System.out :: println);
                }
                default->{IO.println("Invalid input");}
            }
        }


    }
}
