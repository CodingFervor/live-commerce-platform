package com.live.product.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName(value = "t_product_spu", autoResultMap = true)
public class ProductSpuDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String spuNo;
    private Long merchantId;
    private String title;
    private String subtitle;
    private Long categoryId;
    private String mainImg;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> imgList;

    private String detailHtml;
    private Integer status;
    private BigDecimal minPrice;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
