package com.live.user.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.live.common.core.exception.BizException;
import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.core.util.AESUtil;
import com.live.common.redis.util.RedisUtil;
import com.live.common.security.util.JwtUtil;
import com.live.user.api.dto.UserDTO;
import com.live.user.dto.*;
import com.live.user.entity.AnchorDO;
import com.live.user.entity.UserDO;
import com.live.user.entity.UserFollowDO;
import com.live.user.mapper.AnchorMapper;
import com.live.user.mapper.UserFollowMapper;
import com.live.user.mapper.UserMapper;
import com.live.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final AnchorMapper anchorMapper;
    private final UserFollowMapper userFollowMapper;
    private final RedisUtil redisUtil;
    private final JwtUtil jwtUtil;

    private static final String SMS_CODE_PREFIX = "sms:code:";
    private static final long SMS_CODE_EXPIRE_MINUTES = 5;

    @Override
    public R<LoginResp> login(LoginReq req) {
        // 验证短信验证码
        String cachedCode = (String) redisUtil.get(SMS_CODE_PREFIX + req.getPhone());
        if (cachedCode == null || !cachedCode.equals(req.getSmsCode())) {
            return R.fail(ErrorCode.USER_SMS_CODE_ERROR);
        }

        // 查找用户
        String encryptedPhone = AESUtil.encrypt(req.getPhone());
        UserDO user = userMapper.selectOne(
                new LambdaQueryWrapper<UserDO>().eq(UserDO::getPhone, encryptedPhone));

        if (user == null) {
            return R.fail(ErrorCode.USER_NOT_FOUND);
        }

        if (user.getStatus() == 0) {
            return R.fail(ErrorCode.USER_DISABLED);
        }

        // 生成 Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("nickname", user.getNickname());
        String accessToken = jwtUtil.generateAccessToken(user.getId(), claims);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        LoginResp resp = new LoginResp();
        resp.setUserId(user.getId());
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(refreshToken);
        resp.setNickname(user.getNickname());
        resp.setAvatarUrl(user.getAvatarUrl());

        // 删除已使用的验证码
        redisUtil.delete(SMS_CODE_PREFIX + req.getPhone());

        return R.ok(resp);
    }

    @Override
    public R<LoginResp> register(RegisterReq req) {
        // 验证短信验证码
        String cachedCode = (String) redisUtil.get(SMS_CODE_PREFIX + req.getPhone());
        if (cachedCode == null || !cachedCode.equals(req.getSmsCode())) {
            return R.fail(ErrorCode.USER_SMS_CODE_ERROR);
        }

        // 检查手机号是否已注册
        String encryptedPhone = AESUtil.encrypt(req.getPhone());
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<UserDO>().eq(UserDO::getPhone, encryptedPhone));
        if (count > 0) {
            return R.fail(ErrorCode.USER_PHONE_EXISTS);
        }

        // 创建用户
        UserDO user = new UserDO();
        user.setNickname(req.getNickname());
        user.setPhone(encryptedPhone);
        user.setAvatarUrl("https://cdn.example.com/default-avatar.png");
        user.setLevel(1);
        user.setScore(0L);
        user.setStatus(1);
        userMapper.insert(user);

        // 生成 Token
        Map<String, Object> claims = new HashMap<>();
        claims.put("nickname", user.getNickname());
        String accessToken = jwtUtil.generateAccessToken(user.getId(), claims);
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());

        LoginResp resp = new LoginResp();
        resp.setUserId(user.getId());
        resp.setAccessToken(accessToken);
        resp.setRefreshToken(refreshToken);
        resp.setNickname(user.getNickname());

        redisUtil.delete(SMS_CODE_PREFIX + req.getPhone());

        return R.ok(resp);
    }

    @Override
    public R<Void> sendSmsCode(String phone) {
        String code = RandomUtil.randomNumbers(6);
        String key = SMS_CODE_PREFIX + phone;
        redisUtil.set(key, code, SMS_CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // TODO: 调用短信服务商发送验证码
        log.info("SMS code for {}: {}", phone, code);

        return R.ok();
    }

    @Override
    public R<UserDTO> getUserById(Long userId) {
        UserDO user = userMapper.selectById(userId);
        if (user == null) {
            return R.fail(ErrorCode.USER_NOT_FOUND);
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setNickname(user.getNickname());
        dto.setAvatarUrl(user.getAvatarUrl());
        dto.setGender(user.getGender());
        dto.setLevel(user.getLevel());
        dto.setScore(user.getScore());
        dto.setPhone(AESUtil.decrypt(user.getPhone()));
        dto.setStatus(user.getStatus());

        return R.ok(dto);
    }

    @Override
    public R<Void> updateNickname(Long userId, String nickname) {
        UserDO user = new UserDO();
        user.setId(userId);
        user.setNickname(nickname);
        userMapper.updateById(user);
        return R.ok();
    }

    @Override
    public R<Void> updateAvatar(Long userId, String avatarUrl) {
        UserDO user = new UserDO();
        user.setId(userId);
        user.setAvatarUrl(avatarUrl);
        userMapper.updateById(user);
        return R.ok();
    }

    @Override
    public R<Void> followAnchor(Long userId, Long anchorId) {
        Long count = userFollowMapper.selectCount(
                new LambdaQueryWrapper<UserFollowDO>()
                        .eq(UserFollowDO::getUserId, userId)
                        .eq(UserFollowDO::getAnchorId, anchorId));
        if (count > 0) {
            return R.ok(); // 已关注
        }

        UserFollowDO follow = new UserFollowDO();
        follow.setUserId(userId);
        follow.setAnchorId(anchorId);
        userFollowMapper.insert(follow);
        return R.ok();
    }

    @Override
    public R<Void> unfollowAnchor(Long userId, Long anchorId) {
        userFollowMapper.delete(
                new LambdaQueryWrapper<UserFollowDO>()
                        .eq(UserFollowDO::getUserId, userId)
                        .eq(UserFollowDO::getAnchorId, anchorId));
        return R.ok();
    }

    @Override
    public R<Void> registerAnchor(Long userId, AnchorRegisterReq req) {
        // 检查是否已是主播
        Long count = anchorMapper.selectCount(
                new LambdaQueryWrapper<AnchorDO>().eq(AnchorDO::getUserId, userId));
        if (count > 0) {
            throw new BizException(ErrorCode.BAD_REQUEST, "已是主播");
        }

        AnchorDO anchor = new AnchorDO();
        anchor.setUserId(userId);
        anchor.setAnchorName(req.getAnchorName());
        anchor.setRealName(req.getRealName());
        anchor.setIdCard(AESUtil.encrypt(req.getIdCard()));
        anchor.setMcnId(req.getMcnId());
        anchor.setBankAccount(req.getBankAccount() != null ? AESUtil.encrypt(req.getBankAccount()) : null);
        anchor.setStatus(0); // 待审核
        anchorMapper.insert(anchor);

        return R.ok();
    }
}
