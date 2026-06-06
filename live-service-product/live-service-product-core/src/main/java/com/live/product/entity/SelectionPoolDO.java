package com.live.product.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_selection_pool")
public class SelectionPoolDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long productId;
    private BigDecimal commissionRate;
    private Long anchorId;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
