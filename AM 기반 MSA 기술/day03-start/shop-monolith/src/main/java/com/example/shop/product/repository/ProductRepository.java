package com.example.shop.product.repository;

import com.example.shop.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

// 상품 리포지토리
public interface ProductRepository extends JpaRepository<Product, Long> {
}
