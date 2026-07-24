package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.ShopMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.model.entity.Shop;
import com.mall.model.entity.Sku;
import com.mall.model.entity.Spu;
import com.mall.model.vo.ProductDetailVO;
import com.mall.model.vo.SkuVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品多商家补丁
 * <p>
 * 核心变更：
 * 1. getProductDetail — 详情页展示店铺名称、评分、Logo
 * 2. getProductsByShop — 按 shopId 筛选店铺下的 SPU 列表（商家后台）
 * 3. getShopProductDetail — 商家后台查看自己的商品详情
 * 4. validateShopOwnership — 校验商品归属（商家只能操作自己的商品）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductServiceMerchantPatch {

    private final SpuMapper spuMapper;
    private final SkuMapper skuMapper;
    private final ShopMapper shopMapper;

    /**
     * 获取商品详情（增强版），包含店铺信息。
     */
    public ProductDetailVO getProductDetailWithShopInfo(Long spuId) {
        Spu spu = spuMapper.selectById(spuId);
        if (spu == null || spu.getStatus() != 2) {
            throw new BusinessException("商品不存在或已下架");
        }

        ProductDetailVO vo = new ProductDetailVO();
        vo.setId(spu.getId());
        vo.setSpuName(spu.getSpuName());
        vo.setSubTitle(spu.getSubTitle());
        vo.setCategoryId(spu.getCategoryId());
        vo.setBrandId(spu.getBrandId());
        vo.setDetailHtml(spu.getDetailHtml());
        vo.setParams(spu.getParams());
        vo.setPriceMin(spu.getPriceMin());
        vo.setPriceMax(spu.getPriceMax());
        vo.setTotalSales(spu.getTotalSales());
        vo.setVideoUrl(spu.getVideoUrl());

        // 填充店铺信息
        if (spu.getShopId() != null && spu.getShopId() > 0) {
            Shop shop = shopMapper.selectById(spu.getShopId());
            if (shop != null) {
                vo.setShopId(shop.getId());
                vo.setShopName(shop.getShopName());
                vo.setShopLogo(shop.getShopLogo());
                vo.setShopScore(shop.getScore());
            }
        }

        // 解析主图
        if (spu.getMainImages() != null && !spu.getMainImages().isEmpty()) {
            String[] images = spu.getMainImages().replace("[", "").replace("]", "")
                    .replace("\"", "").split(",");
            vo.setMainImages(Arrays.stream(images).map(String::trim).collect(Collectors.toList()));
        }

        // 获取 SKU 列表
        List<Sku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>()
                        .eq(Sku::getSpuId, spuId)
                        .eq(Sku::getStatus, 1));
        vo.setSkus(skus.stream().map(this::convertToSkuVO).collect(Collectors.toList()));

        // 提取规格键
        if (!skus.isEmpty()) {
            String specs = skus.get(0).getSpecs();
            if (specs != null && !specs.isEmpty()) {
                Map<String, String> specMap = cn.hutool.json.JSONUtil.toBean(specs, Map.class);
                vo.setSpecKeys(new ArrayList<>(specMap.keySet()));
            }
        }

        return vo;
    }

    /**
     * 按店铺获取 SPU 列表（分页）。
     * 供前台"店铺主页"和商家后台使用。
     */
    public Page<Spu> getProductsByShop(Long shopId, Integer page, Integer pageSize) {
        return spuMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<Spu>()
                        .eq(Spu::getShopId, shopId)
                        .eq(Spu::getStatus, 2) // 仅上架商品
                        .orderByDesc(Spu::getCreateTime));
    }

    /**
     * 商家后台：获取店铺所有商品（含下架）。
     */
    public Page<Spu> getShopProductsForMerchant(Long shopId, Integer status,
                                                 Integer page, Integer pageSize) {
        LambdaQueryWrapper<Spu> wrapper = new LambdaQueryWrapper<Spu>()
                .eq(Spu::getShopId, shopId)
                .orderByDesc(Spu::getCreateTime);

        if (status != null) {
            wrapper.eq(Spu::getStatus, status);
        }

        return spuMapper.selectPage(new Page<>(page, pageSize), wrapper);
    }

    /**
     * 商家后台：获取商品详情（含库存、成本价等敏感信息）。
     */
    public Map<String, Object> getShopProductDetail(Long shopId, Long spuId) {
        Spu spu = spuMapper.selectById(spuId);
        if (spu == null || !shopId.equals(spu.getShopId())) {
            throw new BusinessException("商品不存在或无权访问");
        }

        List<Sku> skus = skuMapper.selectList(
                new LambdaQueryWrapper<Sku>()
                        .eq(Sku::getSpuId, spuId)
                        .orderByAsc(Sku::getId));

        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("spu", spu);
        detail.put("skus", skus.stream().map(sku -> {
            Map<String, Object> skuInfo = new LinkedHashMap<>();
            skuInfo.put("id", sku.getId());
            skuInfo.put("skuName", sku.getSkuName());
            skuInfo.put("skuCode", sku.getSkuCode());
            skuInfo.put("specs", sku.getSpecs());
            skuInfo.put("price", sku.getPrice());
            skuInfo.put("originalPrice", sku.getOriginalPrice());
            skuInfo.put("costPrice", sku.getCostPrice()); // 商家可见成本价
            skuInfo.put("stock", sku.getStock());
            skuInfo.put("lockedStock", sku.getLockedStock());
            skuInfo.put("sales", sku.getSales());
            skuInfo.put("image", sku.getImage());
            skuInfo.put("status", sku.getStatus());
            return skuInfo;
        }).collect(Collectors.toList()));

        return detail;
    }

    /**
     * 校验商品归属：判断指定商品是否属于给定店铺。
     * 商家后台操作时调用此方法做权限校验。
     */
    public boolean validateShopOwnership(Long shopId, Long spuId) {
        Spu spu = spuMapper.selectById(spuId);
        if (spu == null) {
            return false;
        }
        return shopId.equals(spu.getShopId());
    }

    /**
     * 校验 SKU 归属：判断指定 SKU 是否属于给定店铺。
     */
    public boolean validateSkuOwnership(Long shopId, Long skuId) {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return false;
        }
        if (sku.getShopId() != null && sku.getShopId() > 0) {
            return shopId.equals(sku.getShopId());
        }
        // SKU 无 shopId 时回溯到 SPU
        if (sku.getSpuId() != null) {
            return validateShopOwnership(shopId, sku.getSpuId());
        }
        return false;
    }

    /**
     * 获取店铺统计数据（商品数、总销量等）。
     */
    public Map<String, Object> getShopProductStats(Long shopId) {
        // 上架商品数
        Long activeCount = spuMapper.selectCount(
                new LambdaQueryWrapper<Spu>()
                        .eq(Spu::getShopId, shopId)
                        .eq(Spu::getStatus, 2));

        // 全部商品数
        Long totalCount = spuMapper.selectCount(
                new LambdaQueryWrapper<Spu>()
                        .eq(Spu::getShopId, shopId));

        // 总销量
        List<Spu> allProducts = spuMapper.selectList(
                new LambdaQueryWrapper<Spu>()
                        .eq(Spu::getShopId, shopId)
                        .select(Spu::getTotalSales));
        int totalSales = allProducts.stream()
                .mapToInt(p -> p.getTotalSales() != null ? p.getTotalSales() : 0)
                .sum();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("activeCount", activeCount);
        stats.put("totalCount", totalCount);
        stats.put("totalSales", totalSales);
        return stats;
    }

    private SkuVO convertToSkuVO(Sku sku) {
        SkuVO vo = new SkuVO();
        vo.setId(sku.getId());
        vo.setSkuName(sku.getSkuName());
        vo.setSpecs(sku.getSpecs());
        vo.setPrice(sku.getPrice());
        vo.setOriginalPrice(sku.getOriginalPrice());
        vo.setStock(sku.getStock());
        vo.setSales(sku.getSales());
        vo.setImage(sku.getImage());
        return vo;
    }
}
