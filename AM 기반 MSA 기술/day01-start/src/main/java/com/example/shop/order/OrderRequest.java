package com.example.shop.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 주문 요청. 완성돼 있다
public record OrderRequest(
        @NotNull Long memberId,
        @NotNull Long productId,
        @Min(1) int quantity) {
}
