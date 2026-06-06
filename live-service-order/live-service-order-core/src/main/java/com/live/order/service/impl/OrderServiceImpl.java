package com.live.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.live.common.core.exception.BizException;
import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.core.util.OrderNoUtil;
import com.live.common.mq.message.MqTopic;
import com.live.common.security.util.UserContext;
import com.live.order.api.dto.OrderDTO;
import com.live.order.dto.CreateOrderReq;
import com.live.order.dto.OrderDetailResp;
import com.live.order.entity.OrderDO;
import com.live.order.entity.OrderItemDO;
import com.live.order.enums.OrderStatus;
import com.live.order.mapper.OrderItemMapper;
import com.live.order.mapper.OrderMapper;
import com.live.order.service.OrderService;
import com.live.product.api.dto.SkuDTO;
import com.live.product.api.dto.SpuDTO;
import com.live.product.api.feign.ProductFeignClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductFeignClient productFeignClient;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> createOrder(Long userId, CreateOrderReq req) {
        String orderNo = OrderNoUtil.generate();
        BigDecimal totalAmount = BigDecimal.ZERO;

        // 1. 逐个处理订单商品
        for (CreateOrderReq.OrderItemReq item : req.getItems()) {
            // 查询商品信息
            R<SpuDTO> spuResult = productFeignClient.getSpuById(item.getSpuId());
            R<SkuDTO> skuResult = productFeignClient.getSkuById(item.getSkuId());

            if (!spuResult.isSuccess() || !skuResult.isSuccess()) {
                throw new BizException(ErrorCode.PRODUCT_NOT_FOUND);
            }

            SpuDTO spu = spuResult.getData();
            SkuDTO sku = skuResult.getData();

            // 预扣库存
            R<Void> deductResult = productFeignClient.deductStock(item.getSkuId(), item.getQuantity(), orderNo);
            if (!deductResult.isSuccess()) {
                throw new BizException(ErrorCode.PRODUCT_STOCK_NOT_ENOUGH);
            }

            // 计算金额
            BigDecimal itemAmount = sku.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            totalAmount = totalAmount.add(itemAmount);

            // 创建订单明细
            OrderItemDO orderItem = new OrderItemDO();
            orderItem.setOrderNo(orderNo);
            orderItem.setSpuId(item.getSpuId());
            orderItem.setSkuId(item.getSkuId());
            orderItem.setSpuTitle(spu.getTitle());
            orderItem.setSpecAttrs(sku.getSpecAttrs());
            orderItem.setSkuImg(spu.getMainImg());
            orderItem.setPrice(sku.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItem.setPayAmount(itemAmount);
            orderItemMapper.insert(orderItem);
        }

        // 2. 创建订单主记录
        OrderDO order = new OrderDO();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setRoomId(req.getRoomId());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(totalAmount);
        order.setStatus(OrderStatus.UNPAID.getCode());
        order.setRemark(req.getRemark());
        order.setAddressSnapshot(req.getAddressSnapshot());
        orderMapper.insert(order);

        // 3. 发送延迟消息（30分钟超时自动取消）
        rocketMQTemplate.syncSend(MqTopic.ORDER_TIMEOUT,
                MessageBuilder.withPayload(orderNo).build(),
                3000, 16); // delayLevel=16 表示30分钟

        log.info("Order created: orderNo={}, userId={}, amount={}", orderNo, userId, totalAmount);
        return R.ok(orderNo);
    }

    @Override
    public R<OrderDetailResp> getOrderDetail(String orderNo, Long userId) {
        OrderDO order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        List<OrderItemDO> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItemDO>().eq(OrderItemDO::getOrderNo, orderNo));

        OrderDetailResp resp = new OrderDetailResp();
        resp.setOrderNo(order.getOrderNo());
        resp.setUserId(order.getUserId());
        resp.setRoomId(order.getRoomId());
        resp.setTotalAmount(order.getTotalAmount());
        resp.setDiscountAmount(order.getDiscountAmount());
        resp.setPayAmount(order.getPayAmount());
        resp.setPayChannel(order.getPayChannel());
        resp.setStatus(order.getStatus());
        OrderStatus status = OrderStatus.fromCode(order.getStatus());
        resp.setStatusDesc(status != null ? status.getDesc() : "");
        resp.setRemark(order.getRemark());
        resp.setAddressSnapshot(order.getAddressSnapshot());
        resp.setCreatedAt(order.getCreatedAt() != null ? order.getCreatedAt().toString() : "");

        resp.setItems(items.stream().map(item -> {
            OrderDetailResp.OrderItemResp itemResp = new OrderDetailResp.OrderItemResp();
            itemResp.setSpuId(item.getSpuId());
            itemResp.setSkuId(item.getSkuId());
            itemResp.setSpuTitle(item.getSpuTitle());
            itemResp.setSpecAttrs(item.getSpecAttrs());
            itemResp.setSkuImg(item.getSkuImg());
            itemResp.setPrice(item.getPrice());
            itemResp.setQuantity(item.getQuantity());
            itemResp.setPayAmount(item.getPayAmount());
            return itemResp;
        }).collect(Collectors.toList()));

        return R.ok(resp);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> cancelOrder(String orderNo, Long userId, String reason) {
        OrderDO order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != OrderStatus.UNPAID.getCode()) {
            return R.fail(ErrorCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelReason(reason);
        orderMapper.updateById(order);

        // 回滚库存
        List<OrderItemDO> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItemDO>().eq(OrderItemDO::getOrderNo, orderNo));
        for (OrderItemDO item : items) {
            productFeignClient.rollbackStock(orderNo, item.getSkuId(), item.getQuantity());
        }

        log.info("Order cancelled: orderNo={}, reason={}", orderNo, reason);
        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> confirmReceive(String orderNo, Long userId) {
        OrderDO order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != OrderStatus.SHIPPED.getCode()) {
            return R.fail(ErrorCode.ORDER_STATUS_ERROR);
        }

        order.setStatus(OrderStatus.RECEIVED.getCode());
        orderMapper.updateById(order);

        // 发送结算消息
        rocketMQTemplate.syncSend(MqTopic.SETTLE_COMMISSION,
                MessageBuilder.withPayload(orderNo).build());

        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> handlePaySuccess(String orderNo, String payChannel) {
        OrderDO order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null) {
            return R.fail(ErrorCode.ORDER_NOT_FOUND);
        }

        order.setStatus(OrderStatus.PAID.getCode());
        order.setPayChannel(payChannel);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 确认库存扣减
        productFeignClient.confirmStock(orderNo);

        // 发送订单已支付消息
        rocketMQTemplate.syncSend(MqTopic.ORDER_PAID,
                MessageBuilder.withPayload(orderNo).build());

        log.info("Order paid: orderNo={}, channel={}", orderNo, payChannel);
        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> handleOrderTimeout(String orderNo) {
        OrderDO order = orderMapper.selectOne(
                new LambdaQueryWrapper<OrderDO>().eq(OrderDO::getOrderNo, orderNo));
        if (order == null || order.getStatus() != OrderStatus.UNPAID.getCode()) {
            return R.ok(); // 已处理或不存在
        }

        order.setStatus(OrderStatus.CANCELLED.getCode());
        order.setCancelReason("超时未支付，自动取消");
        orderMapper.updateById(order);

        // 回滚库存
        List<OrderItemDO> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItemDO>().eq(OrderItemDO::getOrderNo, orderNo));
        for (OrderItemDO item : items) {
            productFeignClient.rollbackStock(orderNo, item.getSkuId(), item.getQuantity());
        }

        log.info("Order timeout cancelled: orderNo={}", orderNo);
        return R.ok();
    }
}
