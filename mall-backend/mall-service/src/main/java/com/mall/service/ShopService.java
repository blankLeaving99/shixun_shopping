package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.Shop;
import com.mall.model.entity.ShopApply;
import com.mall.common.result.PageResult;

import java.util.Map;

public interface ShopService extends IService<Shop> {

    void applyShop(Long userId, ShopApply apply);

    Shop getMyShop(Long userId);

    void updateShop(Long userId, Shop shop);

    Shop getShopDetail(Long shopId);

    PageResult<Shop> getShopList(String keyword, Integer page, Integer pageSize);

    void auditShop(Long applyId, Integer status, String rejectReason);

    PageResult<ShopApply> getApplyList(Integer status, Integer page, Integer pageSize);

    void freezeShop(Long shopId);

    void unfreezeShop(Long shopId);
}