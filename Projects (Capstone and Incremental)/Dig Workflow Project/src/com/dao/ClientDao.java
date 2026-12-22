package com.dao;

import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ProposalMatchDto;

import java.util.List;

public interface ClientDao {
    void postJob(String username, String title, String description, double budget, List<String> requiredSkills);

    List<JobDto> getClientJobs(String username);

    List<ProposalMatchDto> getProposalsRankedBySkillMatch(String username, int jobId);

    void acceptProposal(String username, int proposalId);

    void completeContractAndPay(String username, int contractId);

    void completeContractAndPay(String username, int contractId, double commissionRate);

    List<ContractDto> getClientContracts(String username);

    void recordReview(String username, int contractId, int rating, String comment);
}
