package com.dao;

import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ReviewDto;

import java.util.List;

public interface FreelancerDao {
    void addSkill(String username, String skillName);

    List<JobDto> getOpenJobs();

    void submitProposal(String username, int jobId, double proposedAmount, String coverLetter);

    List<ContractDto> getMyContracts(String username);

    void recordReview(String username, int contractId, int rating, String comment);

    List<ReviewDto> getMyReviews(String username);
}
