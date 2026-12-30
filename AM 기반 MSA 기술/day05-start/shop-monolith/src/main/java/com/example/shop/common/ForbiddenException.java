package com.example.shop.common;

// 로그인은 했지만 권한이 없을 때 (남의 주문 목록 등)
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
