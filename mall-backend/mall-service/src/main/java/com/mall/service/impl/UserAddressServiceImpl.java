package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mall.common.exception.BusinessException;
import com.mall.dao.mapper.UserAddressMapper;
import com.mall.model.dto.AddressDTO;
import com.mall.model.entity.UserAddress;
import com.mall.service.UserAddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {

    @Override
    public List<UserAddress> getAddressList(Long userId) {
        return this.list(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime));
    }

    @Override
    @Transactional
    public void addAddress(Long userId, AddressDTO dto) {
        // 检查地址数量限制
        Long count = this.count(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
        if (count >= 20) {
            throw new BusinessException("收货地址数量已达上限（最多20个）");
        }

        UserAddress address = convertToEntity(dto);
        address.setUserId(userId);

        // 如果设为默认，先取消其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(userId);
        }

        this.save(address);
    }

    @Override
    @Transactional
    public void updateAddress(Long userId, AddressDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("地址ID不能为空");
        }

        UserAddress address = this.getById(dto.getId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        UserAddress update = convertToEntity(dto);
        update.setId(dto.getId());

        // 如果设为默认，先取消其他默认
        if (dto.getIsDefault() != null && dto.getIsDefault() == 1) {
            clearDefault(userId);
        }

        this.updateById(update);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        UserAddress address = this.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        this.removeById(addressId);
    }

    @Override
    @Transactional
    public void setDefault(Long userId, Long addressId) {
        UserAddress address = this.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        clearDefault(userId);

        UserAddress update = new UserAddress();
        update.setId(addressId);
        update.setIsDefault(1);
        this.updateById(update);
    }

    private void clearDefault(Long userId) {
        UserAddress update = new UserAddress();
        update.setIsDefault(0);
        this.update(update, new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .eq(UserAddress::getIsDefault, 1));
    }

    private UserAddress convertToEntity(AddressDTO dto) {
        UserAddress address = new UserAddress();
        address.setReceiverName(dto.getReceiverName());
        address.setReceiverPhone(dto.getReceiverPhone());
        address.setProvince(dto.getProvince());
        address.setCity(dto.getCity());
        address.setDistrict(dto.getDistrict());
        address.setDetailAddress(dto.getDetailAddress());
        address.setIsDefault(dto.getIsDefault() != null ? dto.getIsDefault() : 0);
        address.setTag(dto.getTag());
        return address;
    }
}
