package com.live.fulfill.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_shipment")
public class ShipmentDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private String logisticsCompany;
    private String trackingNo;
    private Integer status;
    private LocalDateTime shippedAt;
    private LocalDateTime receivedAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
