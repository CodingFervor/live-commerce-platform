package com.live.pay.service;

import com.live.common.core.result.R;

public interface PayService {
    R<String> createPayment(String orderNo, Long userId, String amount, String channel);
    R<Void> handlePayCallback(String channel, String callbackData);
    R<Void> refund(String orderNo, String amount, String reason);
}
