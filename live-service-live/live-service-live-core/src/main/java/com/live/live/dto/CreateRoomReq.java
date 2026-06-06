package com.live.live.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateRoomReq {
    @NotBlank(message = "直播间标题不能为空")
    private String title;
    private String coverUrl;
    private Long categoryId;
}
