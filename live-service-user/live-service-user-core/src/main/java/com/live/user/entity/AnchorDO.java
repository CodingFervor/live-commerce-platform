package com.live.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_anchor")
public class AnchorDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String anchorName;

    private Long mcnId;

    private String realName;

    private String idCard;

    private BigDecimal settlementRate;

    private String bankAccount;

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
