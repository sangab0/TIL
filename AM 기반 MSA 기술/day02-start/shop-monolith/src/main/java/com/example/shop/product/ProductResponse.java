package com.example.shop.product;

// 상품 응답
public record ProductResponse(Long id, String name, int price, int stock, String origin) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getPrice(), product.getStock(),
                product.getOrigin());
    }
}
