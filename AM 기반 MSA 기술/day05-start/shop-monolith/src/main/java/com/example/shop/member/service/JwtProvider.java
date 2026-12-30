package com.example.shop.member.service;

import java.nio.charset.StandardCharsets;
import java.time.temporal.ChronoUnit;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.example.shop.member.entity.Member;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtProvider {

    private final SecretKey key;
    private final long exirationMinutes;

    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.expiration-minutes}") long exirationMinutes){
                            this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
                            this.exirationMinutes = exirationMinutes;
                        }
    public String issue(Member member){
        Instant now = Instant.now();
        return Jwts.builder()
                    .subject(String.valueOf(member.getId()))
                    .issuedAt(Date.from(now))
                    .expiration(Date.from(now.plus(exirationMinutes, ChronoUnit.MINUTES)))
                    .signWith(key)
                    .compact();

            }


}
