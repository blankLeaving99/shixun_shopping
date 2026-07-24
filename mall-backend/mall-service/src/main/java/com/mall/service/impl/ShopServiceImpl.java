package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.common.result.PageResult;
import com.mall.dao.mapper.ShopApplyMapper;
import com.mall.dao.mapper.ShopMapper;
import com.mall.model.entity.Shop;
import com.mall.model.entity.ShopApply;
import com.mall.service.ShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements ShopService {

    private final ShopApplyMapper shopApplyMapper;

    @Override
    @Transactional
    public void applyShop(Long userId, ShopApply apply) {
        // 检查是否已有审核中的申请
        ShopApply existingApply = shopApplyMapper.selectOne(
                new LambdaQueryWrapper<ShopApply>()
                        .eq(ShopApply::getUserId, userId)
                        .eq(ShopApply::getStatus, 0));
        if (existingApply != null) {
            throw new BusinessException("您已有审核中的入驻申请，请耐心等待");
        }

        // 检查是否已有店铺
        Shop existingShop = this.getOne(
                new LambdaQueryWrapper<Shop>()
                        .eq(Shop::getUserId, userId));
        if (existingShop != null) {
            throw new BusinessException("您已有店铺，无需重复入驻");
        }

        apply.setUserId(userId);
        apply.setStatus(0); // 待审核
        shopApplyMapper.insert(apply);
    }

    @Override
    public Shop getMyShop(Long userId) {
        Shop shop = this.getOne(
                new LambdaQueryWrapper<Shop>()
                        .eq(Shop::getUserId, userId));
        if (shop == null) {
            throw new BusinessException("您还没有店铺");
        }
        return shop;
    }

    @Override
    @Transactional
    public void updateShop(Long userId, Shop shop) {
        Shop existingShop = this.getOne(
                new LambdaQueryWrapper<Shop>()
                        .eq(Shop::getUserId, userId));
        if (existingShop == null) {
            throw new BusinessException("店铺不存在");
        }

        // 只更新允许修改的字段
        existingShop.setShopName(shop.getShopName());
        existingShop.setShopLogo(shop.getShopLogo());
        existingShop.setShopDesc(shop.getShopDesc());
        existingShop.setContactName(shop.getContactName());
        existingShop.setContactPhone(shop.getContactPhone());
        existingShop.setProvince(shop.getProvince());
        existingShop.setCity(shop.getCity());
        existingShop.setDistrict(shop.getDistrict());
        existingShop.setDetailAddress(shop.getDetailAddress());
        this.updateById(existingShop);
    }

    @Override
    public Shop getShopDetail(Long shopId) {
        Shop shop = this.getById(shopId);
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }
        return shop;
    }

    @Override
    public PageResult<Shop> getShopList(String keyword, Integer page, Integer pageSize) {
        LambdaQueryWrapper<Shop> wrapper = new LambdaQueryWrapper<Shop>()
                .eq(Shop::getStatus, 1) // 只显示正常状态的店铺
                .orderByDesc(Shop::getScore);

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Shop::getShopName, keyword);
        }

        Page<Shop> pageResult = this.page(new Page<>(page, pageSize), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void auditShop(Long applyId, Integer status, String rejectReason) {
        ShopApply apply = shopApplyMapper.selectById(applyId);
        if (apply == null) {
            throw new BusinessException("申请记录不存在");
        }

        if (apply.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }

        apply.setStatus(status);
        apply.setRejectReason(rejectReason);
        shopApplyMapper.updateById(apply);

        // 如果审核通过，创建店铺
        if (status == 1) {
            Shop shop = new Shop();
            shop.setUserId(apply.getUserId());
            shop.setShopName(apply.getShopName());
            shop.setShopLogo(apply.getShopLogo());
            shop.setShopDesc(apply.getShopDesc());
            shop.setContactName(apply.getContactName());
            shop.setContactPhone(apply.getContactPhone());
            shop.setBusinessLicense(apply.getBusinessLicense());
            shop.setProvince(apply.getProvince());
            shop.setCity(apply.getCity());
            shop.setDistrict(apply.getDistrict());
            shop.setDetailAddress(apply.getDetailAddress());
            shop.setStatus(1); // 正常状态
            this.save(shop);
        }
    }

    @Override
    public PageResult<ShopApply> getApplyList(Integer status, Integer page, Integer pageSize) {
        LambdaQueryWrapper<ShopApply> wrapper = new LambdaQueryWrapper<ShopApply>()
                .orderByDesc(ShopApply::getCreateTime);

        if (status != null) {
            wrapper.eq(ShopApply::getStatus, status);
        }

        Page<ShopApply> pageResult = shopApplyMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, pageSize);
    }

    @Override
    @Transactional
    public void freezeShop(Long shopId) {
        Shop shop = this.getById(shopId);
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }

        if (shop.getStatus() == 0) {
            throw new BusinessException("店铺已被冻结");
        }

        shop.setStatus(0); // 冻结
        this.updateById(shop);
    }

    @Override
    @Transactional
    public void unfreezeShop(Long shopId) {
        Shop shop = this.getById(shopId);
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }

        if (shop.getStatus() == 1) {
            throw new BusinessException("店铺状态正常，无需解冻");
        }

        shop.setStatus(1); // 解冻
        this.updateById(shop);
    }
}