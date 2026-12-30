package com.example.shop.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class OwnerCheckFilter implements GlobalFilter, Ordered {

    private static final Pattern MEMBER_ORDERS = Pattern.compile("^/members/(\\d+)/orders$");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
        ServerHttpRequest request = exchange.getRequest();
        String userId = request.getHeaders().getFirst(JwtAuthenticationFilter.USER_ID);
        if (userId == null){
            return chain.filter(exchange);  // 열린 길로 들어온 요청이라 회원이 없다
        }

        String owner = null;
        Matcher m  = MEMBER_ORDERS.matcher(request.getPath().value());
        if(m.matches()){
            owner = m.group(1);
        } else if (request.getPath().value().endsWith("/orders")){
             owner = request.getQueryParams().getFirst("memberId");
        }

        if(owner != null && !owner.equals(userId)){
            return forbidden(exchange, "본인의 주문만 볼 수 있습니다");
        }

        return chain.filter(exchange);
    }

    private Mono<Void> forbidden(ServerWebExchange exchange, String message){
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.FORBIDDEN);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String requestId = exchange.getRequest().getHeaders().getFirst(RequestIdFilter.HEADER);
        String body = "{\"message\":\"" + message + "\",\"requestId\":\"" + requestId + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));

    }

    // 토큰 확인(-1) 다음에 돈다
    @Override
    public int getOrder(){
        return 0;
    }
}
