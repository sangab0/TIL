package com.example.shop.client;

import com.example.shop.client.dto.ProductDetail;
import com.example.shop.common.BusinessException;
import com.example.shop.common.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

// 모놀리식의 상품 API 를 호출한다
// TODO D4-5. (실습 A-4) common/RestClientConfig 에 @LoadBalanced 빌더를 만들고, 생성자에서 @LoadBalanced RestClient.Builder 로 받는다
@Component
public class ProductClient {

    private final RestClient restClient;

    public ProductClient(@LoadBalanced RestClient.Builder builder,
                         @Value("${shop.shop-monolith.url}") String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    // GET /products/{id}. 상품이 없으면 모놀리식이 404 를 준다
    public ProductDetail findByProductId(Long productId) {
        try {
            return restClient.get().uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductDetail.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("상품이 없습니다");
        }
    }

    // PATCH /products/{id}/stock?quantity=. 재고가 부족하면 모놀리식이 409 를 준다
    public void decreaseStock(Long productId, int quantity) {
        try {
            restClient.patch().uri("/products/{id}/stock?quantity={quantity}", productId, quantity)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("상품이 없습니다");
        } catch (HttpClientErrorException.Conflict e) {
            throw new BusinessException("재고가 부족합니다");
        }
    }
}
