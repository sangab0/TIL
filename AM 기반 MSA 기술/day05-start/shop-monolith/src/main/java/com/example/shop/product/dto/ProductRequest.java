package com.example.shop.product.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

// 상품 등록 요청
public record ProductRequest(
        @NotBlank String name,
        @Min(0) int price,
        @Min(0) int stock,
        String origin) {
}
