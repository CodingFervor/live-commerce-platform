package com.live.live.controller;

import com.live.common.core.result.R;
import com.live.common.security.util.UserContext;
import com.live.live.dto.*;
import com.live.live.service.LiveRoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "直播接口")
@RestController
@RequestMapping("/api/v1/live")
@RequiredArgsConstructor
public class LiveRoomController {

    private final LiveRoomService liveRoomService;

    @Operation(summary = "创建直播间")
    @PostMapping("/rooms")
    public R<String> createRoom(@Valid @RequestBody CreateRoomReq req) {
        return liveRoomService.createRoom(UserContext.getUserId(), req);
    }

    @Operation(summary = "更新直播间")
    @PutMapping("/rooms/{roomId}")
    public R<Void> updateRoom(@PathVariable String roomId, @RequestBody UpdateRoomReq req) {
        return liveRoomService.updateRoom(roomId, req);
    }

    @Operation(summary = "开播")
    @PostMapping("/rooms/{roomId}/start")
    public R<RoomDetailResp> startLive(@PathVariable String roomId) {
        return liveRoomService.startLive(roomId, UserContext.getUserId());
    }

    @Operation(summary = "关播")
    @PostMapping("/rooms/{roomId}/stop")
    public R<Void> stopLive(@PathVariable String roomId) {
        return liveRoomService.stopLive(roomId, UserContext.getUserId());
    }

    @Operation(summary = "直播间详情")
    @GetMapping("/rooms/{roomId}")
    public R<RoomDetailResp> getRoomDetail(@PathVariable String roomId) {
        return liveRoomService.getRoomDetail(roomId);
    }

    @Operation(summary = "直播间列表")
    @GetMapping("/rooms")
    public R<PageResultResp<RoomListResp>> listRooms(RoomListReq req) {
        return liveRoomService.listRooms(req);
    }

    @Operation(summary = "挂载商品")
    @PostMapping("/rooms/{roomId}/products")
    public R<Void> addProduct(@PathVariable String roomId, @Valid @RequestBody AddRoomProductReq req) {
        return liveRoomService.addProduct(roomId, req);
    }

    @Operation(summary = "移除商品")
    @DeleteMapping("/rooms/{roomId}/products/{productId}")
    public R<Void> removeProduct(@PathVariable String roomId, @PathVariable Long productId) {
        return liveRoomService.removeProduct(roomId, productId);
    }

    @Operation(summary = "讲解商品")
    @PutMapping("/rooms/{roomId}/products/{productId}/pin")
    public R<Void> pinProduct(@PathVariable String roomId, @PathVariable Long productId) {
        return liveRoomService.pinProduct(roomId, productId);
    }

    @Operation(summary = "点赞")
    @PostMapping("/rooms/{roomId}/like")
    public R<Void> like(@PathVariable String roomId) {
        return liveRoomService.incrementLike(roomId);
    }
}
