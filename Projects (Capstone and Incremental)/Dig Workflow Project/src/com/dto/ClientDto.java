package com.dto;

public record ClientDto(
        int clientId,
        int userId,
        String fullName,
        String username,
        String email,
        String phone,
        String companyName
) {
}
