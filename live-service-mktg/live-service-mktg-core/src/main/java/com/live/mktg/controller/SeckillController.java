package com.live.mktg.controller;

import com.live.common.core.result.R;
import com.live.common.security.util.UserContext;
import com.live.mktg.service.SeckillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "秒杀接口")
@RestController
@RequestMapping("/api/v1/mktg/seckill")
@RequiredArgsConstructor
public class SeckillController {

    private final SeckillService seckillService;

    @Operation(summary = "秒杀下单")
    @PostMapping("/activities/{id}/buy")
    public R<Void> seckillBuy(@PathVariable Long id) {
        return seckillService.seckillBuy(id, UserContext.getUserId());
    }
}
