package com.live.pay.api.feign;

import com.live.common.core.result.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "live-service-pay", path = "/api/v1/pay")
public interface PayFeignClient {

    @PostMapping("/inner/create")
    R<String> createPayment(@RequestParam("orderNo") String orderNo,
                            @RequestParam("userId") Long userId,
                            @RequestParam("amount") String amount,
                            @RequestParam("channel") String channel);
}
