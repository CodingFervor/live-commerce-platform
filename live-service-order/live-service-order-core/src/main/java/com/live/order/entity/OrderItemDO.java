package com.live.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

@Data
@TableName(value = "t_order_item")
public class OrderItemDO {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long spuId;
    private Long skuId;
    private String spuTitle;
    private Map<String, String> specAttrs;
    private String skuImg;
    private BigDecimal price;
    private Integer quantity;
    private BigDecimal payAmount;
}
