package com.example.shop.client;

import com.example.shop.client.dto.MemberDetail;
import com.example.shop.common.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

// 모놀리식의 회원 API 를 호출한다
// TODO D4-5. (실습 A-4) common/RestClientConfig 에 @LoadBalanced 빌더를 만들고, 생성자에서 @LoadBalanced RestClient.Builder 로 받는다
@Component
public class MemberClient {

    private final RestClient restClient;

    public MemberClient(@LoadBalanced RestClient.Builder builder,
                        @Value("${shop.shop-monolith.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // GET /members/{id}. 회원이 없으면 모놀리식이 404 를 준다
    public MemberDetail findByMemberId(Long memberId) {
        try {
            return restClient.get().uri("/members/{id}", memberId)
                    .retrieve()
                    .body(MemberDetail.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("회원이 없습니다");
        }
    }
}
