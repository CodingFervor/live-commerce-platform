package com.live.product.api.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SpuDTO {

    private Long id;
    private String spuNo;
    private Long merchantId;
    private String title;
    private String subtitle;
    private Long categoryId;
    private String mainImg;
    private List<String> imgList;
    private String detailHtml;
    private Integer status;
    private BigDecimal minPrice;
}
