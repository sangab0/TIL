package com.example.shop.order;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 주문 서비스. 회원 확인 → 상품 확인 → 재고 차감 → 주문 저장
@Service
@RequiredArgsConstructor // final 필드만 생성자를 만들어준다. 생성자 주입을 위해 필요하다
public class OrderService {

    // TODO 2-3-2. 필요한 리포지토리 세 개를 주입받는다 (회원, 상품, 주문)
    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    // 여기서 final은 불변으로 만들어줌 왜 레포지토리를 호출할 때 불변으로 만드는지?
    // final로 선언하면 해당 필드가 한 번 초기화되면 변경할 수 없도록 보장합니다. 이는 서비스 클래스에서 레포지토리 인스턴스가 변경되지
    // 않도록 하여 안정성을 높이고, 의도치 않은 변경으로 인한 버그를 방지하는 데 도움이 됩니다. 또한, 스프링에서는 일반적으로 레포지토리를
    // 싱글톤으로 관리하므로, final로 선언하여 불변성을 유지하는 것이 권장됩니다.
    // 싱글톤 객체는 애플리케이션 전체에서 하나의 인스턴스만 존재하며, 여러 곳에서 공유됩니다. 따라서 싱글톤 객체를 final로 선언하면 해당
    // 객체가 한 번 초기화된 후에는 변경되지 않음을 보장할 수 있습니다. 이는 멀티스레드 환경에서 안전성을 높이고, 의도치 않은 상태 변경으로
    // 인한 문제를 예방하는 데 도움이 됩니다.
    // 싱글톤 객체는 어떻게 생겼냐면 ?
    // 싱글톤 객체는 클래스의 인스턴스가 애플리케이션 전체에서 하나만 존재하도록 보장하는 디자인 패턴입니다. 일반적으로 싱글톤 객체는 다음과 같은
    // 특징을 가집니다:
    // 1. 단일 인스턴스: 클래스의 인스턴스가 애플리케이션 전체에서 하나만 존재합니다. 이를 통해 리소스 사용을 최소화하고, 상태를 공유할 수
    // 있습니다.
    // 2. 전역 접근: 싱글톤 객체는 전역적으로 접근할 수 있는 방법을 제공합니다. 일반적으로 정적 메서드를 통해 인스턴스에 접근하며, 이를
    // 통해 어디서든 동일한 인스턴스를 사용할 수 있습니다.
    // 3. 상태 공유: 싱글톤 객체는 애플리케이션 전체에서 상태를 공유할 수 있습니다. 이는 여러 컴포넌트 간에 데이터를 공유하거나, 설정
    // 정보를 유지하는 데 유용합니다.

    // TODO 2-3-3. 주문 생성: create(OrderRequest req)
    // ① 회원을 찾는다. 없으면 NotFoundException("회원이 없습니다")
    // ② 상품을 찾는다. 없으면 NotFoundException("상품이 없습니다")
    // ③ simulateProcessingTime() 을 부른다 (아래에 미리 만들어 둔 메서드)
    // ④ 상품의 재고를 줄인다
    // ⑤ 주문을 저장하고 OrderResponse로 돌려준다
    // 회원 확인부터 주문 저장까지가 한 트랜잭션으로 묶여야 한다
    @Transactional
    public OrderResponse create(OrderRequest req) {
        Member member = memberRepository.findById(req.getMemberId())
                .orElseThrow(() -> new NotFoundException("회원이 없습니다"));
        // 예외처리는 없을 때 null이 나오기 때문에 해야함

        Product product = productRepository.findById(req.getProductId())
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));

        simulateProcessingTime();

        product.reduceStock(req.getQuantity());

        Order order = orderRepository.save(Order.of(member, product, req.getQuantity()));

        return OrderResponse.from(order);
    }

    // 조회는 readOnly = true를 붙여서 트랜잭션을 읽기 전용으로 설정하면 성능 최적화에 도움이 된다, 더티체크 가능하다.
    @Transactional(readOnly = true)
    // TODO 2-3-4. 회원별 주문 조회: listByMember(Long memberId)
    public List<OrderResponse> listByMember(Long memberId) {
        return orderRepository.findByMemberId(memberId).stream().map(OrderResponse::from).toList();
    }

    // 실제 주문은 결제 확인처럼 시간이 걸리는 일을 한다. 여기서는 0.2초 기다리는 것으로 흉내 낸다
    // (미리 만들어 둔 메서드. 실습 A-3에서 주문 부하를 줄 때 이 0.2초가 쌓인다)
    private void simulateProcessingTime() {
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
