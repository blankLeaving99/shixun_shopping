package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.CartItemMapper;
import com.mall.dao.mapper.SkuMapper;
import com.mall.model.entity.CartItem;
import com.mall.model.entity.Sku;
import com.mall.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {

    private final CartItemMapper cartItemMapper;
    private final SkuMapper skuMapper;

    @Override
    public void addCart(Long userId, Long skuId, Integer count) {
        // 检查SKU是否存在
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null || sku.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }

        // 检查库存
        if (sku.getStock() < count) {
            throw new BusinessException("库存不足");
        }

        // 检查购物车中是否已存在
        CartItem existing = cartItemMapper.selectOne(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getSkuId, skuId)
        );

        if (existing != null) {
            // 已存在，合并数量
            existing.setCount(existing.getCount() + count);
            if (existing.getCount() > 99) {
                existing.setCount(99);
            }
            existing.setUpdateTime(LocalDateTime.now());
            cartItemMapper.updateById(existing);
        } else {
            // 新增
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setSkuId(skuId);
            item.setCount(count);
            item.setSelected(true);
            item.setCreateTime(LocalDateTime.now());
            item.setUpdateTime(LocalDateTime.now());
            cartItemMapper.insert(item);
        }
    }

    @Override
    public List<CartItem> getCartList(Long userId) {
        return cartItemMapper.selectList(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .orderByDesc(CartItem::getCreateTime)
        );
    }

    @Override
    public void updateCart(Long userId, Long skuId, Integer count, Boolean selected) {
        CartItem item = cartItemMapper.selectOne(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .eq(CartItem::getSkuId, skuId)
        );

        if (item == null) {
            throw new BusinessException("购物车中不存在该商品");
        }

        if (count != null) {
            if (count <= 0) {
                cartItemMapper.deleteById(item.getId());
                return;
            }
            item.setCount(Math.min(count, 99));
        }
        if (selected != null) {
            item.setSelected(selected);
        }
        item.setUpdateTime(LocalDateTime.now());
        cartItemMapper.updateById(item);
    }

    @Override
    public void removeCart(Long userId, List<Long> skuIds) {
        cartItemMapper.delete(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
                .in(CartItem::getSkuId, skuIds)
        );
    }

    @Override
    public void clearCart(Long userId) {
        cartItemMapper.delete(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
        );
    }

    @Override
    public Integer getCartCount(Long userId) {
        return Math.toIntExact(cartItemMapper.selectCount(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId)
        ));
    }

    @Override
    public void selectAll(Long userId, Boolean selected) {
        CartItem update = new CartItem();
        update.setSelected(selected);
        cartItemMapper.update(update, new LambdaQueryWrapper<CartItem>()
            .eq(CartItem::getUserId, userId));
    }

    @Override
    public void mergeCart(Long userId, List<CartItem> localCartItems) {
        for (CartItem localItem : localCartItems) {
            Sku sku = skuMapper.selectById(localItem.getSkuId());
            if (sku == null || sku.getStatus() != 1) {
                continue;
            }

            CartItem existing = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                    .eq(CartItem::getUserId, userId)
                    .eq(CartItem::getSkuId, localItem.getSkuId()));

            if (existing != null) {
                existing.setCount(Math.min(existing.getCount() + localItem.getCount(), 99));
                existing.setUpdateTime(LocalDateTime.now());
                cartItemMapper.updateById(existing);
            } else {
                CartItem item = new CartItem();
                item.setUserId(userId);
                item.setSkuId(localItem.getSkuId());
                item.setCount(Math.min(localItem.getCount(), 99));
                item.setSelected(true);
                item.setInvalid(false);
                item.setCreateTime(LocalDateTime.now());
                item.setUpdateTime(LocalDateTime.now());
                cartItemMapper.insert(item);
            }
        }
    }

    @Override
    public void checkInvalidItems(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(
            new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getUserId, userId));

        for (CartItem item : items) {
            Sku sku = skuMapper.selectById(item.getSkuId());
            boolean isInvalid = (sku == null || sku.getStatus() != 1 || sku.getStock() <= 0);
            if (isInvalid != Boolean.TRUE.equals(item.getInvalid())) {
                item.setInvalid(isInvalid);
                item.setUpdateTime(LocalDateTime.now());
                cartItemMapper.updateById(item);
            }
        }
    }
}
