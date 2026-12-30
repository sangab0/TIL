package com.example.shop.gateway.ratelimit;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.example.shop.gateway.filter.JwtAuthenticationFilter;

import reactor.core.publisher.Mono;

// 요청을 셀 기준: 게이트웨이가 붙인 X-User-Id (회원별로 센다)
@Component
public class MemberKeyResolver implements KeyResolver{

    @Override
    public Mono<String> resolve(ServerWebExchange exchange){
        return Mono.justOrEmpty(exchange.getRequest().getHeaders().getFirst(JwtAuthenticationFilter.USER_ID));
    }

}
