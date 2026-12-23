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
        try (Connection con = DBConnection.requireConnection()) {
            con.setAutoCommit(false);
            try {
                int userId = insertUser(con, client.getUser());
                String sql = "INSERT INTO client(user_id, full_name, email, phone, company_name) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement stmt = con.prepareStatement(sql)) {
                    stmt.setInt(1, userId);
                    stmt.setString(2, client.getFullName());
                    stmt.setString(3, client.getEmail());
                    stmt.setString(4, client.getPhone());
                    stmt.setString(5, client.getCompanyName());
                    stmt.executeUpdate();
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
        try (Connection con = DBConnection.requireConnection()) {
            con.setAutoCommit(false);
            try {
                int userId = insertUser(con, freelancer.getUser());
                int freelancerId = insertFreelancer(con, userId, freelancer);
                linkFreelancerSkills(con, userId, freelancerId, skills);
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
        String sql = "INSERT INTO users(username, password, role, is_active) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setBoolean(4, user.isActive());
            stmt.executeUpdate();
            try (ResultSet rst = stmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }

    private int insertFreelancer(Connection con, int userId, Freelancer freelancer) throws SQLException {
        String sql = """
                INSERT INTO freelancer(user_id, full_name, email, phone, bio, hourly_rate, experience_years)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement stmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, userId);
            stmt.setString(2, freelancer.getFullName());
            stmt.setString(3, freelancer.getEmail());
            stmt.setString(4, freelancer.getPhone());
            stmt.setString(5, freelancer.getBio());
            stmt.setDouble(6, freelancer.getHourlyRate());
            stmt.setInt(7, freelancer.getExperienceYears());
            stmt.executeUpdate();
            try (ResultSet rst = stmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }

    private void linkFreelancerSkills(Connection con, int userId, int freelancerId, List<String> skills) throws SQLException {
        if (skills == null) {
            return;
        }
        String linkSql = "INSERT IGNORE INTO freelancer_skills(freelancer_user_id, freelancer_id, skill_id) VALUES (?, ?, ?)";
        for (String skill : skills) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            int skillId = RepoHelper.findOrCreateSkill(con, skill.trim());
            try (PreparedStatement stmt = con.prepareStatement(linkSql)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, freelancerId);
                stmt.setInt(3, skillId);
                stmt.executeUpdate();
            }
        }
    }
}
