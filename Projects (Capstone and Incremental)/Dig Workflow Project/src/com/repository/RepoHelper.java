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

/**
 * Shared JDBC helpers to keep repository classes short and readable.
 */
class RepoHelper {

    static int findOrCreateSkill(Connection con, String skillName) throws SQLException {
        String selectSql = "SELECT skill_id FROM skills WHERE LOWER(skill_name) = LOWER(?)";
        try (PreparedStatement stmt = con.prepareStatement(selectSql)) {
            stmt.setString(1, skillName);
            try (ResultSet rst = stmt.executeQuery()) {
                if (rst.next()) {
                    return rst.getInt("skill_id");
                }
            }
        }
        String insertSql = "INSERT INTO skills(skill_name) VALUES (?)";
        try (PreparedStatement stmt = con.prepareStatement(insertSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, skillName);
            stmt.executeUpdate();
            try (ResultSet rst = stmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }

    static void updateById(Connection con, String sql, String value, int id) throws SQLException {
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, value);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    static void recordContractReview(String username, int contractId, int rating, String comment, boolean isClientReviewer) {
        String ownerJoin = isClientReviewer
                ? "JOIN users u ON c.client_user_id = u.id"
                : "JOIN users u ON c.freelancer_user_id = u.id";
        String lookupSql = """
                SELECT c.client_user_id, c.client_id, c.job_id,
                       c.freelancer_user_id, c.freelancer_id, c.proposal_id, c.status
                FROM contracts c
                """ + ownerJoin + " WHERE c.contract_id = ? AND u.username = ?";

        String insertSql = """
                INSERT INTO reviews(client_user_id, client_id, job_id,
                                    freelancer_user_id, freelancer_id, proposal_id,
                                    contract_id, reviewer_id, reviewee_id, rating, comment)  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection con = DBConnection.requireConnection()) {
            int clientUserId, clientId, jobId, freelancerUserId, freelancerId, proposalId;
            try (PreparedStatement stmt = con.prepareStatement(lookupSql)) {
                stmt.setInt(1, contractId);
                stmt.setString(2, username);
                try (ResultSet rst = stmt.executeQuery()) {
                    if (!rst.next()) {
                        throw new InvalidInputException("Contract not found for your account: " + contractId);
                    }
                    if (!"COMPLETED".equalsIgnoreCase(rst.getString("status"))) {
                        throw new InvalidInputException("Reviews can only be recorded after contract is COMPLETED.");
                    }
                    clientUserId = rst.getInt("client_user_id");
                    clientId = rst.getInt("client_id");
                    jobId = rst.getInt("job_id");
                    freelancerUserId = rst.getInt("freelancer_user_id");
                    freelancerId = rst.getInt("freelancer_id");
                    proposalId = rst.getInt("proposal_id");
                }
            }

            int reviewerId = isClientReviewer ? clientUserId : freelancerUserId;
            int revieweeId = isClientReviewer ? freelancerUserId : clientUserId;

            try (PreparedStatement stmt = con.prepareStatement(insertSql)) {
                stmt.setInt(1, clientUserId);
                stmt.setInt(2, clientId);
                stmt.setInt(3, jobId);
                stmt.setInt(4, freelancerUserId);
                stmt.setInt(5, freelancerId);
                stmt.setInt(6, proposalId);
                stmt.setInt(7, contractId);
                stmt.setInt(8, reviewerId);
                stmt.setInt(9, revieweeId);
                stmt.setInt(10, rating);
                stmt.setString(11, comment);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new InvalidInputException("You have already submitted a review for contract ID: " + contractId);
            }
            throw new InvalidInputException(e.getMessage());
        }
    }

    static JobDto mapJob(ResultSet rst) throws SQLException {
        return new JobDto(
                rst.getInt("job_id"),
                rst.getString("title"),
                rst.getString("description"),
                rst.getDouble("budget"),
                rst.getString("status"),
                rst.getString("client_name"),
                rst.getString("required_skills")
        );
    }

    static ContractDto mapContract(ResultSet rst) throws SQLException {
        return new ContractDto(
                rst.getInt("contract_id"),
                rst.getInt("job_id"),
                rst.getString("job_title"),
                rst.getString("client_name"),
                rst.getString("freelancer_name"),
                rst.getDouble("agreed_amount"),
                rst.getString("status")
        );
    }

    static ReviewDto mapReview(ResultSet rst) throws SQLException {
        return new ReviewDto(
                rst.getInt("review_id"),
                rst.getInt("contract_id"),
                rst.getString("reviewer_username"),
                rst.getString("reviewee_username"),
                rst.getInt("rating"),
                rst.getString("comment")
        );
    }
}
