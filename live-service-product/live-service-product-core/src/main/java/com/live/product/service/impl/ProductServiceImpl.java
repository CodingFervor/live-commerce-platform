package com.live.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.live.common.core.exception.BizException;
import com.live.common.core.result.ErrorCode;
import com.live.common.core.result.R;
import com.live.common.core.util.SnowflakeIdUtil;
import com.live.common.redis.util.RedisUtil;
import com.live.product.dto.*;
import com.live.product.entity.ProductSkuDO;
import com.live.product.entity.ProductSpuDO;
import com.live.product.mapper.ProductSkuMapper;
import com.live.product.mapper.ProductSpuMapper;
import com.live.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductSpuMapper spuMapper;
    private final ProductSkuMapper skuMapper;
    private final RedisUtil redisUtil;

    private static final String SKU_STOCK_KEY = "sku:stock:";
    private static final String STOCK_LOCK_KEY = "stock:lock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<Long> createSpu(CreateSpuReq req) {
        // 创建 SPU
        ProductSpuDO spu = new ProductSpuDO();
        spu.setSpuNo("SPU" + SnowflakeIdUtil.nextIdStr());
        spu.setMerchantId(1L); // TODO: 从上下文获取商家ID
        spu.setTitle(req.getTitle());
        spu.setSubtitle(req.getSubtitle());
        spu.setCategoryId(req.getCategoryId());
        spu.setMainImg(req.getMainImg());
        spu.setImgList(req.getImgList());
        spu.setDetailHtml(req.getDetailHtml());
        spu.setStatus(0); // 草稿

        // 计算最低价
        BigDecimal minPrice = req.getSkuList().stream()
                .map(CreateSpuReq.SkuItem::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        spu.setMinPrice(minPrice);

        spuMapper.insert(spu);

        // 创建 SKU 列表
        for (CreateSpuReq.SkuItem item : req.getSkuList()) {
            ProductSkuDO sku = new ProductSkuDO();
            sku.setSpuId(spu.getId());
            sku.setSkuNo("SKU" + SnowflakeIdUtil.nextIdStr());
            sku.setSpecAttrs(item.getSpecAttrs());
            sku.setPrice(item.getPrice());
            sku.setOriginalPrice(item.getOriginalPrice());
            sku.setCostPrice(item.getCostPrice());
            sku.setStock(item.getStock() != null ? item.getStock() : 0);
            sku.setLockedStock(0);
            sku.setBarCode(item.getBarCode());
            sku.setStatus(1);
            skuMapper.insert(sku);
        }

        return R.ok(spu.getId());
    }

    @Override
    public R<Void> updateSpu(Long spuId, UpdateSpuReq req) {
        ProductSpuDO spu = spuMapper.selectById(spuId);
        if (spu == null) {
            return R.fail(ErrorCode.PRODUCT_NOT_FOUND);
        }

        ProductSpuDO update = new ProductSpuDO();
        update.setId(spuId);
        if (req.getTitle() != null) update.setTitle(req.getTitle());
        if (req.getSubtitle() != null) update.setSubtitle(req.getSubtitle());
        if (req.getCategoryId() != null) update.setCategoryId(req.getCategoryId());
        if (req.getMainImg() != null) update.setMainImg(req.getMainImg());
        if (req.getImgList() != null) update.setImgList(req.getImgList());
        if (req.getDetailHtml() != null) update.setDetailHtml(req.getDetailHtml());

        spuMapper.updateById(update);
        return R.ok();
    }

    @Override
    public R<Void> onShelf(Long spuId) {
        ProductSpuDO spu = spuMapper.selectById(spuId);
        if (spu == null) {
            return R.fail(ErrorCode.PRODUCT_NOT_FOUND);
        }
        spu.setStatus(1); // 上架
        spuMapper.updateById(spu);

        // 初始化 Redis 库存缓存
        List<ProductSkuDO> skuList = skuMapper.selectList(
                new LambdaQueryWrapper<ProductSkuDO>().eq(ProductSkuDO::getSpuId, spuId));
        for (ProductSkuDO sku : skuList) {
            String key = SKU_STOCK_KEY + sku.getId();
            redisUtil.set(key, sku.getStock() - sku.getLockedStock());
        }

        return R.ok();
    }

    @Override
    public R<Void> offShelf(Long spuId) {
        ProductSpuDO spu = spuMapper.selectById(spuId);
        if (spu == null) {
            return R.fail(ErrorCode.PRODUCT_NOT_FOUND);
        }
        spu.setStatus(2); // 下架
        spuMapper.updateById(spu);
        return R.ok();
    }

    @Override
    public R<SpuDetailResp> getSpuDetail(Long spuId) {
        ProductSpuDO spu = spuMapper.selectById(spuId);
        if (spu == null) {
            return R.fail(ErrorCode.PRODUCT_NOT_FOUND);
        }

        SpuDetailResp resp = new SpuDetailResp();
        resp.setId(spu.getId());
        resp.setSpuNo(spu.getSpuNo());
        resp.setTitle(spu.getTitle());
        resp.setSubtitle(spu.getSubtitle());
        resp.setCategoryId(spu.getCategoryId());
        resp.setMainImg(spu.getMainImg());
        resp.setImgList(spu.getImgList());
        resp.setDetailHtml(spu.getDetailHtml());
        resp.setStatus(spu.getStatus());
        resp.setMinPrice(spu.getMinPrice());

        List<ProductSkuDO> skuList = skuMapper.selectList(
                new LambdaQueryWrapper<ProductSkuDO>().eq(ProductSkuDO::getSpuId, spuId));
        List<SpuDetailResp.SkuItemResp> skuResps = skuList.stream().map(sku -> {
            SpuDetailResp.SkuItemResp item = new SpuDetailResp.SkuItemResp();
            item.setId(sku.getId());
            item.setSkuNo(sku.getSkuNo());
            item.setSpecAttrs(sku.getSpecAttrs());
            item.setPrice(sku.getPrice());
            item.setOriginalPrice(sku.getOriginalPrice());
            item.setStock(sku.getStock());
            item.setStatus(sku.getStatus());
            return item;
        }).collect(Collectors.toList());
        resp.setSkuList(skuResps);

        return R.ok(resp);
    }

    @Override
    public R<PageResultResp<SpuListResp>> listSpu(SpuListReq req) {
        Page<ProductSpuDO> page = new Page<>(req.getPage(), req.getSize());
        LambdaQueryWrapper<ProductSpuDO> wrapper = new LambdaQueryWrapper<>();

        if (req.getCategoryId() != null) {
            wrapper.eq(ProductSpuDO::getCategoryId, req.getCategoryId());
        }
        if (req.getStatus() != null) {
            wrapper.eq(ProductSpuDO::getStatus, req.getStatus());
        }
        if (req.getKeyword() != null && !req.getKeyword().isEmpty()) {
            wrapper.like(ProductSpuDO::getTitle, req.getKeyword());
        }
        wrapper.orderByDesc(ProductSpuDO::getCreatedAt);

        Page<ProductSpuDO> result = spuMapper.selectPage(page, wrapper);

        PageResultResp<SpuListResp> pageResult = new PageResultResp<>();
        pageResult.setRecords(result.getRecords().stream().map(spu -> {
            SpuListResp item = new SpuListResp();
            item.setId(spu.getId());
            item.setSpuNo(spu.getSpuNo());
            item.setTitle(spu.getTitle());
            item.setMainImg(spu.getMainImg());
            item.setCategoryId(spu.getCategoryId());
            item.setMinPrice(spu.getMinPrice());
            item.setStatus(spu.getStatus());
            return item;
        }).collect(Collectors.toList()));
        pageResult.setTotal(result.getTotal());
        pageResult.setPage(result.getCurrent());
        pageResult.setSize(result.getSize());

        return R.ok(pageResult);
    }

    @Override
    public R<Void> deductStock(Long skuId, Integer quantity, String orderNo) {
        // Redis 预扣库存（使用 Lua 脚本保证原子性）
        String luaScript = "local stock = redis.call('GET', KEYS[1]) " +
                "if not stock or tonumber(stock) < tonumber(ARGV[1]) then return -1 end " +
                "redis.call('DECRBY', KEYS[1], ARGV[1]) " +
                "redis.call('SET', KEYS[2], ARGV[1]) " +
                "return 1";

        Object result = redisUtil.executeLua(luaScript,
                List.of(SKU_STOCK_KEY + skuId, STOCK_LOCK_KEY + orderNo),
                quantity);

        if (result == null || Long.parseLong(result.toString()) < 0) {
            return R.fail(ErrorCode.PRODUCT_STOCK_NOT_ENOUGH);
        }

        // MySQL 扣减锁定库存
        skuMapper.deductLockedStock(skuId, quantity);

        log.info("Stock deducted: skuId={}, quantity={}, orderNo={}", skuId, quantity, orderNo);
        return R.ok();
    }

    @Override
    public R<Void> confirmStock(String orderNo) {
        // MySQL 确认扣减（将锁定库存转为实际扣减）
        skuMapper.confirmStock(orderNo);
        redisUtil.delete(STOCK_LOCK_KEY + orderNo);
        log.info("Stock confirmed: orderNo={}", orderNo);
        return R.ok();
    }

    @Override
    public R<Void> rollbackStock(String orderNo, Long skuId, Integer quantity) {
        // Redis 回滚
        redisUtil.increment(SKU_STOCK_KEY + skuId, quantity);
        redisUtil.delete(STOCK_LOCK_KEY + orderNo);

        // MySQL 回滚锁定库存
        skuMapper.rollbackLockedStock(skuId, quantity);

        log.info("Stock rollback: skuId={}, quantity={}, orderNo={}", skuId, quantity, orderNo);
        return R.ok();
    }
}
