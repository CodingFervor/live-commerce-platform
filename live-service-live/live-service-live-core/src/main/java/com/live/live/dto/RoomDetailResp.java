package com.live.live.dto;

import lombok.Data;

@Data
public class RoomDetailResp {
    private String roomId;
    private Long anchorId;
    private String title;
    private String coverUrl;
    private String pushUrl;
    private String pullUrl;
    private Integer status;
    private String statusDesc;
    private Integer viewerCount;
    private Integer peakViewer;
    private Long likeCount;
    private String startTime;
}
