package com.live.order.api.feign;

import com.live.common.core.result.R;
import com.live.order.api.dto.OrderDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "live-service-order", path = "/api/v1/orders")
public interface OrderFeignClient {

    @GetMapping("/inner/{orderNo}")
    R<OrderDTO> getOrderByNo(@PathVariable("orderNo") String orderNo);
}
