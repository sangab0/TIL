package com.example.shop.order;

import java.time.LocalDateTime;

// 주문 응답
public record OrderResponse(
        Long id,
        Long memberId,
        Long productId,
        String productName,
        int quantity,
        int totalPrice,
        LocalDateTime createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getMember().getId(),
                order.getProduct().getId(),
                order.getProduct().getName(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getCreatedAt());
    }
}
