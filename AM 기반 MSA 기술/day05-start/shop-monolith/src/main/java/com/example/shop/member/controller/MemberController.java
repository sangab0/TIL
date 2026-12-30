package com.example.shop.member.controller;

import com.example.shop.client.dto.OrderDetail;
import com.example.shop.member.dto.MemberRequest;
import com.example.shop.member.dto.MemberResponse;
import com.example.shop.member.dto.LoginRequest;
import com.example.shop.member.dto.LoginResponse;
import com.example.shop.member.service.MemberService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 회원 API. POST /members, GET /members/{id}, GET /members/{id}/orders
// TODO D5-3. (실습 A-2) POST /members/login 을 만든다. LoginRequest(email, password) → LoginResponse(accessToken). 토큰은 member/service/JwtProvider 가 만든다
@Slf4j
@RestController
@RequestMapping("/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse join(@Valid @RequestBody MemberRequest req) {
        return memberService.join(req);
    }

    @GetMapping("/{id}")
    public MemberResponse get(@PathVariable Long id) {
        return memberService.get(id);
    }

    // TODO B2-5-2. (실습 B-1) GET /members/{id}/orders 를 만든다. memberService.orders(id) 를 돌려준다
    @GetMapping("/{id}/orders")
    public List<OrderDetail> orders(@PathVariable Long id) {
        // 본인 확인은 게이트웨이(OwnerCheckFilter)가 한다
        return memberService.orders(id);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req){
        return memberService.login(req);
    }

}
