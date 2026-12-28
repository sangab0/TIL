package com.example.shop.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 주문 요청
public record OrderRequest(
        @NotNull Long memberId,
        @NotNull Long productId,
        @Min(1) int quantity) {
}
