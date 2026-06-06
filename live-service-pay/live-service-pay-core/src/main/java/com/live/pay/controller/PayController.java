package com.live.pay.controller;

import com.live.common.core.result.R;
import com.live.pay.service.PayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "支付接口")
@RestController
@RequestMapping("/api/v1/pay")
@RequiredArgsConstructor
public class PayController {

    private final PayService payService;

    @Operation(summary = "创建支付（内部）")
    @PostMapping("/inner/create")
    public R<String> createPayment(@RequestParam String orderNo, @RequestParam Long userId,
                                   @RequestParam String amount, @RequestParam String channel) {
        return payService.createPayment(orderNo, userId, amount, channel);
    }

    @Operation(summary = "微信支付回调")
    @PostMapping("/callback/wechat")
    public String wechatCallback(@RequestBody String callbackData) {
        payService.handlePayCallback("wechat", callbackData);
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
    }

    @Operation(summary = "支付宝回调")
    @PostMapping("/callback/alipay")
    public String alipayCallback(@RequestBody String callbackData) {
        payService.handlePayCallback("alipay", callbackData);
        return "success";
    }
}
