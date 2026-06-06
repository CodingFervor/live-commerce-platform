package com.live.product.dto;

import lombok.Data;

import java.util.List;

@Data
public class UpdateSpuReq {

    private String title;
    private String subtitle;
    private Long categoryId;
    private String mainImg;
    private List<String> imgList;
    private String detailHtml;
}
