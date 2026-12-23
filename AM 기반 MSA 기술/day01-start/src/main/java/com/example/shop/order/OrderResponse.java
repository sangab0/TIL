package com.example.shop.order;

import java.time.LocalDateTime;

// 주문 응답. Order 엔티티를 완성한 뒤(TODO 2-1) from 메서드의 주석을 푼다
public record OrderResponse(
        Long id,
        Long memberId,
        Long productId,
        String productName,
        int quantity,
        int totalPrice,
        LocalDateTime createdAt) {

    // TODO 2-3-1. Order 엔티티를 완성했으면 아래 주석을 푼다
    // public static OrderResponse from(Order order) {
    //     return new OrderResponse(
    //             order.getId(),
    //             order.getMember().getId(),
    //             order.getProduct().getId(),
    //             order.getProduct().getName(),
    //             order.getQuantity(),
    //             order.getTotalPrice(),
    //             order.getCreatedAt());
    // }
}
