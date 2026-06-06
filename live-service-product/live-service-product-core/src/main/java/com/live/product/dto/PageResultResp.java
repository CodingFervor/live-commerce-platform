package com.live.product.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageResultResp<T> {

    private List<T> records;
    private long total;
    private long page;
    private long size;
}
