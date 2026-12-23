package com.example.shop.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

// 주문 리포지토리
public interface OrderRepository extends JpaRepository<Order, Long> {

    // TODO 2-2. 회원 id로 주문 목록을 찾는 메서드를 선언한다 (메서드 이름으로 쿼리 만들기)
    List<Order> findByMemberId(Long memberId);
    
}
