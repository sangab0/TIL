package com.example.shop.common;


// 로그인 실패 때 쓴다 (401)
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message){
        super(message);
    }

}
