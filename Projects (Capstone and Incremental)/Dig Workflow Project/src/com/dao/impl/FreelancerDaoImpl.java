package com.dao.impl;

import com.dao.FreelancerDao;
import com.dto.ContractDto;
import com.dto.JobDto;
import com.dto.ReviewDto;
import com.exception.InvalidInputException;
import com.repository.FreelancerRepository;

import java.util.List;

public class FreelancerDaoImpl implements FreelancerDao {
    FreelancerRepository freelancerRepository = new FreelancerRepository();

    @Override
    public void addSkill(String username, String skillName) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (skillName == null || skillName.isBlank()) {
            throw new InvalidInputException("Skill name cannot be blank");
        }
        freelancerRepository.addSkill(username.trim(), skillName.trim());
    }

    @Override
    public List<JobDto> getOpenJobs() {
        return freelancerRepository.getOpenJobs();
    }

    @Override
    public void submitProposal(String username, int jobId, double proposedAmount, String coverLetter) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        if (jobId <= 0) {
            throw new InvalidInputException("Job ID must be positive");
        }
        if (proposedAmount <= 0) {
            throw new InvalidInputException("Proposed amount must be positive");
        }
        freelancerRepository.submitProposal(
                username.trim(),
                jobId,
                proposedAmount,
                coverLetter == null ? "" : coverLetter.trim()
        );
    }

    @Override
    public List<ContractDto> getMyContracts(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return freelancerRepository.getMyContracts(username.trim());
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
        freelancerRepository.recordReview(username.trim(), contractId, rating, comment == null ? "" : comment.trim());
    }

    @Override
    public List<ReviewDto> getMyReviews(String username) {
        if (username == null || username.isBlank()) {
            throw new InvalidInputException("Username cannot be blank");
        }
        return freelancerRepository.getMyReviews(username.trim());
    }
}
