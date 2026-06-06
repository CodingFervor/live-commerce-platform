package com.live.msg;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(scanBasePackages = {"com.live.msg", "com.live.common"})
@EnableDiscoveryClient
public class MsgApplication {
    public static void main(String[] args) { SpringApplication.run(MsgApplication.class, args); }
}
