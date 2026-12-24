package com.example.shop.order.dto;

import com.example.shop.order.entity.Order;
import java.time.LocalDateTime;

// 주문 응답
public record OrderResponse(
        Long id,
        Long memberId,
        Long productId,
        int quantity,
        int totalPrice,
        LocalDateTime createdAt) {

    public static OrderResponse from(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getMemberId(),
                order.getProductId(),
                order.getQuantity(),
                order.getTotalPrice(),
                order.getCreatedAt());
    }
}
