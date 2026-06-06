package com.live.live.dto;

import lombok.Data;

@Data
public class RoomListReq {
    private Integer status;
    private Long categoryId;
    private Integer page = 1;
    private Integer size = 20;
}
