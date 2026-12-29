package com.example.shop.client.dto;

// 모놀리식의 상품 응답 가운데 주문에 필요한 것만 받는다
public record ProductDetail(Long id, String name, int price, int stock) {
}
