package com.example.shop.common;

// 토큰이 없거나 틀릴 때. 모놀리식이 401 을 주면 이것으로 바꿔 던진다
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
