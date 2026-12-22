package com.repository;

import com.dto.CourseDto;
import com.dto.ProductInfoDto;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class LearnerRepository {

    public int getLearnerIdByUsername(String username) {
        String sql = """
                SELECT l.id
                FROM learner l
                JOIN user u ON l.user_id = u.id
                WHERE u.username = ?
                """;
        try (Connection con = DBConnection.dbConnect();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                if (rst.next()) {
                    return rst.getInt("id");
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch learner details: " + e.getMessage());
        }
        throw new InvalidInputException("Learner not found for username: " + username);
    }

    public void enroll(int learnerId, int courseId, double amountPaid, String coupon) {
        String sql = "{CALL enroll(?, ?, ?, ?)}";
        try (Connection con = DBConnection.dbConnect();
                CallableStatement callableStatement = con.prepareCall(sql)) {
            callableStatement.setInt(1, learnerId);
            callableStatement.setInt(2, courseId);
            callableStatement.setDouble(3, amountPaid);
            if (coupon == null || coupon.isBlank()) {
                callableStatement.setNull(4, Types.VARCHAR);
            } else {
                callableStatement.setString(4, coupon.trim());
            }
            callableStatement.execute();
        } catch (SQLException e) {
            throw new InvalidInputException(e.getMessage());
        }
    }

    public List<CourseDto> getEnrolledCourses(int learnerId) {
        List<CourseDto> list = new ArrayList<>();
        String sql = """
                SELECT c.id AS course_id,
                       c.name AS course_name,
                       c.fee,
                       i.name AS instructor_name,
                       d.name AS department_name
                FROM learner_course lc
                JOIN course c ON lc.course_id = c.id
                JOIN instructor i ON c.instructor_id = i.id
                JOIN department d ON c.department_id = d.id
                WHERE lc.learner_id = ?
                """;
        try (Connection con = DBConnection.dbConnect();
                PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, learnerId);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    CourseDto dto = new CourseDto(
                            rst.getInt("course_id"),
                            rst.getString("course_name"),
                            rst.getDouble("fee"),
                            rst.getString("instructor_name"),
                            rst.getString("department_name"));
                    list.add(dto);
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch enrolled courses: " + e.getMessage());
        }
        return list;
    }

}
