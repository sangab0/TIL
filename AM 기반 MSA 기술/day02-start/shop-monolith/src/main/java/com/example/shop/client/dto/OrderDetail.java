package com.example.shop.client.dto;

import java.time.LocalDateTime;

// 주문 서비스의 주문 응답을 받는 그릇
public record OrderDetail(
        Long id,
        Long memberId,
        Long productId,
        int quantity,
        int totalPrice,
        LocalDateTime createdAt) {
}
