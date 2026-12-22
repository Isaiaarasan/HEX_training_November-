package com.dto;

public record ReviewDto(
        int reviewId,
        int contractId,
        String reviewerUsername,
        String revieweeUsername,
        int rating,
        String comment
) {
}
