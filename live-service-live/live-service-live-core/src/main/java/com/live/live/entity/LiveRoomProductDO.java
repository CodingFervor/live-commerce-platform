package com.live.live.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_live_room_product")
public class LiveRoomProductDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String roomId;
    private Long productId;
    private Long skuId;
    private Integer sortOrder;
    private Integer isPin;
    private LocalDateTime pinStartTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
