package com.live.live.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddRoomProductReq {
    @NotNull(message = "商品ID不能为空")
    private Long productId;
    @NotNull(message = "SKU ID不能为空")
    private Long skuId;
    private Integer sortOrder;
}
