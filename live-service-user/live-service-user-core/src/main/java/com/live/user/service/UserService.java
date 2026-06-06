package com.live.user.service;

import com.live.common.core.result.R;
import com.live.user.api.dto.UserDTO;
import com.live.user.dto.AnchorRegisterReq;
import com.live.user.dto.LoginReq;
import com.live.user.dto.LoginResp;
import com.live.user.dto.RegisterReq;

public interface UserService {

    R<LoginResp> login(LoginReq req);

    R<LoginResp> register(RegisterReq req);

    R<Void> sendSmsCode(String phone);

    R<UserDTO> getUserById(Long userId);

    R<Void> updateNickname(Long userId, String nickname);

    R<Void> updateAvatar(Long userId, String avatarUrl);

    R<Void> followAnchor(Long userId, Long anchorId);

    R<Void> unfollowAnchor(Long userId, Long anchorId);

    R<Void> registerAnchor(Long userId, AnchorRegisterReq req);
}
