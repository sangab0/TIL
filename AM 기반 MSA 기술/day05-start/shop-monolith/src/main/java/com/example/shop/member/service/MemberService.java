package com.example.shop.member.service;

import com.example.shop.client.OrderClient;
import com.example.shop.client.dto.OrderDetail;
import com.example.shop.common.BusinessException;
import com.example.shop.common.NotFoundException;
import com.example.shop.common.UnauthorizedException;
import com.example.shop.member.dto.LoginResponse;
import com.example.shop.member.dto.MemberRequest;
import com.example.shop.member.dto.MemberResponse;
import com.example.shop.member.entity.Member;
import com.example.shop.member.repository.MemberRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.shop.member.dto.LoginRequest;

// 회원 가입과 조회
@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final OrderClient orderClient;
    private final JwtProvider jwtProvider;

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

    public List<OrderDetail> orders(Long id) {
        return orderClient.findByMember(id);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req){
        Member member = memberRepository.findByEmail(req.email())
                        .orElseThrow(() -> new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다"));

        if(!passwordEncoder.matches(req.password(), member.getPassword())){
            throw new UnauthorizedException("이메일 또는 비밀번호가 올바르지 않습니다");
        }

        return new LoginResponse(jwtProvider.issue(member));
    }

}
