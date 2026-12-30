package com.example.shop.product.controller;

import com.example.shop.product.dto.ProductRequest;
import com.example.shop.product.dto.ProductResponse;
import com.example.shop.product.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// 상품 API. GET /products, GET /products/{id}, POST /products, PATCH /products/{id}/stock?quantity=
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<ProductResponse> list() {
        return productService.list();
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return productService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse register(@Valid @RequestBody ProductRequest req) {
        return productService.register(req);
    }

    // 재고 차감. 주문 서비스가 호출한다
    @PatchMapping("/{id}/stock")
    public ProductResponse decreaseStock(@PathVariable Long id, @RequestParam @Min(1) int quantity) {
        return productService.decreaseStock(id, quantity);
    }
}
