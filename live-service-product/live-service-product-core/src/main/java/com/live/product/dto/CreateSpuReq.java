package com.live.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class CreateSpuReq {

    @NotBlank(message = "商品标题不能为空")
    private String title;

    private String subtitle;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @NotBlank(message = "主图不能为空")
    private String mainImg;

    private List<String> imgList;
    private String detailHtml;

    @NotNull(message = "SKU列表不能为空")
    private List<SkuItem> skuList;

    @Data
    public static class SkuItem {
        private Map<String, String> specAttrs;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private BigDecimal costPrice;
        private Integer stock;
        private String barCode;
    }
}
