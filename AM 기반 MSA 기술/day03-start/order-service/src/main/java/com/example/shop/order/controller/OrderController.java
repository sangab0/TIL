package com.example.shop.order.controller;

import com.example.shop.order.dto.OrderRequest;
import com.example.shop.order.dto.OrderResponse;
import com.example.shop.order.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 주문 API. POST /orders, GET /orders?memberId=1
// TODO D3-3. (실습 A-3) 요청 헤더 X-From-Gateway 를 받아 로그로 찍고, 응답 헤더 X-Served-By 에 HOSTNAME(컨테이너 ID)을 넣는다
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest req) {
        return orderService.create(req);
    }

    @GetMapping
    public List<OrderResponse> listByMember(@RequestParam Long memberId) {
        return orderService.listByMember(memberId);
    }
}
