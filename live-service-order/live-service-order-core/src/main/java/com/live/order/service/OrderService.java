package com.live.order.service;

import com.live.common.core.result.R;
import com.live.order.dto.CreateOrderReq;
import com.live.order.dto.OrderDetailResp;

public interface OrderService {

    R<String> createOrder(Long userId, CreateOrderReq req);

    R<OrderDetailResp> getOrderDetail(String orderNo, Long userId);

    R<Void> cancelOrder(String orderNo, Long userId, String reason);

    R<Void> confirmReceive(String orderNo, Long userId);

    R<Void> handlePaySuccess(String orderNo, String payChannel);

    R<Void> handleOrderTimeout(String orderNo);
}
