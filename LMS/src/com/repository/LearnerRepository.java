package com.repository;

import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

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
}
