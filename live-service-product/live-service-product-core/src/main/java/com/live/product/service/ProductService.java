package com.live.product.service;

import com.live.common.core.result.R;
import com.live.product.dto.*;

public interface ProductService {

    R<Long> createSpu(CreateSpuReq req);

    R<Void> updateSpu(Long spuId, UpdateSpuReq req);

    R<Void> onShelf(Long spuId);

    R<Void> offShelf(Long spuId);

    R<SpuDetailResp> getSpuDetail(Long spuId);

    R<PageResultResp<SpuListResp>> listSpu(SpuListReq req);

    R<Void> deductStock(Long skuId, Integer quantity, String orderNo);

    R<Void> confirmStock(String orderNo);

    R<Void> rollbackStock(String orderNo, Long skuId, Integer quantity);
}
