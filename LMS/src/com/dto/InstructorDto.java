package com.dto;

public record InstructorDto(
        int id,
        String name,
        double salary,
        String username,
        String email,
        String contact,
        String city
) {
}
