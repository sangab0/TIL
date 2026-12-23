package com.example.shop.product;

// 상품 응답. 실습 A-3에서 origin(원산지)을 추가한다
public record ProductResponse(Long id, String name, int price, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock());
    }
}
