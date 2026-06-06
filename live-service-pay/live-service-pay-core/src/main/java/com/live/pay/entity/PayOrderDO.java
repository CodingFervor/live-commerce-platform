package com.live.pay.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_pay_order")
public class PayOrderDO {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String payNo;
    private String orderNo;
    private Long userId;
    private BigDecimal amount;
    private String payChannel;
    private Integer status;
    private String thirdPartyNo;
    private LocalDateTime payTime;
    private String callbackData;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
