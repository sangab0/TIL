package com.example.shop.product;

import com.example.shop.common.NotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 상품 목록, 조회, 등록, 재고 차감
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return productRepository.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return productRepository.findById(id)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
    }

    @Transactional
    public ProductResponse register(ProductRequest req) {
        Product product = Product.of(req.name(), req.price(), req.stock(), req.origin());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse decreaseStock(Long id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("상품이 없습니다"));
        product.decreaseStock(quantity);
        return ProductResponse.from(product);
    }
}
