package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.CartItemMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.dao.mapper.SpuMapper;
import com.mall.model.entity.CartItem;
import com.mall.model.entity.Sku;
import com.mall.model.entity.Spu;
import com.mall.model.vo.CartItemVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 购物车多商家补丁
 * <p>
 * 核心变更：
 * 1. 加入购物车时回填 shopId（通过 SKU → Spu 链路反查）
 * 2. getCartList 返回按店铺分组的购物车视图
 * 3. checkInvalidItems 刷新 shopId 防止脏数据
 * 4. getSelectedItemsByShop 为拆单准备数据
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CartServiceMerchantPatch {

    private final CartItemMapper cartItemMapper;
    private final SkuMapper skuMapper;
    private final SpuMapper spuMapper;

    /**
     * 根据 SKU 反查 shopId。
     * 优先取 sku.shop_id，若为 0 则回溯到 spu.shop_id。
     */
    public Long resolveShopId(Long skuId) {
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null) {
            return 0L;
        }
        // SKU 自身有 shopId
        if (sku.getShopId() != null && sku.getShopId() > 0) {
            return sku.getShopId();
        }
        // 回溯到 SPU
        if (sku.getSpuId() != null) {
            Spu spu = spuMapper.selectById(sku.getSpuId());
            if (spu != null && spu.getShopId() != null) {
                return spu.getShopId();
            }
        }
        return 0L;
    }

    /**
     * 刷新购物车项的 shopId（增量：只处理 shopId 为 null 或 0 的记录）
     */
    public void refreshShopIds(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .and(w -> w.isNull(CartItem::getShopId)
                                .or().eq(CartItem::getShopId, 0)));

        for (CartItem item : items) {
            Long shopId = resolveShopId(item.getSkuId());
            if (shopId > 0) {
                item.setShopId(shopId);
                cartItemMapper.updateById(item);
            }
        }
    }

    /**
     * 获取按店铺分组的购物车列表。
     * Key = shopId, Value = 该店铺下的购物车商品 VO 列表。
     */
    public Map<Long, List<CartItemVO>> getCartListGroupedByShop(Long userId) {
        // 先刷新缺失的 shopId
        refreshShopIds(userId);

        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .orderByDesc(CartItem::getCreateTime));

        Map<Long, List<CartItemVO>> grouped = new LinkedHashMap<>();
        for (CartItem item : items) {
            CartItemVO vo = convertToVO(item);
            Long shopId = item.getShopId() != null ? item.getShopId() : 0L;
            grouped.computeIfAbsent(shopId, k -> new ArrayList<>()).add(vo);
        }
        return grouped;
    }

    /**
     * 获取已选中项按店铺分组（结算页 / 拆单前置）。
     */
    public Map<Long, List<CartItem>> getSelectedItemsByShop(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getSelected, true)
                        .eq(CartItem::getInvalid, false));

        return items.stream()
                .collect(Collectors.groupingBy(
                        item -> item.getShopId() != null ? item.getShopId() : 0L,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    /**
     * 获取已选中项按店铺分组，同时填充 SKU 信息。
     * 供 OrderServiceMerchantPatch 拆单使用。
     */
    public Map<Long, List<CartItemWithSku>> getSelectedItemsWithSkuByShop(Long userId) {
        Map<Long, List<CartItem>> grouped = getSelectedItemsByShop(userId);
        Map<Long, List<CartItemWithSku>> result = new LinkedHashMap<>();

        for (Map.Entry<Long, List<CartItem>> entry : grouped.entrySet()) {
            List<CartItemWithSku> enriched = entry.getValue().stream()
                    .map(ci -> {
                        Sku sku = skuMapper.selectById(ci.getSkuId());
                        return new CartItemWithSku(ci, sku);
                    })
                    .filter(cws -> cws.getSku() != null && cws.getSku().getStatus() == 1)
                    .collect(Collectors.toList());
            if (!enriched.isEmpty()) {
                result.put(entry.getKey(), enriched);
            }
        }
        return result;
    }

    /**
     * 结算时校验选中项：刷新 shopId + 检查有效性。
     */
    public void validateSelectedItems(Long userId) {
        refreshShopIds(userId);

        List<CartItem> selected = cartItemMapper.selectList(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getUserId, userId)
                        .eq(CartItem::getSelected, true));

        for (CartItem item : selected) {
            Sku sku = skuMapper.selectById(item.getSkuId());
            if (sku == null || sku.getStatus() != 1 || sku.getStock() < item.getCount()) {
                throw new BusinessException("购物车中存在无效或库存不足的商品：" + item.getSkuId());
            }
        }
    }

    private CartItemVO convertToVO(CartItem item) {
        CartItemVO vo = new CartItemVO();
        vo.setSkuId(item.getSkuId());
        vo.setCount(item.getCount());
        vo.setSelected(item.getSelected());
        vo.setValid(!Boolean.TRUE.equals(item.getInvalid()));

        Sku sku = skuMapper.selectById(item.getSkuId());
        if (sku != null) {
            vo.setSpuId(sku.getSpuId());
            vo.setSkuName(sku.getSkuName());
            vo.setImage(sku.getImage());
            vo.setSpecs(sku.getSpecs());
            vo.setPrice(sku.getPrice());
            vo.setStock(sku.getStock());

            Spu spu = spuMapper.selectById(sku.getSpuId());
            if (spu != null) {
                vo.setSpuName(spu.getSpuName());
            }
        }
        return vo;
    }

    /**
     * 内部 DTO：CartItem + Sku 的组合，用于拆单。
     */
    public record CartItemWithSku(CartItem cartItem, Sku sku) {
        public Long getSkuId() { return cartItem.getSkuId(); }
        public int getCount() { return cartItem.getCount(); }
    }
}
