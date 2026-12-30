package com.example.shop.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;


// 들어온 요청과 나간 응답, 걸린 시간을 로그로 남긴다
@Slf4j
@Component
public class LoggingFilter implements GlobalFilter, Ordered{


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
            long start =  System.currentTimeMillis();
            ServerHttpRequest req = exchange.getRequest();
            String id = req.getHeaders().getFirst(RequestIdFilter.HEADER);
            log.info("[{}] 요청 {} {}", id, req.getMethod(), req.getURI().getPath());

            return chain.filter(exchange).then(Mono.fromRunnable(
                () -> log.info("[{}] 응답 {} {}ms", id, exchange.getResponse().getStatusCode(),
                                    System.currentTimeMillis() - start )
            ));


    }

    @Override
    public int getOrder(){
        return -2;
    }
}
