package com.example.shop.common;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

// 빌더를 둘 둔다
// - 이름으로 부르는 빌더(@LoadBalanced): http://서비스이름 을 Eureka 에서 찾아 인스턴스 하나로 보낸다. 우리 클라이언트가 쓴다
// - 평범한 빌더(@Primary): Eureka 클라이언트가 Eureka 서버와 이야기할 때 쓴다
//   이게 없으면 Eureka 클라이언트가 @LoadBalanced 빌더를 집어 가서, Eureka 서버 주소를 Eureka 에서 찾으려다 순환 참조로 실패한다
@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClientBuilder(HopRecorder hopRecorder) {
        // 시연용: 부를 때마다 X-Hop 응답 헤더에 기록한다 (HopRecorder)
        return RestClient.builder().requestInterceptor(hopRecorder);
    }

    @Bean
    @Primary
    RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
