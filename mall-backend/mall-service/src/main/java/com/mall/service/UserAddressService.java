package com.mall.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mall.model.entity.UserAddress;

import java.util.List;

public interface UserAddressService extends IService<UserAddress> {

    List<UserAddress> getAddressList(Long userId);

    void addAddress(Long userId, com.mall.model.dto.AddressDTO dto);

    void updateAddress(Long userId, com.mall.model.dto.AddressDTO dto);

    void deleteAddress(Long userId, Long addressId);

    void setDefault(Long userId, Long addressId);
}
