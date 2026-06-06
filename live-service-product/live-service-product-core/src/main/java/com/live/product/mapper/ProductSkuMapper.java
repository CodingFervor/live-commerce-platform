package com.live.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.live.product.entity.ProductSkuDO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSkuDO> {

    @Update("UPDATE t_product_sku SET locked_stock = locked_stock + #{quantity} WHERE id = #{skuId} AND stock - locked_stock >= #{quantity}")
    int deductLockedStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);

    @Update("UPDATE t_product_sku SET stock = stock - locked_stock, locked_stock = 0 WHERE id = #{skuId}")
    int confirmStock(@Param("orderNo") String orderNo);

    @Update("UPDATE t_product_sku SET locked_stock = locked_stock - #{quantity} WHERE id = #{skuId} AND locked_stock >= #{quantity}")
    int rollbackLockedStock(@Param("skuId") Long skuId, @Param("quantity") Integer quantity);
}
