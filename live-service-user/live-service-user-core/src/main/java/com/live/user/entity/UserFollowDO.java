package com.live.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_user_follow")
public class UserFollowDO {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long anchorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
