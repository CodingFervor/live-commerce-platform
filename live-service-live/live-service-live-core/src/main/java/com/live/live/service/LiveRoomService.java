package com.live.live.service;

import com.live.common.core.result.R;
import com.live.live.dto.*;

public interface LiveRoomService {
    R<String> createRoom(Long anchorId, CreateRoomReq req);
    R<Void> updateRoom(String roomId, UpdateRoomReq req);
    R<RoomDetailResp> startLive(String roomId, Long anchorId);
    R<Void> stopLive(String roomId, Long anchorId);
    R<RoomDetailResp> getRoomDetail(String roomId);
    R<PageResultResp<RoomListResp>> listRooms(RoomListReq req);
    R<Void> addProduct(String roomId, AddRoomProductReq req);
    R<Void> removeProduct(String roomId, Long productId);
    R<Void> pinProduct(String roomId, Long productId);
    R<Void> incrementViewer(String roomId);
    R<Void> decrementViewer(String roomId);
    R<Void> incrementLike(String roomId);
}
