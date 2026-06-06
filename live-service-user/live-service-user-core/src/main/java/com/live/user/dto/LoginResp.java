package com.live.user.dto;

import lombok.Data;

@Data
public class LoginResp {

    private Long userId;
    private String accessToken;
    private String refreshToken;
    private String nickname;
    private String avatarUrl;
}
