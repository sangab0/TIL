package com.example.shop.client;

import com.example.shop.client.dto.OrderDetail;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

// 주문 서비스의 주문 API 를 호출한다
// TODO D4-5. (실습 A-4) common/RestClientConfig 에 @LoadBalanced 빌더를 만들고, 생성자에서 @LoadBalanced RestClient.Builder 로 받는다
@Component
public class OrderClient {

    private final RestClient restClient;

    public OrderClient(@LoadBalanced RestClient.Builder builder,
                       @Value("${shop.order-service.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // GET /orders?memberId=. 회원의 주문 목록을 받는다
    public List<OrderDetail> findByMember(Long memberId) {
        return restClient.get().uri("/orders?memberId={id}", memberId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
