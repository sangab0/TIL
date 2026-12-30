package com.example.shop.order.repository;

import com.example.shop.order.entity.Order;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// 주문 리포지토리
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByMemberId(Long memberId);
}
