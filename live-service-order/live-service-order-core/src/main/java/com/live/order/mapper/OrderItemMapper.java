package com.live.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.live.order.entity.OrderItemDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItemDO> {
}
