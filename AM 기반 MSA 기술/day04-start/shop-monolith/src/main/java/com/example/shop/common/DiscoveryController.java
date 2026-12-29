package com.example.shop.common;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.cloud.client.discovery.DiscoveryClient;

@RestController
public class DiscoveryController {

    private final DiscoveryClient discoveryClient;

    public DiscoveryController(DiscoveryClient discoveryClient){
        this.discoveryClient = discoveryClient;
    }

    @GetMapping("/discovery")
    public Map<String, List<String>> discovery(){
            Map<String, List<String>> result = new LinkedHashMap<>();
            for(String serviceId : discoveryClient.getServices()){
                List<String> addresses = discoveryClient.getInstances(serviceId).stream()
                    .map(i ->i.getHost() + ":" + i.getPort())
                    .toList();
                result.put(serviceId, addresses);
            }
            return result;
    }
}
