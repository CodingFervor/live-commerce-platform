package com.live.data;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.live.data", "com.live.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.live")
public class DataApplication {
    public static void main(String[] args) { SpringApplication.run(DataApplication.class, args); }
}
