package com.example.shop.member;

import com.example.shop.common.BusinessException;
import com.example.shop.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// 회원 가입과 조회
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public MemberResponse join(MemberRequest req) {
        if (memberRepository.existsByEmail(req.email())) {
            throw new BusinessException("이미 가입한 이메일입니다");
        }
        Member member = Member.of(req.email(), passwordEncoder.encode(req.password()), req.name());
        return MemberResponse.from(memberRepository.save(member));
    }

    @Transactional(readOnly = true)
    public MemberResponse get(Long id) {
        return memberRepository.findById(id)
                .map(MemberResponse::from)
                .orElseThrow(() -> new NotFoundException("회원이 없습니다"));
    }

    // TODO B2-5-1. (실습 B-1) 회원의 주문 내역을 주는 orders(Long id) 를 만든다
    //   주문 데이터는 이제 주문 서비스에 있다. OrderClient 로 물어보고 List<OrderSummary> 를 돌려준다
}
