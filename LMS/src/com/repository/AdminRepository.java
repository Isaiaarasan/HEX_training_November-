package com.repository;

import com.dto.CourseDto;
import com.dto.CourseInstructorStatDto;
import com.dto.LearnerDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminRepository {

    public List<CourseDto> getCourseInfo() {
        List<CourseDto> list = new ArrayList<>();
        try(Connection con = DBConnection.dbConnect()){
            String sql = """
                    select c.id as course_id,
                    c.name as course_name,
                    c.fee,
                    i.name as instructor_name,
                    d.name as department_name
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    JOIN department d ON c.department_id = d.id
                    """;

            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst = stmt.executeQuery();
            while(rst.next()){
                CourseDto dto = new CourseDto(
                        rst.getInt("course_id"),
                    rst.getString("course_name"),
                    rst.getDouble("fee"),
                    rst.getString("instructor_name"),
                    rst.getString("department_name")
                );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            // e.printStackTrace();
        }
        return list;
    }

    public List<LearnerDto> getLearnerInfo() {
        List<LearnerDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()){
            String sql= """
                    select l.id as id,
                    l.name as name,
                    u.username as username,
                    c.main_email as email,
                    coalesce(a.city , 'Not Provided') as city
                    from learner l
                    LEFT JOIN user u ON l.user_id = u.id
                    LEFT JOIN contact c ON l.contact_id = c.id
                    LEFT JOIN address a ON l.address_id = a.id;
                    """;
            PreparedStatement stmt = con.prepareCall(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                LearnerDto dto = new LearnerDto(
                        rst.getInt("id"),
                        rst.getString("name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("city")
                        );
                list.add(dto);
            }
        }
        catch(SQLException e){
            System.out.println("Operation denied");
            e.printStackTrace();

        }
        return list;
    }

    public List<CourseInstructorStatDto> getCourseInstructorStat()  {
        List<CourseInstructorStatDto> list = new ArrayList<>();

        try(Connection con = DBConnection.dbConnect()) {
            String sql = """
                    select i.name, count(c.id) as num_of_courses
                    from course c
                    JOIN instructor i ON c.instructor_id = i.id
                    group by i.name
                    """;
            PreparedStatement stmt = con.prepareStatement(sql);
            ResultSet rst =  stmt.executeQuery();
            while(rst.next()){
                CourseInstructorStatDto dto = new CourseInstructorStatDto(
                        rst.getString("name"),
                        rst.getInt("num_of_courses")
                );
                list.add(dto);
            }

        }
        catch(Exception e){
            e.printStackTrace();
            System.out.println(e.getMessage());
        }
        return list;
    }
}
