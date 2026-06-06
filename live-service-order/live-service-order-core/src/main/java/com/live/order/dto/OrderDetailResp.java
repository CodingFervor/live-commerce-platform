package com.live.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class OrderDetailResp {
    private String orderNo;
    private Long userId;
    private String roomId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private String payChannel;
    private Integer status;
    private String statusDesc;
    private String remark;
    private Map<String, Object> addressSnapshot;
    private List<OrderItemResp> items;
    private String createdAt;

    @Data
    public static class OrderItemResp {
        private Long spuId;
        private Long skuId;
        private String spuTitle;
        private Map<String, String> specAttrs;
        private String skuImg;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal payAmount;
    }
}
