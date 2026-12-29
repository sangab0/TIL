package com.example.shop.order.controller;

import com.example.shop.order.dto.OrderRequest;
import com.example.shop.order.dto.OrderResponse;
import com.example.shop.order.service.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 주문 API. POST /orders, GET /orders?memberId=1
// TODO D3-3. (실습 A-3) 요청 헤더 X-From-Gateway 를 받아 로그로 찍고, 응답 헤더 X-Served-By 에 HOSTNAME(컨테이너 ID)을 넣는다
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    // 컨테이너 안에서 HOSTNAME 은 컨테이너 ID 다. 어느 인스턴스가 받았는지 알려 준다
    private static final String INSTANCE = System.getenv().getOrDefault("HOSTNAME", "local");

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@Valid @RequestBody OrderRequest req,
                                @RequestHeader(value = "X-From-Gateway", required = false) String fromGateway,
                                HttpServletResponse response) {
        log.info("주문 생성 instance={} X-From-Gateway={}", INSTANCE, fromGateway);
        response.setHeader("X-Served-By", INSTANCE);
        return orderService.create(req);
    }

    @GetMapping
    public List<OrderResponse> listByMember(@RequestParam Long memberId,
                                            @RequestHeader(value = "X-From-Gateway", required = false) String fromGateway,
                                            HttpServletResponse response) {
        log.info("주문 조회 instance={} X-From-Gateway={}", INSTANCE, fromGateway);
        response.setHeader("X-Served-By", INSTANCE);
        return orderService.listByMember(memberId);
    }
}
