package com.live.mktg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.live.mktg", "com.live.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.live")
public class MktgApplication {
    public static void main(String[] args) { SpringApplication.run(MktgApplication.class, args); }
}
