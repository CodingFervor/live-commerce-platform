package com.live.common.mq.message;

import lombok.Data;

import java.io.Serializable;

@Data
public class BaseMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private String msgId;
    private long timestamp;

    public BaseMessage() {
        this.msgId = java.util.UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
    }
}
