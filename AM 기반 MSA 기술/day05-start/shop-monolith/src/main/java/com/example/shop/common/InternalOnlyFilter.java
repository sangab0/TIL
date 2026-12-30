package com.example.shop.common;

import java.io.IOException;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class InternalOnlyFilter extends OncePerRequestFilter{

    private final DiscoveryClient discoveryClient;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                    throws ServletException, IOException{
              String from = request.getRemoteAddr();
              if (from.equals("127.0.0.1") ||allowed().contains(from)){
                chain.doFilter(request,response);
                return;
              }

              log.warn("화이트리스트에 없는 곳에서 온 요청 {} {} from={}", request.getMethod(), request.getRequestURI(), from);
              response.setStatus(HttpServletResponse.SC_FORBIDDEN);
              response.setContentType(MediaType.APPLICATION_JSON_VALUE);
              response.setCharacterEncoding("UTF-8");
              response.getWriter().write("{\"message\":\"허용되지 않은 곳에서 온 요청입니다\"}");
        }

    // Eureka 에 등록된 모든 서비스의 모든 인스턴스 IP
    private Set<String> allowed(){
        return discoveryClient.getServices().stream()
                .flatMap(id-> discoveryClient.getInstances(id).stream())
                .map(ServiceInstance::getHost)
                .collect(Collectors.toSet());

    }

}
