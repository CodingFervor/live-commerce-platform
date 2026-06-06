package com.live.live.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LiveRoomStatus {
    IDLE(0, "空闲"),
    PREVIEW(1, "预热"),
    LIVING(2, "直播中"),
    PAUSED(3, "暂停"),
    ENDED(4, "已结束");

    private final int code;
    private final String desc;
}
