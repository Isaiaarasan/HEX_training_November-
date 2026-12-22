package com.dto;

public record PaymentDto(
        int paymentId,
        int contractId,
        String jobTitle,
        double amount,
        double commission,
        String paymentStatus
) {
}
