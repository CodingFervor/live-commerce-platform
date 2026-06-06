package com.live.user.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserDTO implements Serializable {

    private Long id;
    private String nickname;
    private String avatarUrl;
    private Integer gender;
    private Integer level;
    private Long score;
    private String phone;
    private Integer status;
}
