package com.live.pay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.live.common.core.exception.BizException;
import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.core.util.SnowflakeIdUtil;
import com.live.common.mq.message.MqTopic;
import com.live.pay.entity.PayOrderDO;
import com.live.pay.mapper.PayOrderMapper;
import com.live.pay.service.PayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final PayOrderMapper payOrderMapper;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public R<String> createPayment(String orderNo, Long userId, String amount, String channel) {
        PayOrderDO payOrder = new PayOrderDO();
        payOrder.setPayNo("PAY" + SnowflakeIdUtil.nextIdStr());
        payOrder.setOrderNo(orderNo);
        payOrder.setUserId(userId);
        payOrder.setAmount(new BigDecimal(amount));
        payOrder.setPayChannel(channel);
        payOrder.setStatus(0); // 待支付
        payOrderMapper.insert(payOrder);

        // TODO: 调用微信/支付宝预下单接口，返回支付参数
        String payUrl = "https://pay.example.com/" + payOrder.getPayNo();

        log.info("Payment created: payNo={}, orderNo={}, channel={}", payOrder.getPayNo(), orderNo, channel);
        return R.ok(payUrl);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> handlePayCallback(String channel, String callbackData) {
        // TODO: 验签、解析回调数据
        // 模拟解析出订单号和第三方流水号
        String orderNo = "parsed_order_no";
        String thirdPartyNo = "parsed_third_party_no";

        PayOrderDO payOrder = payOrderMapper.selectOne(
                new LambdaQueryWrapper<PayOrderDO>().eq(PayOrderDO::getOrderNo, orderNo));
        if (payOrder == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        payOrder.setStatus(1); // 已支付
        payOrder.setThirdPartyNo(thirdPartyNo);
        payOrder.setPayTime(LocalDateTime.now());
        payOrder.setCallbackData(callbackData);
        payOrderMapper.updateById(payOrder);

        // 发送支付成功消息
        rocketMQTemplate.syncSend(MqTopic.PAY_SUCCESS,
                MessageBuilder.withPayload(orderNo).build());

        log.info("Payment callback processed: orderNo={}, channel={}", orderNo, channel);
        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> refund(String orderNo, String amount, String reason) {
        PayOrderDO payOrder = payOrderMapper.selectOne(
                new LambdaQueryWrapper<PayOrderDO>().eq(PayOrderDO::getOrderNo, orderNo));
        if (payOrder == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        // TODO: 调用退款接口
        payOrder.setStatus(4); // 已退款
        payOrderMapper.updateById(payOrder);

        log.info("Refund processed: orderNo={}, amount={}", orderNo, amount);
        return R.ok();
    }
}
