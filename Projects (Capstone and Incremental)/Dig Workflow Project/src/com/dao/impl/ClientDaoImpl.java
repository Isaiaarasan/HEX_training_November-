package com.dao.impl;

import com.dao.ClientDao;
import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ProposalMatchDto;
import com.exception.InvalidInputException;
import com.repository.ClientRepository;
import com.utility.ConfigUtil;
import com.utility.ProposalMatchSortUtility;

import java.util.List;

public class ClientDaoImpl implements ClientDao {
    ClientRepository clientRepository = new ClientRepository();

    @Override
    public void postJob(String username, String title, String description, double budget, List<String> requiredSkills) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (title == null || title.isBlank()) {
            throw new InvalidInputException("Job title cannot be blank");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidInputException("Job description cannot be blank");
        }
        if (budget <= 0) {
            throw new InvalidInputException("Job budget must be positive");
        }
        if (requiredSkills == null || requiredSkills.stream().noneMatch(s -> s != null && !s.isBlank())) {
            throw new InvalidInputException("At least one required skill must be provided");
        }
        clientRepository.postJob(username.trim(), title.trim(), description.trim(), budget, requiredSkills);
    }

    @Override
    public List<JobDto> getClientJobs(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return clientRepository.getClientJobs(username.trim());
    }

    @Override
    public List<ProposalMatchDto> getProposalsRankedBySkillMatch(String username, int jobId) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (jobId <= 0) {
            throw new InvalidInputException("Job ID must be positive");
        }
        return clientRepository.getProposalsRankedBySkillMatch(username.trim(), jobId)
                .stream()
                .sorted(new ProposalMatchSortUtility())
                .toList();
    }

    @Override
    public void acceptProposal(String username, int proposalId) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (proposalId <= 0) {
            throw new InvalidInputException("Proposal ID must be positive");
        }
        clientRepository.acceptProposal(username.trim(), proposalId);
    }

    @Override
    public void completeContractAndPay(String username, int contractId) {
        double commissionRate = ConfigUtil.getDouble("platform.commission.rate", "COMMISSION_RATE");
        completeContractAndPay(username, contractId, commissionRate);
    }

    @Override
    public void completeContractAndPay(String username, int contractId, double commissionRate) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (contractId <= 0) {
            throw new InvalidInputException("Contract ID must be positive");
        }
        if (commissionRate < 0 || commissionRate > 1) {
            throw new InvalidInputException("Commission rate must be between 0 and 1");
        }
        clientRepository.completeContractAndPay(username.trim(), contractId, commissionRate);
    }

    @Override
    public List<ContractDto> getClientContracts(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return clientRepository.getClientContracts(username.trim());
    }

    @Override
    public void recordReview(String username, int contractId, int rating, String comment) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (contractId <= 0) {
            throw new InvalidInputException("Contract ID must be positive");
        }
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Rating must be between 1 and 5");
        }
        clientRepository.recordReview(username.trim(), contractId, rating, comment == null ? "" : comment.trim());
    }
}
