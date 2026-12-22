package com.dto;

public record ProposalMatchDto(
        int proposalId,
        int jobId,
        int freelancerId,
        String freelancerName,
        double proposedAmount,
        String status,
        int matchedSkills,
        int totalJobSkills,
        String freelancerSkills
) {
}
