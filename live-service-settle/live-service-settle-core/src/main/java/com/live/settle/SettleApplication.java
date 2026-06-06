package com.live.settle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.live.settle", "com.live.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.live")
public class SettleApplication {
    public static void main(String[] args) { SpringApplication.run(SettleApplication.class, args); }
}
