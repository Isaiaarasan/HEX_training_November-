package com.dto;

public record JobDto(
        int jobId,
        String title,
        String description,
        double budget,
        String status,
        String clientName,
        String requiredSkills
) {
}
