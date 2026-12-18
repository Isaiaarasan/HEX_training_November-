package com.dto;

public record ProductInfoDto(
        int productId,
        String name,
        double price,
        String categoryName) {
}