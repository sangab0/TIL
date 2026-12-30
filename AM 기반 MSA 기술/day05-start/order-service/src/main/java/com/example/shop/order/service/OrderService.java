package com.example.shop.order.service;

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

// 주문 서비스. 재고 차감(상품 확인도 같이) → 주문 저장 (회원은 게이트웨이가 토큰으로 확인했다)
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    // 이 트랜잭션은 HTTP 호출과 0.2초 대기 동안 DB 연결을 붙잡는다. 그동안 연결 5개가 금방 바닥난다
    @Transactional
    public OrderResponse create(OrderRequest req) {
        // 회원 확인은 따로 하지 않는다. 게이트웨이가 토큰을 확인하고 X-User-Id 로 회원 번호를 넘겼다
        simulateProcessingTime();

        // 상품 재고 감소. 상품이 없거나(404) 재고가 모자라면(409) 여기서 멈춘다. 돌려받은 상품의 가격으로 주문한다
        // 모놀리식에서 바로 커밋되므로, 뒤의 주문 저장이 실패해도 재고는 되돌아가지 않는다
        ProductDetail product = productClient.decreaseStock(req.productId(), req.quantity());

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
