package com.live.user.controller;

import com.live.common.core.result.R;
import com.live.common.security.util.UserContext;
import com.live.user.api.dto.UserDTO;
import com.live.user.dto.*;
import com.live.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "用户接口")
@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "发送短信验证码")
    @PostMapping("/sms-code")
    public R<Void> sendSmsCode(@RequestParam String phone) {
        return userService.sendSmsCode(phone);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public R<LoginResp> register(@Valid @RequestBody RegisterReq req) {
        return userService.register(req);
    }

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public R<LoginResp> login(@Valid @RequestBody LoginReq req) {
        return userService.login(req);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/me")
    public R<UserDTO> getCurrentUser() {
        return userService.getUserById(UserContext.getUserId());
    }

    @Operation(summary = "获取用户信息（内部接口）")
    @GetMapping("/inner/{userId}")
    public R<UserDTO> getUserById(@PathVariable Long userId) {
        return userService.getUserById(userId);
    }

    @Operation(summary = "修改昵称")
    @PutMapping("/nickname")
    public R<Void> updateNickname(@RequestParam String nickname) {
        return userService.updateNickname(UserContext.getUserId(), nickname);
    }

    @Operation(summary = "修改头像")
    @PutMapping("/avatar")
    R<Void> updateAvatar(@RequestParam String avatarUrl) {
        return userService.updateAvatar(UserContext.getUserId(), avatarUrl);
    }

    @Operation(summary = "关注主播")
    @PostMapping("/follow/{anchorId}")
    public R<Void> followAnchor(@PathVariable Long anchorId) {
        return userService.followAnchor(UserContext.getUserId(), anchorId);
    }

    @Operation(summary = "取关主播")
    @DeleteMapping("/follow/{anchorId}")
    public R<Void> unfollowAnchor(@PathVariable Long anchorId) {
        return userService.unfollowAnchor(UserContext.getUserId(), anchorId);
    }

    @Operation(summary = "申请成为主播")
    @PostMapping("/anchor/register")
    public R<Void> registerAnchor(@Valid @RequestBody AnchorRegisterReq req) {
        return userService.registerAnchor(UserContext.getUserId(), req);
    }
}
