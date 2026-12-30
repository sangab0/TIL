package com.example.shop.gateway.ratelimit;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.cloud.gateway.filter.ratelimit.RateLimiter;
import org.springframework.stereotype.Component;

import reactor.core.publisher.Mono;

// 회원마다 10초에 3건까지 통과. 넘으면 429 Too Many Requests
@Component
public class MemoryRateLimiter implements RateLimiter<Object> {

    static final int LIMIT  = 3;
    static final long WINDOW_MILLIS = 10000;

    private final Map<String, Window> windows = new ConcurrentHashMap<>();

    @Override
    public Mono<Response> isAllowed(String routeId, String id){
        long now = System.currentTimeMillis();

        Window window = windows.compute(routeId + ":" + id, (key, old) ->
                        old == null || now - old.startedAt() >= WINDOW_MILLIS
                        ? new Window(now, 1)
                        : new Window(old.startedAt(), old.count() +1));
        boolean allowed = window.count() <= LIMIT;
        long remaining = Math.max(0, LIMIT - window.count());

        return Mono.just(new Response(allowed, Map.of("X-RateLimit-Remaining", String.valueOf(remaining))));

    }


    record Window(long startedAt, int count){}

    // 설정 클래스가 따로 없어서 빈 값을 돌려준다

    @Override
    public Map<String, Object> getConfig(){
        return Map.of();
    }

    @Override
    public Class<Object> getConfigClass() {
        return Object.class;
    }

    @Override
    public Object newConfig() {
        return new Object();
    }



}
