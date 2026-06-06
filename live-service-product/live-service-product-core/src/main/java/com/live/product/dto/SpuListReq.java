package com.live.product.dto;

import lombok.Data;

@Data
public class SpuListReq {

    private Long categoryId;
    private String keyword;
    private Integer status;
    private Integer page = 1;
    private Integer size = 20;
}
