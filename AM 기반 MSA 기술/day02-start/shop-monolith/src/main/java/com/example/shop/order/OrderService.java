package com.example.shop.order;

import com.example.shop.common.NotFoundException;
import com.example.shop.member.Member;
import com.example.shop.member.MemberRepository;
import com.example.shop.product.Product;
import com.example.shop.product.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 주문 서비스. 회원 확인 → 상품 확인 → 재고 차감 → 주문 저장
@Service
@RequiredArgsConstructor
public class OrderService {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public OrderResponse create(OrderRequest req) {
        Member member = memberRepository.findById(req.memberId())
                .orElseThrow(() -> new NotFoundException("회원이 없습니다"));
        Product product = productRepository.findById(req.productId())
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
        simulateProcessingTime();
        product.decreaseStock(req.quantity());
        Order order = orderRepository.save(Order.of(member, product, req.quantity()));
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
