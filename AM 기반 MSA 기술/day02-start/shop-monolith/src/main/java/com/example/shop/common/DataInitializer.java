package com.example.shop.common;

import com.example.shop.member.Member;
import com.example.shop.member.MemberRepository;
import com.example.shop.product.Product;
import com.example.shop.product.ProductRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// 시작할 때 회원 1명과 상품 5개를 넣는다
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MemberRepository memberRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // TODO 1-5. 이미 데이터가 있으면 넣지 않고 끝낸다 (memberRepository.count() 가 0보다 크면 return)
        //   MariaDB 는 다시 띄워도 데이터가 남는다. 그대로 두면 같은 이메일을 또 넣다가 실행이 멈춘다
        memberRepository.save(Member.of("user@example.com", passwordEncoder.encode("password1234"), "홍길동"));
        productRepository.saveAll(List.of(
                Product.of("기계식 키보드", 89000, 1000000, "대한민국"),
                Product.of("무선 마우스", 35000, 500, "중국"),
                Product.of("27인치 모니터", 320000, 100, "대한민국"),
                Product.of("USB-C 허브", 42000, 300, "대만"),
                Product.of("노트북 거치대", 28000, 10, "베트남")));
    }
}
