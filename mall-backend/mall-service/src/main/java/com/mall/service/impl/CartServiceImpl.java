package com.mall.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.SkuMapper;
import com.mall.model.entity.CartItem;
import com.mall.model.entity.Sku;
import com.mall.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.mall.common.constant.RedisKey.CART_PREFIX;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final StringRedisTemplate redisTemplate;
    private final SkuMapper skuMapper;

    @Override
    public void addCart(Long userId, Long skuId, Integer count) {
        String key = CART_PREFIX + userId;
        String field = String.valueOf(skuId);

        // 检查SKU是否存在
        Sku sku = skuMapper.selectById(skuId);
        if (sku == null || sku.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }

        // 检查库存
        if (sku.getStock() < count) {
            throw new BusinessException("库存不足");
        }

        // 获取购物车中该商品
        String value = redisTemplate.opsForHash().get(key, field).toString();
        if (value != null && !value.isEmpty()) {
            // 已存在，合并数量
            CartItem item = JSONUtil.toBean(value, CartItem.class);
            item.setCount(item.getCount() + count);
            if (item.getCount() > 99) {
                item.setCount(99);
            }
            redisTemplate.opsForHash().put(key, field, JSONUtil.toJsonStr(item));
        } else {
            // 新增
            CartItem item = new CartItem();
            item.setSkuId(skuId);
            item.setCount(count);
            item.setSelected(true);
            item.setAddTime(System.currentTimeMillis());
            redisTemplate.opsForHash().put(key, field, JSONUtil.toJsonStr(item));
        }
    }

    @Override
    public List<CartItem> getCartList(Long userId) {
        String key = CART_PREFIX + userId;
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(key);

        List<CartItem> items = new ArrayList<>();
        for (Object value : entries.values()) {
            CartItem item = JSONUtil.toBean(value.toString(), CartItem.class);
            items.add(item);
        }
        return items;
    }

    @Override
    public void updateCart(Long userId, Long skuId, Integer count, Boolean selected) {
        String key = CART_PREFIX + userId;
        String field = String.valueOf(skuId);

        String value = redisTemplate.opsForHash().get(key, field).toString();
        if (value == null || value.isEmpty()) {
            throw new BusinessException("购物车中不存在该商品");
        }

        CartItem item = JSONUtil.toBean(value, CartItem.class);
        if (count != null) {
            if (count <= 0) {
                redisTemplate.opsForHash().delete(key, field);
                return;
            }
            item.setCount(Math.min(count, 99));
        }
        if (selected != null) {
            item.setSelected(selected);
        }
        redisTemplate.opsForHash().put(key, field, JSONUtil.toJsonStr(item));
    }

    @Override
    public void removeCart(Long userId, List<Long> skuIds) {
        String key = CART_PREFIX + userId;
        Object[] fields = skuIds.stream().map(String::valueOf).toArray();
        redisTemplate.opsForHash().delete(key, fields);
    }

    @Override
    public void clearCart(Long userId) {
        String key = CART_PREFIX + userId;
        redisTemplate.delete(key);
    }

    @Override
    public Integer getCartCount(Long userId) {
        String key = CART_PREFIX + userId;
        Long size = redisTemplate.opsForHash().size(key);
        return size != null ? size.intValue() : 0;
    }
}
