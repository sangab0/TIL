package com.example.shop.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

// 주문 요청. memberId 는 몸에 적어도 쓰지 않는다. 토큰으로 확인한 회원 번호로 바꾼다
public record OrderRequest(
        Long memberId,
        @NotNull Long productId,
        @Min(1) int quantity) {

    public OrderRequest withMemberId(Long memberId) {
        return new OrderRequest(memberId, productId, quantity);
    }
}
