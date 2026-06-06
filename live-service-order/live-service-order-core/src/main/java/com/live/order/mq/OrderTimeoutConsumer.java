package com.live.order.mq;

import com.live.common.mq.message.MqTopic;
import com.live.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = MqTopic.ORDER_TIMEOUT, consumerGroup = "order-timeout-consumer")
@RequiredArgsConstructor
public class OrderTimeoutConsumer implements RocketMQListener<String> {

    private final OrderService orderService;

    @Override
    public void onMessage(String orderNo) {
        log.info("Received order timeout message: {}", orderNo);
        orderService.handleOrderTimeout(orderNo);
    }
}
