package com.live.msg.mq;

import com.live.common.mq.message.MqTopic;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RocketMQMessageListener(topic = MqTopic.LIVE_COMMENT, consumerGroup = "msg-comment-consumer")
@RequiredArgsConstructor
public class LiveCommentConsumer implements RocketMQListener<String> {

    @Override
    public void onMessage(String message) {
        log.info("Broadcasting comment: {}", message);
        // TODO: 通过 Netty WebSocket 广播给直播间所有在线用户
    }
}
