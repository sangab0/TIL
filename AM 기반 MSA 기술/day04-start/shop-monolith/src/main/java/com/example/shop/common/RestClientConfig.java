package com.example.shop.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;

@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    RestClient.Builder loadBalancedRestClienBuilder(){
        return RestClient.builder();
    }

    @Bean
    @Primary
    RestClient.Builder restClientBuilder(){
        return RestClient.builder();
    }

}
