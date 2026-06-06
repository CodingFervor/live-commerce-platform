package com.live.pay;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.live.pay", "com.live.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.live")
public class PayApplication {
    public static void main(String[] args) { SpringApplication.run(PayApplication.class, args); }
}
