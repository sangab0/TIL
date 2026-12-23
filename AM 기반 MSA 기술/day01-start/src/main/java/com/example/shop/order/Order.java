package com.example.shop.order;

import com.example.shop.member.Member;
import com.example.shop.product.Product;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// 주문 엔티티. 테이블 이름은 orders (order는 SQL 예약어라 쓸 수 없다)
@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {

    // Entity -> Controller // 바텀업
    // 모든 코드가 설계가 다 되어 있어야 함 -> 안정적으로 코드 쓸 수 있고
    // 코드를 쓰면서 빨간줄 단 하나도 보지 않을 수 있음
    // 데이터 구조 설계가 잘 되어있고, 모든 명세가 잘 나와있으면

    // Controller -> Entity // 탑다운
    // API 명세대로 하위 계층에 있는 메서드들이 뭘 해야할 지 좀 명확하게 볼 수 있음
    // 다만 만들 때마다 빨간줄이 보일 것.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO 2-1-1. 주문한 회원: Member를 @ManyToOne(지연 로딩)으로 참조한다. 컬럼 이름 member_id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    // TODO 2-1-2. 주문한 상품: Product를 @ManyToOne(지연 로딩)으로 참조한다. 컬럼 이름 product_id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;

    // TODO 2-1-3. 수량(quantity), 총액(totalPrice), 주문 시각(createdAt) 필드를 만든다
    @Column(nullable = false)
    private int quantity;

    @Column(nullable = false)
    private int totalPrice;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // TODO 2-1-4. 정적 생성 메서드 of(member, product, quantity)
    // 총액 = 상품 가격 × 수량, 주문 시각 = 지금
    public static Order of(Member member, Product product, int quantity) {
        Order order = new Order();
        order.member = member;
        order.product = product;
        order.quantity = quantity;
        order.totalPrice = product.getPrice() * quantity;
        order.createdAt = LocalDateTime.now();
        return order;
    }
}
