package com.live.product.api.feign;

import com.live.common.core.result.R;
import com.live.product.api.dto.SkuDTO;
import com.live.product.api.dto.SpuDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "live-service-product", path = "/api/v1/product")
public interface ProductFeignClient {

    @GetMapping("/inner/spu/{spuId}")
    R<SpuDTO> getSpuById(@PathVariable("spuId") Long spuId);

    @GetMapping("/inner/sku/{skuId}")
    R<SkuDTO> getSkuById(@PathVariable("skuId") Long skuId);

    @PostMapping("/inner/stock/deduct")
    R<Void> deductStock(@RequestParam("skuId") Long skuId, @RequestParam("quantity") Integer quantity,
                        @RequestParam("orderNo") String orderNo);

    @PostMapping("/inner/stock/confirm")
    R<Void> confirmStock(@RequestParam("orderNo") String orderNo);

    @PostMapping("/inner/stock/rollback")
    R<Void> rollbackStock(@RequestParam("orderNo") String orderNo, @RequestParam("skuId") Long skuId,
                          @RequestParam("quantity") Integer quantity);
}
