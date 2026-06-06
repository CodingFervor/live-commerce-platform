package com.live.live.dto;

import lombok.Data;

@Data
public class RoomListResp {
    private String roomId;
    private Long anchorId;
    private String title;
    private String coverUrl;
    private String pullUrl;
    private Integer status;
    private Integer viewerCount;
}
