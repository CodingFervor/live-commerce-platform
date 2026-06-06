package com.live.product.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Map;

@Data
public class SkuDTO {

    private Long id;
    private Long spuId;
    private String skuNo;
    private Map<String, String> specAttrs;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private Integer stock;
    private Integer lockedStock;
    private Integer status;
}
