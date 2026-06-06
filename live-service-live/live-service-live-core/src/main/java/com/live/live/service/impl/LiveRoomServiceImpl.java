package com.live.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.live.common.core.exception.BizException;
import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.core.util.SnowflakeIdUtil;
import com.live.common.mq.message.MqTopic;
import com.live.common.redis.util.RedisUtil;
import com.live.live.dto.*;
import com.live.live.entity.LiveRoomDO;
import com.live.live.entity.LiveRoomProductDO;
import com.live.live.enums.LiveRoomStatus;
import com.live.live.mapper.LiveRoomMapper;
import com.live.live.mapper.LiveRoomProductMapper;
import com.live.live.service.LiveRoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LiveRoomServiceImpl implements LiveRoomService {

    private final LiveRoomMapper roomMapper;
    private final LiveRoomProductMapper roomProductMapper;
    private final RedisUtil redisUtil;
    private final RocketMQTemplate rocketMQTemplate;

    @Override
    public R<String> createRoom(Long anchorId, CreateRoomReq req) {
        LiveRoomDO room = new LiveRoomDO();
        room.setRoomId("RM" + SnowflakeIdUtil.nextIdStr());
        room.setAnchorId(anchorId);
        room.setTitle(req.getTitle());
        room.setCoverUrl(req.getCoverUrl());
        room.setCategoryId(req.getCategoryId());
        room.setStatus(LiveRoomStatus.IDLE.getCode());
        roomMapper.insert(room);

        return R.ok(room.getRoomId());
    }

    @Override
    public R<Void> updateRoom(String roomId, UpdateRoomReq req) {
        LiveRoomDO room = getRoomOrThrow(roomId);
        LiveRoomDO update = new LiveRoomDO();
        update.setId(room.getId());
        if (req.getTitle() != null) update.setTitle(req.getTitle());
        if (req.getCoverUrl() != null) update.setCoverUrl(req.getCoverUrl());
        if (req.getCategoryId() != null) update.setCategoryId(req.getCategoryId());
        roomMapper.updateById(update);
        return R.ok();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<RoomDetailResp> startLive(String roomId, Long anchorId) {
        LiveRoomDO room = getRoomOrThrow(roomId);
        if (room.getStatus() == LiveRoomStatus.LIVING.getCode()) {
            return R.fail(ErrorCode.LIVE_ROOM_ALREADY_LIVING);
        }

        // 生成推拉流地址
        String pushUrl = "rtmp://cdn.live-commerce.com/live/" + roomId;
        String pullUrl = "https://cdn.live-commerce.com/live/" + roomId + ".flv";

        room.setStatus(LiveRoomStatus.LIVING.getCode());
        room.setPushUrl(pushUrl);
        room.setPullUrl(pullUrl);
        room.setStartTime(LocalDateTime.now());
        roomMapper.updateById(room);

        // 初始化 Redis 在线人数
        redisUtil.set("room:online:" + roomId, 0);
        redisUtil.set("room:viewers:" + roomId, 0);

        // 发送开播消息
        rocketMQTemplate.syncSend(MqTopic.LIVE_START,
                MessageBuilder.withPayload(roomId).build());

        log.info("Live room started: roomId={}, anchorId={}", roomId, anchorId);
        return R.ok(toDetailResp(room));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Void> stopLive(String roomId, Long anchorId) {
        LiveRoomDO room = getRoomOrThrow(roomId);
        room.setStatus(LiveRoomStatus.ENDED.getCode());
        room.setEndTime(LocalDateTime.now());
        roomMapper.updateById(room);

        // 发送关播消息
        rocketMQTemplate.syncSend(MqTopic.LIVE_END,
                MessageBuilder.withPayload(roomId).build());

        log.info("Live room stopped: roomId={}", roomId);
        return R.ok();
    }

    @Override
    public R<RoomDetailResp> getRoomDetail(String roomId) {
        LiveRoomDO room = getRoomOrThrow(roomId);
        return R.ok(toDetailResp(room));
    }

    @Override
    public R<PageResultResp<RoomListResp>> listRooms(RoomListReq req) {
        Page<LiveRoomDO> page = new Page<>(req.getPage(), req.getSize());
        LambdaQueryWrapper<LiveRoomDO> wrapper = new LambdaQueryWrapper<>();

        if (req.getStatus() != null) {
            wrapper.eq(LiveRoomDO::getStatus, req.getStatus());
        }
        if (req.getCategoryId() != null) {
            wrapper.eq(LiveRoomDO::getCategoryId, req.getCategoryId());
        }
        wrapper.orderByDesc(LiveRoomDO::getStartTime);

        Page<LiveRoomDO> result = roomMapper.selectPage(page, wrapper);

        PageResultResp<RoomListResp> pageResult = new PageResultResp<>();
        pageResult.setRecords(result.getRecords().stream().map(r -> {
            RoomListResp item = new RoomListResp();
            item.setRoomId(r.getRoomId());
            item.setAnchorId(r.getAnchorId());
            item.setTitle(r.getTitle());
            item.setCoverUrl(r.getCoverUrl());
            item.setPullUrl(r.getPullUrl());
            item.setStatus(r.getStatus());
            item.setViewerCount(r.getViewerCount());
            return item;
        }).collect(Collectors.toList()));
        pageResult.setTotal(result.getTotal());
        pageResult.setPage(result.getCurrent());
        pageResult.setSize(result.getSize());

        return R.ok(pageResult);
    }

    @Override
    public R<Void> addProduct(String roomId, AddRoomProductReq req) {
        LiveRoomProductDO rp = new LiveRoomProductDO();
        rp.setRoomId(roomId);
        rp.setProductId(req.getProductId());
        rp.setSkuId(req.getSkuId());
        rp.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        rp.setIsPin(0);
        roomProductMapper.insert(rp);
        return R.ok();
    }

    @Override
    public R<Void> removeProduct(String roomId, Long productId) {
        roomProductMapper.delete(
                new LambdaQueryWrapper<LiveRoomProductDO>()
                        .eq(LiveRoomProductDO::getRoomId, roomId)
                        .eq(LiveRoomProductDO::getProductId, productId));
        return R.ok();
    }

    @Override
    public R<Void> pinProduct(String roomId, Long productId) {
        LiveRoomProductDO rp = roomProductMapper.selectOne(
                new LambdaQueryWrapper<LiveRoomProductDO>()
                        .eq(LiveRoomProductDO::getRoomId, roomId)
                        .eq(LiveRoomProductDO::getProductId, productId));
        if (rp != null) {
            rp.setIsPin(1);
            rp.setPinStartTime(LocalDateTime.now());
            roomProductMapper.updateById(rp);
        }
        return R.ok();
    }

    @Override
    public R<Void> incrementViewer(String roomId) {
        redisUtil.increment("room:online:" + roomId, 1);
        redisUtil.increment("room:viewers:" + roomId, 1);
        return R.ok();
    }

    @Override
    public R<Void> decrementViewer(String roomId) {
        redisUtil.decrement("room:online:" + roomId, 1);
        return R.ok();
    }

    @Override
    public R<Void> incrementLike(String roomId) {
        redisUtil.increment("room:like:" + roomId, 1);
        return R.ok();
    }

    private LiveRoomDO getRoomOrThrow(String roomId) {
        LiveRoomDO room = roomMapper.selectOne(
                new LambdaQueryWrapper<LiveRoomDO>().eq(LiveRoomDO::getRoomId, roomId));
        if (room == null) {
            throw new BizException(ErrorCode.LIVE_ROOM_NOT_FOUND);
        }
        return room;
    }

    private RoomDetailResp toDetailResp(LiveRoomDO room) {
        RoomDetailResp resp = new RoomDetailResp();
        resp.setRoomId(room.getRoomId());
        resp.setAnchorId(room.getAnchorId());
        resp.setTitle(room.getTitle());
        resp.setCoverUrl(room.getCoverUrl());
        resp.setPushUrl(room.getPushUrl());
        resp.setPullUrl(room.getPullUrl());
        resp.setStatus(room.getStatus());
        resp.setViewerCount(room.getViewerCount());
        resp.setPeakViewer(room.getPeakViewer());
        resp.setLikeCount(room.getLikeCount());
        resp.setStartTime(room.getStartTime() != null ? room.getStartTime().toString() : null);
        return resp;
    }
}
