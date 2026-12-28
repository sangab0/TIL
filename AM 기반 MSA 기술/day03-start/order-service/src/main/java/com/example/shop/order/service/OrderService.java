package com.example.shop.order.service;

import com.example.shop.client.MemberClient;
import com.example.shop.client.ProductClient;
import com.example.shop.client.dto.ProductDetail;
import com.example.shop.order.dto.OrderRequest;
import com.example.shop.order.dto.OrderResponse;
import com.example.shop.order.entity.Order;
import com.example.shop.order.repository.OrderRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 주문 서비스. 회원 확인 → 상품 확인 → 재고 차감 → 주문 저장
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MemberClient memberClient;
    private final ProductClient productClient;

    // 이 트랜잭션은 HTTP 호출 두 번과 0.2초 대기 동안 DB 연결을 붙잡는다. 그동안 연결 5개가 금방 바닥난다
    @Transactional
    public OrderResponse create(OrderRequest req) {
        // 멤버 있는지 없는지 체크
        memberClient.findByMemberId(req.memberId());
        // 상품이 있는지 없는지 체크
        ProductDetail product = productClient.findByProductId(req.productId());

        simulateProcessingTime();

        // 상품 재고 감소. 모놀리식에서 바로 커밋되므로, 뒤의 주문 저장이 실패해도 재고는 되돌아가지 않는다
        productClient.decreaseStock(req.productId(), req.quantity());

        Order order = orderRepository.save(
                Order.of(req.memberId(), req.productId(), product.price(), req.quantity()));
        return OrderResponse.from(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listByMember(Long memberId) {
        return orderRepository.findByMemberId(memberId).stream().map(OrderResponse::from).toList();
    }

    // 실제 주문은 결제 확인처럼 시간이 걸리는 일을 한다. 여기서는 0.2초 기다리는 것으로 흉내 낸다
    private void simulateProcessingTime() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
