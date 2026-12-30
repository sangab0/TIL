package com.example.shop.gateway.filter;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered{

    public static final String USER_ID = "X-User-Id";
    private final SecretKey key;

    public JwtAuthenticationFilter(@Value("${jwt.secret}") String secret){
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){

        ServerHttpRequest request = exchange.getRequest().mutate()
                                        .headers(h-> h.remove(USER_ID))
                                        .build();

        if(isOpen(request)){
            return chain.filter(exchange.mutate().request(request).build());
        }

        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if(header == null || !header.startsWith("Bearer ")){
            return unauthorized(exchange, "로그인이 필요합니다");
        }

        try{
            // 클레임 분석
            Claims claims = Jwts.parser().verifyWith(key).build()
                            .parseSignedClaims(header.substring(7)).getPayload();
            ServerHttpRequest verified = request.mutate()
                                        .header(USER_ID, claims.getSubject())
                                        .build();
            return chain.filter(exchange.mutate().request(verified).build());
        }catch(JwtException | IllegalArgumentException e){
            return unauthorized(exchange, "토큰이 올바르지 않습니다");
        }

    }

    // 로그인 없이 부를 수 있는 것들: 상품 목록, 회원 가입, 로그인, CORS(OPTIONS)
    private boolean isOpen(ServerHttpRequest request){
        String path = request.getPath().value();
        HttpMethod method = request.getMethod();
        if(method == HttpMethod.OPTIONS){
            return true;
        }

        if(method == HttpMethod.POST && (path.equals("/members/login") || path.equals("/members"))){
            return true;
        }

        if (method == HttpMethod.GET && (path.equals("/products") || path.startsWith("/products/"))){
            return true;
        }
        return false;
    }

    // unauthorized: 인증이 안 됐으니 401 과 이유를 돌려준다
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message){
        ServerHttpResponse response  = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        String requestId = exchange.getRequest().getHeaders().getFirst(RequestIdFilter.HEADER);
        String body = "{\"message\":\"" + message + "\",\"requestId\":\"" + requestId + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }


    @Override
    public int getOrder(){
        return -1;
    }

}
