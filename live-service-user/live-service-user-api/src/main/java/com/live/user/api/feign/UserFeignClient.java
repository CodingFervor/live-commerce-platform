package com.live.user.api.feign;

import com.live.common.core.result.R;
import com.live.user.api.dto.UserDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "live-service-user", path = "/api/v1/user")
public interface UserFeignClient {

    @GetMapping("/inner/{userId}")
    R<UserDTO> getUserById(@PathVariable("userId") Long userId);
}
