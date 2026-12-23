package com.example.shop.product;

import org.springframework.data.jpa.repository.JpaRepository;

// 상품 리포지토리
public interface ProductRepository extends JpaRepository<Product, Long> {
}
