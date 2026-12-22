package com.repository;

import com.dto.CourseDto;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InstructorRepository {

    public List<CourseDto> getCoursesByInstructorUsername(String username) {
        List<CourseDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS course_id,
                       c.name AS course_name,
                       c.fee,
                       i.name AS instructor_name,
                       d.name AS department_name
                FROM course c
                JOIN instructor i ON c.instructor_id = i.id
                JOIN department d ON c.department_id = d.id
                JOIN user u ON i.user_id = u.id
                WHERE u.username = ?
                """;
        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    list.add(new CourseDto(
                            rst.getInt("course_id"),
                            rst.getString("course_name"),
                            rst.getDouble("fee"),
                            rst.getString("instructor_name"),
                            rst.getString("department_name")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch instructor courses: " + e.getMessage());
        }
        return list;
    }

    public void updateProfile(String username, String email, String contact) {
        String sql = """
                UPDATE contact c
                JOIN instructor i ON i.contact_id = c.id
                JOIN user u ON i.user_id = u.id
                SET c.main_email = ?, c.primary_contact = ?
                WHERE u.username = ?
                """;
        try (Connection con = DBConnection.dbConnect();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, contact);
            stmt.setString(3, username);
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated == 0) {
                throw new InvalidInputException("Instructor profile not found for username: " + username);
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to update instructor profile: " + e.getMessage());
        }
    }
}
