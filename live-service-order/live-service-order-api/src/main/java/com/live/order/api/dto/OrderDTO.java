package com.live.order.api.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderDTO {
    private String orderNo;
    private Long userId;
    private String roomId;
    private Long anchorId;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer status;
}
