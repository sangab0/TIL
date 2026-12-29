package com.example.shop.common;

// 대상을 찾지 못했을 때 던진다 → 404
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
