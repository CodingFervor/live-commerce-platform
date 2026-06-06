package com.live.user.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AnchorRegisterReq {

    @NotBlank(message = "主播名称不能为空")
    private String anchorName;

    @NotBlank(message = "真实姓名不能为空")
    private String realName;

    @NotBlank(message = "身份证号不能为空")
    private String idCard;

    private Long mcnId;

    private String bankAccount;
}
