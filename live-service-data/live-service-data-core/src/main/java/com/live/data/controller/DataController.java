package com.live.data.controller;

import com.live.common.core.result.R;
import com.live.common.redis.util.RedisUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "数据接口")
@RestController
@RequestMapping("/api/v1/data")
@RequiredArgsConstructor
public class DataController {

    private final RedisUtil redisUtil;

    @Operation(summary = "直播间实时数据")
    @GetMapping("/realtime/room/{roomId}")
    public R<Map<String, Object>> getRoomRealtimeData(@PathVariable String roomId) {
        Map<String, Object> data = new HashMap<>();
        Object online = redisUtil.get("room:online:" + roomId);
        Object viewers = redisUtil.get("room:viewers:" + roomId);
        Object likes = redisUtil.get("room:like:" + roomId);

        data.put("roomId", roomId);
        data.put("onlineCount", online != null ? online : 0);
        data.put("viewerCount", viewers != null ? viewers : 0);
        data.put("likeCount", likes != null ? likes : 0);
        data.put("timestamp", System.currentTimeMillis());

        return R.ok(data);
    }

    @Operation(summary = "GMV排行")
    @GetMapping("/realtime/rank/gmv")
    public R<Object> getGmvRank() {
        // TODO: 从 ClickHouse 或 Redis 聚合查询
        return R.ok();
    }

    @Operation(summary = "主播数据报表")
    @GetMapping("/report/anchor/{anchorId}")
    public R<Object> getAnchorReport(@PathVariable Long anchorId) {
        // TODO: 从 ClickHouse 查询主播维度报表
        return R.ok();
    }

    @Operation(summary = "转化漏斗")
    @GetMapping("/funnel")
    public R<Object> getFunnel(@RequestParam String roomId) {
        // TODO: 从 ClickHouse 查询漏斗数据
        return R.ok();
    }
}
