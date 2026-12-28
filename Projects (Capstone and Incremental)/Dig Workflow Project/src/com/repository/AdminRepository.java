package com.repository;

import com.dto.*;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminRepository {

    public List<ClientDto> getAllClients() {
        List<ClientDto> list = new ArrayList<>();
        String sql = """
                SELECT c.client_id, c.user_id, c.full_name, u.username, c.email, c.phone, c.company_name
                FROM client c
                JOIN users u ON c.user_id = u.id
                ORDER BY c.client_id
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(new ClientDto(
                        rst.getInt("client_id"),
                        rst.getInt("user_id"),
                        rst.getString("full_name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("phone"),
                        rst.getString("company_name")
                ));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch clients: " + e.getMessage());
        }
        return list;
    }

    public List<FreelancerDto> getAllFreelancers() {
        List<FreelancerDto> list = new ArrayList<>();
        String sql = """
                SELECT f.freelancer_id, f.user_id, f.full_name, u.username, f.email, f.phone,
                       f.hourly_rate, f.experience_years,
                       COALESCE(GROUP_CONCAT(DISTINCT s.skill_name ORDER BY s.skill_name SEPARATOR ', '), 'None') AS skills
                FROM freelancer f
                JOIN users u ON f.user_id = u.id
                LEFT JOIN freelancer_skills fs ON f.user_id = fs.freelancer_user_id AND f.freelancer_id = fs.freelancer_id
                LEFT JOIN skills s ON fs.skill_id = s.skill_id
                GROUP BY f.freelancer_id, f.user_id, f.full_name, u.username, f.email, f.phone,
                         f.hourly_rate, f.experience_years
                ORDER BY f.freelancer_id
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(new FreelancerDto(
                        rst.getInt("freelancer_id"),
                        rst.getInt("user_id"),
                        rst.getString("full_name"),
                        rst.getString("username"),
                        rst.getString("email"),
                        rst.getString("phone"),
                        rst.getDouble("hourly_rate"),
                        rst.getInt("experience_years"),
                        rst.getString("skills")
                ));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch freelancers: " + e.getMessage());
        }
        return list;
    }

    public List<JobDto> getAllJobs() {
        List<JobDto> list = new ArrayList<>();
        String sql = """
                SELECT j.job_id, j.title, j.description, j.budget, j.status,
                       c.full_name AS client_name,
                       COALESCE(GROUP_CONCAT(DISTINCT s.skill_name ORDER BY s.skill_name SEPARATOR ', '), 'None') AS required_skills
                FROM jobs j
                JOIN client c ON j.client_user_id = c.user_id AND j.client_id = c.client_id
                LEFT JOIN job_skills js ON j.client_user_id = js.client_user_id
                     AND j.client_id = js.client_id AND j.job_id = js.job_id
                LEFT JOIN skills s ON js.skill_id = s.skill_id
                GROUP BY j.job_id, j.title, j.description, j.budget, j.status, c.full_name
                ORDER BY j.job_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(RepoHelper.mapJob(rst));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch jobs: " + e.getMessage());
        }
        return list;
    }

    public List<PaymentDto> getAllPayments() {
        List<PaymentDto> list = new ArrayList<>();
        String sql = """
                SELECT p.payment_id, p.contract_id, j.title AS job_title,
                       p.amount, p.commission, p.payment_status
                FROM payments p
                JOIN jobs j ON p.job_id = j.job_id
                ORDER BY p.payment_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(new PaymentDto(
                        rst.getInt("payment_id"),
                        rst.getInt("contract_id"),
                        rst.getString("job_title"),
                        rst.getDouble("amount"),
                        rst.getDouble("commission"),
                        rst.getString("payment_status")
                ));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch payments: " + e.getMessage());
        }
        return list;
    }

    public List<ReviewDto> getAllReviews() {
        List<ReviewDto> list = new ArrayList<>();
        String sql = """
                SELECT r.review_id, r.contract_id,
                       u_rev.username AS reviewer_username,
                       u_ee.username AS reviewee_username,
                       r.rating, r.comment
                FROM reviews r
                JOIN users u_rev ON r.reviewer_id = u_rev.id
                JOIN users u_ee ON r.reviewee_id = u_ee.id
                ORDER BY r.review_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(RepoHelper.mapReview(rst));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch reviews: " + e.getMessage());
        }
        return list;
    }

    public List<UserDto> getAllUsers() {
        List<UserDto> list = new ArrayList<>();
        String sql = "SELECT id, username, role, is_active FROM users ORDER BY id";
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rst = stmt.executeQuery()) {
            while (rst.next()) {
                list.add(new UserDto(
                        rst.getInt("id"),
                        rst.getString("username"),
                        rst.getString("role"),
                        rst.getBoolean("is_active")
                ));
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch users: " + e.getMessage());
        }
        return list;
    }

    public void setUserActiveStatus(int userId, boolean isActive) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setBoolean(1, isActive);
            stmt.setInt(2, userId);
            int updated = stmt.executeUpdate();
            if (updated == 0) {
                throw new InvalidInputException("User not found with ID: " + userId);
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to update user status: " + e.getMessage());
        }
    }
}
