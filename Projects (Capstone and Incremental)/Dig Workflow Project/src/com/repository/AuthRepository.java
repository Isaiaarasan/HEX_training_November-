package com.repository;

import com.enums.Role;
import com.exception.InvalidCredentialsException;
import com.exception.InvalidInputException;
import com.model.Client;
import com.model.Freelancer;
import com.model.User;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AuthRepository {

    public Role login(String username, String password) {
        String sql = "SELECT role, is_active FROM users WHERE username = ? AND password = ?";
        try (Connection con = DBConnection.dbConnect()) {
            if (con == null) {
                throw new InvalidCredentialsException("Unable to connect to database.");
            }
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                try (ResultSet rst = stmt.executeQuery()) {
                    if (!rst.next()) {
                        throw new InvalidCredentialsException("Invalid username and password");
                    }
                    if (!rst.getBoolean("is_active")) {
                        throw new InvalidCredentialsException("Account is inactive. Contact admin.");
                    }
                    return Role.valueOf(rst.getString("role").toUpperCase());
                }
            }
        } catch (SQLException e) {
            throw new InvalidCredentialsException("Login failed: " + e.getMessage());
        }
    }

    public void registerClient(Client client) {
        Connection con = DBConnection.dbConnect();
        if (con == null) {
            throw new InvalidInputException("Unable to connect to database.");
        }
        try (con) {
            con.setAutoCommit(false);
            try {
                int userId = insertUser(con, client.getUser());
                String clientSql = "INSERT INTO client(user_id, full_name, email, phone, company_name) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement pstmt = con.prepareStatement(clientSql)) {
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, client.getFullName());
                    pstmt.setString(3, client.getEmail());
                    pstmt.setString(4, client.getPhone());
                    pstmt.setString(5, client.getCompanyName());
                    pstmt.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new InvalidInputException("Client registration failed: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error during client registration: " + e.getMessage());
        }
    }

    public void registerFreelancer(Freelancer freelancer, List<String> skills) {
        Connection con = DBConnection.dbConnect();
        if (con == null) {
            throw new InvalidInputException("Unable to connect to database.");
        }
        try (con) {
            con.setAutoCommit(false);
            try {
                int userId = insertUser(con, freelancer.getUser());
                String freelancerSql = """
                        INSERT INTO freelancer(user_id, full_name, email, phone, bio, hourly_rate, experience_years)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """;
                int freelancerId;
                try (PreparedStatement pstmt = con.prepareStatement(freelancerSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, userId);
                    pstmt.setString(2, freelancer.getFullName());
                    pstmt.setString(3, freelancer.getEmail());
                    pstmt.setString(4, freelancer.getPhone());
                    pstmt.setString(5, freelancer.getBio());
                    pstmt.setDouble(6, freelancer.getHourlyRate());
                    pstmt.setInt(7, freelancer.getExperienceYears());
                    pstmt.executeUpdate();
                    try (ResultSet rst = pstmt.getGeneratedKeys()) {
                        rst.next();
                        freelancerId = rst.getInt(1);
                    }
                }

                if (skills != null) {
                    for (String skill : skills) {
                        if (skill == null || skill.isBlank()) {
                            continue;
                        }
                        int skillId = findOrCreateSkill(con, skill.trim());
                        String linkSql = "INSERT IGNORE INTO freelancer_skills(freelancer_user_id, freelancer_id, skill_id) VALUES (?, ?, ?)";
                        try (PreparedStatement pstmt = con.prepareStatement(linkSql)) {
                            pstmt.setInt(1, userId);
                            pstmt.setInt(2, freelancerId);
                            pstmt.setInt(3, skillId);
                            pstmt.executeUpdate();
                        }
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new InvalidInputException("Freelancer registration failed: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error during freelancer registration: " + e.getMessage());
        }
    }

    private int insertUser(Connection con, User user) throws SQLException {
        String userSql = "INSERT INTO users(username, password, role, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(userSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPassword());
            pstmt.setString(3, user.getRole().name());
            pstmt.setBoolean(4, user.isActive());
            pstmt.executeUpdate();
            try (ResultSet rst = pstmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }

    static int findOrCreateSkill(Connection con, String skillName) throws SQLException {
        String selectSql = "SELECT skill_id FROM skills WHERE LOWER(skill_name) = LOWER(?)";
        try (PreparedStatement pstmt = con.prepareStatement(selectSql)) {
            pstmt.setString(1, skillName);
            try (ResultSet rst = pstmt.executeQuery()) {
                if (rst.next()) {
                    return rst.getInt("skill_id");
                }
            }
        }
        String insertSql = "INSERT INTO skills(skill_name) VALUES (?)";
        try (PreparedStatement pstmt = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, skillName);
            pstmt.executeUpdate();
            try (ResultSet rst = pstmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }
}
