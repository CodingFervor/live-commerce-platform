package com.live.mktg.service;

import com.live.common.core.result.R;

public interface SeckillService {
    R<Void> seckillBuy(Long activityId, Long userId);
}
