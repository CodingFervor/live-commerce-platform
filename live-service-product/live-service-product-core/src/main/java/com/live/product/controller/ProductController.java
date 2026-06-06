package com.live.product.controller;

import com.live.common.core.result.R;
import com.live.product.dto.*;
import com.live.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "商品接口")
@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "创建SPU")
    @PostMapping("/spu")
    public R<Long> createSpu(@Valid @RequestBody CreateSpuReq req) {
        return productService.createSpu(req);
    }

    @Operation(summary = "更新SPU")
    @PutMapping("/spu/{spuId}")
    public R<Void> updateSpu(@PathVariable Long spuId, @RequestBody UpdateSpuReq req) {
        return productService.updateSpu(spuId, req);
    }

    @Operation(summary = "上架")
    @PostMapping("/spu/{spuId}/on-shelf")
    public R<Void> onShelf(@PathVariable Long spuId) {
        return productService.onShelf(spuId);
    }

    @Operation(summary = "下架")
    @PostMapping("/spu/{spuId}/off-shelf")
    public R<Void> offShelf(@PathVariable Long spuId) {
        return productService.offShelf(spuId);
    }

    @Operation(summary = "SPU详情")
    @GetMapping("/spu/{spuId}")
    public R<SpuDetailResp> getSpuDetail(@PathVariable Long spuId) {
        return productService.getSpuDetail(spuId);
    }

    @Operation(summary = "SPU列表")
    @GetMapping("/spu")
    public R<PageResultResp<SpuListResp>> listSpu(SpuListReq req) {
        return productService.listSpu(req);
    }

    // ==================== 内部接口（Feign调用） ====================

    @Operation(summary = "库存预扣")
    @PostMapping("/inner/stock/deduct")
    public R<Void> deductStock(@RequestParam Long skuId, @RequestParam Integer quantity,
                               @RequestParam String orderNo) {
        return productService.deductStock(skuId, quantity, orderNo);
    }

    @Operation(summary = "库存确认")
    @PostMapping("/inner/stock/confirm")
    public R<Void> confirmStock(@RequestParam String orderNo) {
        return productService.confirmStock(orderNo);
    }

    @Operation(summary = "库存回滚")
    @PostMapping("/inner/stock/rollback")
    public R<Void> rollbackStock(@RequestParam String orderNo, @RequestParam Long skuId,
                                 @RequestParam Integer quantity) {
        return productService.rollbackStock(orderNo, skuId, quantity);
    }
}
