package com.live.product.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class SpuDetailResp {

    private Long id;
    private String spuNo;
    private String title;
    private String subtitle;
    private Long categoryId;
    private String mainImg;
    private List<String> imgList;
    private String detailHtml;
    private Integer status;
    private BigDecimal minPrice;
    private List<SkuItemResp> skuList;

    @Data
    public static class SkuItemResp {
        private Long id;
        private String skuNo;
        private Map<String, String> specAttrs;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stock;
        private Integer status;
    }
}
