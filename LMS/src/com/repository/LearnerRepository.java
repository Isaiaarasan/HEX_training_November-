
package com.repository;

import com.dto.CourseDto;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class LearnerRepository {

    public List<CourseDto> getEnrolledCourses(String username) {

        List<CourseDto> courses = new ArrayList<>();

        String sql = """
                SELECT
                    c.id AS course_id,
                    c.name AS course_name,
                    c.fee,
                    i.name AS instructor_name,
                    d.name AS department_name
                FROM learner_course lc
                JOIN learner l ON lc.learner_id = l.id
                JOIN user u ON l.user_id = u.id
                JOIN course c ON lc.course_id = c.id
                JOIN instructor i ON c.instructor_id = i.id
                JOIN department d ON c.department_id = d.id
                WHERE u.username = ?
                """;

        try (Connection con = DBConnection.dbConnect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    CourseDto dto = new CourseDto(
                            rs.getInt("course_id"),
                            rs.getString("course_name"),
                            rs.getDouble("fee"),
                            rs.getString("instructor_name"),
                            rs.getString("department_name")
                    );

                    courses.add(dto);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return courses;
    }
}
