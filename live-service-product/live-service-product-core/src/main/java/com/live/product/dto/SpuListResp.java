package com.live.product.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SpuListResp {

    private Long id;
    private String spuNo;
    private String title;
    private String mainImg;
    private Long categoryId;
    private BigDecimal minPrice;
    private Integer status;
}
