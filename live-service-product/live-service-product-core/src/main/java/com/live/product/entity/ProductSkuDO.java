package com.live.product.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@TableName(value = "t_product_sku", autoResultMap = true)
public class ProductSkuDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long spuId;
    private String skuNo;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, String> specAttrs;

    private BigDecimal price;
    private BigDecimal originalPrice;
    private BigDecimal costPrice;
    private Integer stock;
    private Integer lockedStock;
    private String barCode;
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
