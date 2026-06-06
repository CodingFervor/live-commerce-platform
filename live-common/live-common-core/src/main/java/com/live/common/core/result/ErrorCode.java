package com.live.common.core.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ==================== 通用 ====================
    SUCCESS(200, "success"),
    BAD_REQUEST(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),
    INTERNAL_ERROR(500, "系统内部错误"),

    // ==================== 用户 10xxx ====================
    USER_NOT_FOUND(10001, "用户不存在"),
    USER_PASSWORD_ERROR(10002, "密码错误"),
    USER_PHONE_EXISTS(10003, "手机号已注册"),
    USER_DISABLED(10004, "用户已被禁用"),
    USER_LOGIN_EXPIRED(10005, "登录已过期"),
    USER_SMS_CODE_ERROR(10006, "验证码错误"),
    USER_SMS_CODE_EXPIRED(10007, "验证码已过期"),

    // ==================== 直播 20xxx ====================
    LIVE_ROOM_NOT_FOUND(20001, "直播间不存在"),
    LIVE_ROOM_STATUS_ERROR(20002, "直播间状态异常"),
    LIVE_ROOM_ALREADY_LIVING(20003, "已有直播中的房间"),
    LIVE_ROOM_ANCHOR_NOT_QUALIFIED(20004, "主播资质未通过"),

    // ==================== 商品 30xxx ====================
    PRODUCT_NOT_FOUND(30001, "商品不存在"),
    PRODUCT_STOCK_NOT_ENOUGH(30002, "库存不足"),
    PRODUCT_OFF_SHELF(30003, "商品已下架"),
    PRODUCT_SKU_NOT_FOUND(30004, "SKU不存在"),

    // ==================== 订单 40xxx ====================
    ORDER_NOT_FOUND(40001, "订单不存在"),
    ORDER_STATUS_ERROR(40002, "订单状态不允许此操作"),
    ORDER_ALREADY_PAID(40003, "订单已支付"),
    ORDER_TIMEOUT_CANCELLED(40004, "订单已超时取消"),

    // ==================== 支付 50xxx ====================
    PAY_FAILED(50001, "支付失败"),
    PAY_AMOUNT_ERROR(50002, "支付金额异常"),
    PAY_REFUND_FAILED(50003, "退款失败"),
    PAY_CALLBACK_VERIFY_FAILED(50004, "支付回调验签失败"),

    // ==================== 营销 60xxx ====================
    MKTG_SECKILL_ENDED(60001, "秒杀已结束"),
    MKTG_SECKILL_LIMIT_REACHED(60002, "已达购买上限"),
    MKTG_SECKILL_NOT_STARTED(60003, "秒杀未开始"),
    MKTG_COUPON_NOT_FOUND(60004, "优惠券不存在"),
    MKTG_COUPON_EXPIRED(60005, "优惠券已过期"),
    MKTG_COUPON_USED_OUT(60006, "优惠券已领完"),
    MKTG_COUPON_ALREADY_CLAIMED(60007, "优惠券已领取"),

    // ==================== 履约 70xxx ====================
    FULFILL_ORDER_NOT_SHIPPED(70001, "订单未发货"),
    FULFILL_LOGISTICS_NOT_FOUND(70002, "物流信息不存在"),

    // ==================== 结算 80xxx ====================
    SETTLE_ACCOUNT_NOT_FOUND(80001, "结算账户不存在"),
    SETTLE_AMOUNT_ERROR(80002, "结算金额异常"),
    SETTLE_ALREADY_SETTLED(80003, "已结算"),

    ;

    private final int code;
    private final String msg;
}
