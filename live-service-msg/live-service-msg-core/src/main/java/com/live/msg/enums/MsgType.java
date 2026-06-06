package com.live.msg.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MsgType {
    DANMU(1, "弹幕"),
    LIKE(2, "点赞"),
    SYSTEM(3, "系统消息"),
    PRODUCT_PIN(4, "商品讲解"),
    RED_PACKET(5, "红包雨"),
    LOTTERY(6, "抽奖"),
    FOLLOW(7, "关注通知"),
    GIFT(8, "礼物"),
    COMBO(9, "连击");

    private final int code;
    private final String desc;
}
