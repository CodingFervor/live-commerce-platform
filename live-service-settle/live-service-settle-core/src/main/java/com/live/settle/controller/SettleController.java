package com.live.settle.controller;

import com.live.common.core.result.R;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "结算接口")
@RestController
@RequestMapping("/api/v1/settle")
@RequiredArgsConstructor
public class SettleController {

    @GetMapping("/records")
    public R<Object> listRecords(@RequestParam Long anchorId,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "20") Integer size) {
        // TODO: 查询结算记录
        return R.ok();
    }

    @PostMapping("/withdraw")
    public R<Void> withdraw(@RequestParam Long anchorId, @RequestParam String amount) {
        // TODO: 发起提现
        return R.ok();
    }
}
