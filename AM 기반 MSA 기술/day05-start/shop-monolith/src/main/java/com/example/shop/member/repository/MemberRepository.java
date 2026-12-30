package com.example.shop.member.repository;

import com.example.shop.member.entity.Member;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// 회원 리포지토리
public interface MemberRepository extends JpaRepository<Member, Long> {

    boolean existsByEmail(String email);

    Optional<Member> findByEmail(String email);
}
