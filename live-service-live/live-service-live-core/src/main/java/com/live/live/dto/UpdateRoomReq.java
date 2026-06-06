package com.live.live.dto;

import lombok.Data;

@Data
public class UpdateRoomReq {
    private String title;
    private String coverUrl;
    private Long categoryId;
}
