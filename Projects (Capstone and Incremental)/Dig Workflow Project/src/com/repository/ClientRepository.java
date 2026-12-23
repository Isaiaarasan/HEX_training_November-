package com.repository;

import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ProposalMatchDto;
import com.exception.InvalidInputException;
import com.utility.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientRepository {

    public void postJob(String username, String title, String description, double budget, List<String> requiredSkills) {
        try (Connection con = DBConnection.requireConnection()) {
            con.setAutoCommit(false);
            try {
                int[] clientIds = getClientIdsByUsername(con, username);
                int jobId = insertJob(con, clientIds[0], clientIds[1], title, description, budget);
                linkJobSkills(con, clientIds[0], clientIds[1], jobId, requiredSkills);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new InvalidInputException("Failed to post job: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error posting job: " + e.getMessage());
        }
    }

    public List<JobDto> getClientJobs(String username) {
        List<JobDto> list = new ArrayList<>();
        String sql = """
                SELECT j.job_id, j.title, j.description, j.budget, j.status,
                       c.full_name AS client_name,
                       COALESCE(GROUP_CONCAT(DISTINCT s.skill_name ORDER BY s.skill_name SEPARATOR ', '), 'None') AS required_skills
                FROM jobs j
                JOIN client c ON j.client_user_id = c.user_id AND j.client_id = c.client_id
                JOIN users u ON c.user_id = u.id
                LEFT JOIN job_skills js ON j.client_user_id = js.client_user_id
                     AND j.client_id = js.client_id AND j.job_id = js.job_id
                LEFT JOIN skills s ON js.skill_id = s.skill_id
                WHERE u.username = ?
                GROUP BY j.job_id, j.title, j.description, j.budget, j.status, c.full_name
                ORDER BY j.job_id DESC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    list.add(RepoHelper.mapJob(rst));
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch client jobs: " + e.getMessage());
        }
        return list;
    }

    public List<ProposalMatchDto> getProposalsRankedBySkillMatch(String username, int jobId) {
        List<ProposalMatchDto> list = new ArrayList<>();
        String sql = """
                SELECT p.proposal_id, p.job_id, p.freelancer_id, f.full_name AS freelancer_name,
                       p.proposed_amount, p.status,
                       (SELECT COUNT(*) FROM job_skills js
                        JOIN freelancer_skills fs ON js.skill_id = fs.skill_id
                        WHERE js.job_id = p.job_id
                          AND fs.freelancer_user_id = p.freelancer_user_id
                          AND fs.freelancer_id = p.freelancer_id) AS matched_skills,
                       (SELECT COUNT(*) FROM job_skills js2 WHERE js2.job_id = p.job_id) AS total_job_skills,
                       COALESCE(GROUP_CONCAT(DISTINCT s.skill_name ORDER BY s.skill_name SEPARATOR ', '), 'None') AS freelancer_skills
                FROM proposals p
                JOIN users u ON p.client_user_id = u.id
                JOIN freelancer f ON p.freelancer_user_id = f.user_id AND p.freelancer_id = f.freelancer_id
                LEFT JOIN freelancer_skills fs2 ON f.user_id = fs2.freelancer_user_id AND f.freelancer_id = fs2.freelancer_id
                LEFT JOIN skills s ON fs2.skill_id = s.skill_id
                WHERE u.username = ? AND p.job_id = ?
                GROUP BY p.proposal_id, p.job_id, p.freelancer_id, f.full_name,
                         p.proposed_amount, p.status, p.freelancer_user_id
                ORDER BY matched_skills DESC, p.proposed_amount ASC
                """;
        try (Connection con = DBConnection.requireConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setInt(2, jobId);
            try (ResultSet rst = stmt.executeQuery()) {
                while (rst.next()) {
                    list.add(new ProposalMatchDto(
                            rst.getInt("proposal_id"),
                            rst.getInt("job_id"),
                            rst.getInt("freelancer_id"),
                            rst.getString("freelancer_name"),
                            rst.getDouble("proposed_amount"),
                            rst.getString("status"),
                            rst.getInt("matched_skills"),
                            rst.getInt("total_job_skills"),
                            rst.getString("freelancer_skills")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Unable to fetch proposals: " + e.getMessage());
        }
        return list;
    }

    public void acceptProposal(String username, int proposalId) {
        try (Connection con = DBConnection.requireConnection()) {
            con.setAutoCommit(false);
            try {
                String lookupSql = """
                        SELECT p.client_user_id, p.client_id, p.job_id,
                               p.freelancer_user_id, p.freelancer_id, p.proposed_amount, p.status
                        FROM proposals p
                        JOIN users u ON p.client_user_id = u.id
                        WHERE p.proposal_id = ? AND u.username = ?
                        """;
                int clientUserId, clientId, jobId, freelancerUserId, freelancerId;
                double agreedAmount;
                try (PreparedStatement stmt = con.prepareStatement(lookupSql)) {
                    stmt.setInt(1, proposalId);
                    stmt.setString(2, username);
                    try (ResultSet rst = stmt.executeQuery()) {
                        if (!rst.next()) {
                            throw new InvalidInputException("Proposal not found for your account: " + proposalId);
                        }
                        if (!"PENDING".equalsIgnoreCase(rst.getString("status"))) {
                            throw new InvalidInputException("Only PENDING proposals can be accepted.");
                        }
                        clientUserId = rst.getInt("client_user_id");
                        clientId = rst.getInt("client_id");
                        jobId = rst.getInt("job_id");
                        freelancerUserId = rst.getInt("freelancer_user_id");
                        freelancerId = rst.getInt("freelancer_id");
                        agreedAmount = rst.getDouble("proposed_amount");
                    }
                }

                RepoHelper.updateById(con, "UPDATE proposals SET status = ? WHERE proposal_id = ?", "ACCEPTED", proposalId);
                rejectOtherProposals(con, jobId, proposalId);
                RepoHelper.updateById(con, "UPDATE jobs SET status = ? WHERE job_id = ?", "IN_PROGRESS", jobId);
                insertContract(con, clientUserId, clientId, jobId, freelancerUserId, freelancerId, proposalId, agreedAmount);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new InvalidInputException("Failed to accept proposal: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error accepting proposal: " + e.getMessage());
        }
    }

    public void completeContractAndPay(String username, int contractId, double commissionRate) {
        try (Connection con = DBConnection.requireConnection()) {
            con.setAutoCommit(false);
            try {
                String lookupSql = """
                        SELECT c.client_user_id, c.client_id, c.job_id,
                               c.freelancer_user_id, c.freelancer_id, c.proposal_id,
                               c.agreed_amount, c.status
                        FROM contracts c
                        JOIN users u ON c.client_user_id = u.id
                        WHERE c.contract_id = ? AND u.username = ?
                        """;
                int clientUserId, clientId, jobId, freelancerUserId, freelancerId, proposalId;
                double agreedAmount;
                try (PreparedStatement stmt = con.prepareStatement(lookupSql)) {
                    stmt.setInt(1, contractId);
                    stmt.setString(2, username);
                    try (ResultSet rst = stmt.executeQuery()) {
                        if (!rst.next()) {
                            throw new InvalidInputException("Contract not found for your account: " + contractId);
                        }
                        if (!"ACTIVE".equalsIgnoreCase(rst.getString("status"))) {
                            throw new InvalidInputException("Only ACTIVE contracts can be completed.");
                        }
                        clientUserId = rst.getInt("client_user_id");
                        clientId = rst.getInt("client_id");
                        jobId = rst.getInt("job_id");
                        freelancerUserId = rst.getInt("freelancer_user_id");
                        freelancerId = rst.getInt("freelancer_id");
                        proposalId = rst.getInt("proposal_id");
                        agreedAmount = rst.getDouble("agreed_amount");
                    }
                }

                RepoHelper.updateById(con, "UPDATE contracts SET status = ? WHERE contract_id = ?", "COMPLETED", contractId);
                RepoHelper.updateById(con, "UPDATE jobs SET status = ? WHERE job_id = ?", "COMPLETED", jobId);

                double commission = Math.round(agreedAmount * commissionRate * 100.0) / 100.0;
                insertPayment(con, clientUserId, clientId, jobId, freelancerUserId, freelancerId, proposalId, contractId, agreedAmount, commission);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw new InvalidInputException("Failed to complete contract and pay: " + e.getMessage());
            }
        } catch (SQLException e) {
            throw new InvalidInputException("Database error completing contract: " + e.getMessage());
        }
    }

    public List<ContractDto> getClientContracts(String username) {
        List<ContractDto> list = new ArrayList<>();
        String sql = """
                SELECT c.contract_id, c.job_id, j.title AS job_title,
                       cl.full_name AS client_name, f.full_name AS freelancer_name,
                       c.agreed_amount, c.status
                FROM contracts c
                JOIN jobs j ON c.job_id = j.job_id
                JOIN client cl ON c.client_user_id = cl.user_id AND c.client_id = cl.client_id
                JOIN freelancer f ON c.freelancer_user_id = f.user_id AND c.freelancer_id = f.freelancer_id
                JOIN users u ON cl.user_id = u.id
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
        RepoHelper.recordContractReview(username, contractId, rating, comment, true);
    }

    private int[] getClientIdsByUsername(Connection con, String username) throws SQLException {
        String sql = "SELECT c.user_id, c.client_id FROM client c JOIN users u ON c.user_id = u.id WHERE u.username = ?";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rst = stmt.executeQuery()) {
                if (rst.next()) {
                    return new int[]{rst.getInt("user_id"), rst.getInt("client_id")};
                }
            }
        }
        throw new InvalidInputException("Client not found for username: " + username);
    }

    private int insertJob(Connection con, int clientUserId, int clientId, String title, String description, double budget) throws SQLException {
        String sql = "INSERT INTO jobs(client_user_id, client_id, title, description, budget, status) VALUES (?, ?, ?, ?, ?, 'OPEN')";
        try (PreparedStatement stmt = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, clientUserId);
            stmt.setInt(2, clientId);
            stmt.setString(3, title);
            stmt.setString(4, description);
            stmt.setDouble(5, budget);
            stmt.executeUpdate();
            try (ResultSet rst = stmt.getGeneratedKeys()) {
                rst.next();
                return rst.getInt(1);
            }
        }
    }

    private void linkJobSkills(Connection con, int clientUserId, int clientId, int jobId, List<String> requiredSkills) throws SQLException {
        String sql = "INSERT IGNORE INTO job_skills(client_user_id, client_id, job_id, skill_id) VALUES (?, ?, ?, ?)";
        for (String skill : requiredSkills) {
            if (skill == null || skill.isBlank()) {
                continue;
            }
            int skillId = RepoHelper.findOrCreateSkill(con, skill.trim());
            try (PreparedStatement stmt = con.prepareStatement(sql)) {
                stmt.setInt(1, clientUserId);
                stmt.setInt(2, clientId);
                stmt.setInt(3, jobId);
                stmt.setInt(4, skillId);
                stmt.executeUpdate();
            }
        }
    }

    private void rejectOtherProposals(Connection con, int jobId, int acceptedProposalId) throws SQLException {
        String sql = "UPDATE proposals SET status = 'REJECTED' WHERE job_id = ? AND proposal_id <> ? AND status = 'PENDING'";
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            stmt.setInt(2, acceptedProposalId);
            stmt.executeUpdate();
        }
    }

    private void insertContract(Connection con, int clientUserId, int clientId, int jobId,
                                int freelancerUserId, int freelancerId, int proposalId, double agreedAmount) throws SQLException {
        String sql = """
                INSERT INTO contracts(client_user_id, client_id, job_id,
                                      freelancer_user_id, freelancer_id, proposal_id, agreed_amount, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, 'ACTIVE')
                """;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, clientUserId);
            stmt.setInt(2, clientId);
            stmt.setInt(3, jobId);
            stmt.setInt(4, freelancerUserId);
            stmt.setInt(5, freelancerId);
            stmt.setInt(6, proposalId);
            stmt.setDouble(7, agreedAmount);
            stmt.executeUpdate();
        }
    }

    private void insertPayment(Connection con, int clientUserId, int clientId, int jobId,
                               int freelancerUserId, int freelancerId, int proposalId,
                               int contractId, double amount, double commission) throws SQLException {
        String sql = """
                INSERT INTO payments(client_user_id, client_id, job_id,
                                     freelancer_user_id, freelancer_id, proposal_id,
                                     contract_id, amount, commission, payment_status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'PAID')
                """;
        try (PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setInt(1, clientUserId);
            stmt.setInt(2, clientId);
            stmt.setInt(3, jobId);
            stmt.setInt(4, freelancerUserId);
            stmt.setInt(5, freelancerId);
            stmt.setInt(6, proposalId);
            stmt.setInt(7, contractId);
            stmt.setDouble(8, amount);
            stmt.setDouble(9, commission);
            stmt.executeUpdate();
        }
    }
}
