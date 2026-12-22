package com.dto;

public record ContractDto(
        int contractId,
        int jobId,
        String jobTitle,
        String clientName,
        String freelancerName,
        double agreedAmount,
        String status
) {
}
