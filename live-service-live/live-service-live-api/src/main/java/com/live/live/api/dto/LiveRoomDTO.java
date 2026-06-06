package com.live.live.api.dto;

import lombok.Data;

@Data
public class LiveRoomDTO {
    private String roomId;
    private Long anchorId;
    private String title;
    private String coverUrl;
    private Integer status;
    private String pullUrl;
    private Integer viewerCount;
    private Long likeCount;
}
