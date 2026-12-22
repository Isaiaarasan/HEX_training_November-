package com.dto;

public record FreelancerDto(
        int freelancerId,
        int userId,
        String fullName,
        String username,
        String email,
        String phone,
        double hourlyRate,
        int experienceYears,
        String skills
) {
}
