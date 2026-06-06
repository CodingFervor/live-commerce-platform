package com.live.live;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.live.live", "com.live.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.live")
public class LiveApplication {
    public static void main(String[] args) { SpringApplication.run(LiveApplication.class, args); }
}
