package com.repository;

import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ReviewDto;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FreelancerRepository {

    public void addSkill(String username, String skillName) {
        try (Connection con = DBConnection.requireConnection()) {
            int[] ids = getFreelancerIdsByUsername(con, username);
            int skillId = RepoHelper.findOrCreateSkill(con, skillName);
            String sql = "INSERT IGNORE INTO freelancer_skills(freelancer_user_id, freelancer_id, skill_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, ids[0]);
                stmt.setInt(2, ids[1]);
                stmt.setInt(3, skillId);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Failed to add skill: " + e.getMessage());
        }
    }

    public List<JobDto> getOpenJobs() {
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
                WHERE j.status = 'OPEN'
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
            throw new InvalidInputException("Unable to fetch open jobs: " + e.getMessage());
        }
        return list;
    }

    public void submitProposal(String username, int jobId, double proposedAmount, String coverLetter) {
        try (Connection con = DBConnection.requireConnection()) {
            int[] freelancerIds = getFreelancerIdsByUsername(con, username);
            int[] clientIds = getOpenJobClientIds(con, jobId);

            String insertSql = """
                    INSERT INTO proposals(client_user_id, client_id, job_id,
                                          freelancer_user_id, freelancer_id,
                                          proposed_amount, cover_letter, status)
                    VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')
                    """;
            try (PreparedStatement stmt = con.prepareStatement(insertSql)) {
                stmt.setInt(1, clientIds[0]);
                stmt.setInt(2, clientIds[1]);
                stmt.setInt(3, jobId);
                stmt.setInt(4, freelancerIds[0]);
                stmt.setInt(5, freelancerIds[1]);
                stmt.setDouble(6, proposedAmount);
                stmt.setString(7, coverLetter);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Failed to submit proposal: " + e.getMessage());
        }
    }

    public List<ContractDto> getMyContracts(String username) {
        List<ContractDto> list = new ArrayList<>();
        String sql = """
                SELECT c.contract_id, c.job_id, j.title AS job_title,
                       cl.full_name AS client_name, f.full_name AS freelancer_name,
                       c.agreed_amount, c.status
                FROM contracts c
                JOIN jobs j ON c.job_id = j.job_id
                JOIN client cl ON c.client_user_id = cl.user_id AND c.client_id = cl.client_id
                JOIN freelancer f ON c.freelancer_user_id = f.user_id AND c.freelancer_id = f.freelancer_id
                JOIN users u ON f.user_id = u.id
                WHERE u.username = ?
                ORDER BY c.contract_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    list.add(RepoHelper.mapContract(rst));
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch contracts: " + e.getMessage());
        }
        return list;
    }

    public void recordReview(String username, int contractId, int rating, String comment) {
        RepoHelper.recordContractReview(username, contractId, rating, comment, false);
    }

    public List<ReviewDto> getMyReviews(String username) {
        List<ReviewDto> list = new ArrayList<>();
        String sql = """
                SELECT r.review_id, r.contract_id,
                       u_rev.username AS reviewer_username,
                       u_ee.username AS reviewee_username,
                       r.rating, r.comment
                FROM reviews r
                JOIN users u_rev ON r.reviewer_id = u_rev.id
                JOIN users u_ee ON r.reviewee_id = u_ee.id
                WHERE u_ee.username = ?
                ORDER BY r.review_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    list.add(RepoHelper.mapReview(rst));
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch reviews: " + e.getMessage());
        }
        return list;
    }

    private int[] getFreelancerIdsByUsername(Connection con, String username) throws SQLException {
        String sql = "SELECT f.user_id, f.freelancer_id FROM freelancer f JOIN users u ON f.user_id = u.id WHERE u.username = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                if (rst.next()) {
                    return new int[]{rst.getInt("user_id"), rst.getInt("freelancer_id")};
                }
            }
        }
        throw new InvalidInputException("Freelancer not found for username: " + username);
    }

    private int[] getOpenJobClientIds(Connection con, int jobId) throws SQLException {
        String sql = "SELECT client_user_id, client_id, status FROM jobs WHERE job_id = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            try (ResultSet rst = stmt.executeQuery()) {
                if (!rst.next()) {
                    throw new InvalidInputException("Job not found with ID: " + jobId);
                }
                if (!"OPEN".equalsIgnoreCase(rst.getString("status"))) {
                    throw new InvalidInputException("Proposals can only be submitted to OPEN jobs.");
                }
                return new int[]{rst.getInt("client_user_id"), rst.getInt("client_id")};
            }
        }
    }
}
