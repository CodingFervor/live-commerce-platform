package com.live.order.controller;

import com.live.common.core.result.R;
import com.live.common.security.util.UserContext;
import com.live.order.dto.CreateOrderReq;
import com.live.order.dto.OrderDetailResp;
import com.live.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "订单接口")
@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @Operation(summary = "创建订单")
    @PostMapping
    public R<String> createOrder(@Valid @RequestBody CreateOrderReq req) {
        return orderService.createOrder(UserContext.getUserId(), req);
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{orderNo}")
    public R<OrderDetailResp> getOrderDetail(@PathVariable String orderNo) {
        return orderService.getOrderDetail(orderNo, UserContext.getUserId());
    }

    @Operation(summary = "取消订单")
    @PostMapping("/{orderNo}/cancel")
    public R<Void> cancelOrder(@PathVariable String orderNo, @RequestParam(required = false) String reason) {
        return orderService.cancelOrder(orderNo, UserContext.getUserId(), reason);
    }

    @Operation(summary = "确认收货")
    @PostMapping("/{orderNo}/confirm")
    public R<Void> confirmReceive(@PathVariable String orderNo) {
        return orderService.confirmReceive(orderNo, UserContext.getUserId());
    }
}
