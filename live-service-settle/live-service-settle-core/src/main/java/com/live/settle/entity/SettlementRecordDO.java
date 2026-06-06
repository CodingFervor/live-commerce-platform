package com.live.settle.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_settlement_record")
public class SettlementRecordDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long anchorId;
    private BigDecimal orderAmount;
    private BigDecimal commissionRate;
    private BigDecimal commissionAmount;
    private Integer status;
    private LocalDateTime settledAt;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
