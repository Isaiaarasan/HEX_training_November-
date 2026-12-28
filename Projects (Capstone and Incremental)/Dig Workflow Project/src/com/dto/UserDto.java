package com.dto;

public record UserDto(
        int id,
        String username,
        String role,
        boolean isActive
) {
}
