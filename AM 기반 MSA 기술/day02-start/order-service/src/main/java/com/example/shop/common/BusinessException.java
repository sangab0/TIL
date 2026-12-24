package com.example.shop.common;

// 비즈니스 규칙에 어긋났을 때 던진다 → 409
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
