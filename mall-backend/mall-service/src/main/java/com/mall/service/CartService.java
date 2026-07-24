package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.CartItem;

import java.util.List;

public interface CartService {

    void addCart(Long userId, Long skuId, Integer count);

    List<CartItem> getCartList(Long userId);

    void updateCart(Long userId, Long skuId, Integer count, Boolean selected);

    void removeCart(Long userId, List<Long> skuIds);

    void clearCart(Long userId);

    Integer getCartCount(Long userId);

    void selectAll(Long userId, Boolean selected);
}
