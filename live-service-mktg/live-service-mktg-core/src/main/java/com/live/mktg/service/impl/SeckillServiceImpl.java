package com.live.mktg.service.impl;

import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.mq.message.MqTopic;
import com.live.common.redis.util.RedisUtil;
import com.live.mktg.service.SeckillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillServiceImpl implements SeckillService {

    private final RedisUtil redisUtil;
    private final RocketMQTemplate rocketMQTemplate;

    private static final String SECKILL_LUA_SCRIPT =
            "local stock = redis.call('GET', KEYS[1]) " +
            "if not stock or tonumber(stock) < tonumber(ARGV[1]) then return -1 end " +
            "local bought = redis.call('GET', KEYS[2]) " +
            "if bought and tonumber(bought) >= 1 then return -2 end " +
            "redis.call('DECRBY', KEYS[1], ARGV[1]) " +
            "redis.call('SET', KEYS[2], ARGV[1]) " +
            "return 1";

    @Override
    public R<Void> seckillBuy(Long activityId, Long userId) {
        // Redis Lua 原子扣减 + 去重
        String stockKey = "seckill:stock:" + activityId;
        String boughtKey = "seckill:bought:" + activityId + ":" + userId;

        Object result = redisUtil.executeLua(SECKILL_LUA_SCRIPT,
                List.of(stockKey, boughtKey), 1);

        if (result == null) {
            return R.fail(ErrorCode.INTERNAL_ERROR);
        }

        long code = Long.parseLong(result.toString());
        if (code == -1) {
            return R.fail(ErrorCode.MKTG_SECKILL_ENDED);
        }
        if (code == -2) {
            return R.fail(ErrorCode.MKTG_SECKILL_LIMIT_REACHED);
        }

        // 发送秒杀成功消息，异步创建订单
        String payload = activityId + ":" + userId;
        rocketMQTemplate.syncSend(MqTopic.SECKILL_ORDER,
                MessageBuilder.withPayload(payload).build());

        log.info("Seckill success: activityId={}, userId={}", activityId, userId);
        return R.ok();
    }
}
