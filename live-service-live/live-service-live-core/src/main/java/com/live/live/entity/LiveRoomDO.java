package com.live.live.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_live_room")
public class LiveRoomDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String roomId;
    private Long anchorId;
    private String title;
    private String coverUrl;
    private Long categoryId;
    private String pushUrl;
    private String pullUrl;
    private Integer status;
    private Integer viewerCount;
    private Integer peakViewer;
    private Long likeCount;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
