package com.live.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class CreateOrderReq {

    private String roomId;

    private List<OrderItemReq> items;

    @NotNull(message = "收货地址不能为空")
    private Map<String, Object> addressSnapshot;

    private String remark;

    @Data
    public static class OrderItemReq {
        @NotNull(message = "商品ID不能为空")
        private Long spuId;
        @NotNull(message = "SKU ID不能为空")
        private Long skuId;
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}
