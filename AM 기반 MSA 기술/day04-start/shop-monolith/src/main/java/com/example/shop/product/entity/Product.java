package com.example.shop.product.entity;

import com.example.shop.common.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 상품 엔티티 (products 테이블)
@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // TODO 3-1. (실습 A-3) 아래 @Column 에 컬럼 이름을 적는다: @Column(name = "unit_price", nullable = false)
    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int stock;

    private String origin;

    public static Product of(String name, int price, int stock, String origin) {
        Product product = new Product();
        product.name = name;
        product.price = price;
        product.stock = stock;
        product.origin = origin;
        return product;
    }

    public void decreaseStock(int quantity) {
        if (stock < quantity) {
            throw new BusinessException("재고가 부족합니다");
        }
        stock -= quantity;
    }
}
