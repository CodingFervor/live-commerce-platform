package com.live.fulfill.controller;

import com.live.common.core.result.R;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "履约接口")
@RestController
@RequestMapping("/api/v1/fulfill")
@RequiredArgsConstructor
public class FulfillController {

    @PostMapping("/ship")
    public R<Void> ship(@RequestParam String orderNo,
                        @RequestParam String logisticsCompany,
                        @RequestParam String trackingNo) {
        // TODO: 创建物流记录、更新订单状态为已发货
        return R.ok();
    }

    @GetMapping("/tracking/{orderNo}")
    public R<Object> getTracking(@PathVariable String orderNo) {
        // TODO: 查询物流信息
        return R.ok();
    }
}
