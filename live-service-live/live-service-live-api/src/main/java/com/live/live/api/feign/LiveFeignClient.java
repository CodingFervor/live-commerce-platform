package com.live.live.api.feign;

import com.live.common.core.result.R;
import com.live.live.api.dto.LiveRoomDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "live-service-live", path = "/api/v1/live")
public interface LiveFeignClient {

    @GetMapping("/inner/rooms/{roomId}")
    R<LiveRoomDTO> getRoomById(@PathVariable("roomId") String roomId);
}
