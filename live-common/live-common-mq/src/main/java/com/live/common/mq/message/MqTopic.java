package com.live.common.mq.message;

public interface MqTopic {

    // ==================== 库存相关 ====================
    String STOCK_DEDUCT = "STOCK_DEDUCT";
    String STOCK_CONFIRM = "STOCK_CONFIRM";
    String STOCK_ROLLBACK = "STOCK_ROLLBACK";

    // ==================== 订单相关 ====================
    String ORDER_CREATED = "ORDER_CREATED";
    String ORDER_TIMEOUT = "ORDER_TIMEOUT";
    String ORDER_CANCELLED = "ORDER_CANCELLED";
    String ORDER_PAID = "ORDER_PAID";

    // ==================== 支付相关 ====================
    String PAY_SUCCESS = "PAY_SUCCESS";
    String PAY_REFUND = "PAY_REFUND";

    // ==================== 直播相关 ====================
    String LIVE_START = "LIVE_START";
    String LIVE_END = "LIVE_END";
    String LIVE_COMMENT = "LIVE_COMMENT";
    String LIVE_LIKE = "LIVE_LIKE";

    // ==================== 营销相关 ====================
    String SECKILL_ORDER = "SECKILL_ORDER";
    String COUPON_CLAIM = "COUPON_CLAIM";

    // ==================== 结算相关 ====================
    String SETTLE_COMMISSION = "SETTLE_COMMISSION";
}
