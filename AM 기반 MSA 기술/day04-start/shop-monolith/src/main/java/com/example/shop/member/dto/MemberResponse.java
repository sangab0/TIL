package com.example.shop.member.dto;

import com.example.shop.member.entity.Member;

// 회원 응답. 비밀번호는 내보내지 않는다
public record MemberResponse(Long id, String email, String name) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getName());
    }
}
