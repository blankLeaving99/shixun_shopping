package com.mall.controller.portal;

import com.mall.common.annotation.OperLog;
import com.mall.common.result.Result;
import com.mall.model.dto.AddressDTO;
import com.mall.model.entity.UserAddress;
import com.mall.service.UserAddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "收货地址接口")
@RestController
@RequestMapping("/api/portal/user/address")
@RequiredArgsConstructor
public class AddressController {

    private final UserAddressService addressService;

    @Operation(summary = "获取地址列表")
    @GetMapping("/list")
    public Result<List<UserAddress>> getAddressList(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<UserAddress> list = addressService.getAddressList(userId);
        return Result.success(list);
    }

    @Operation(summary = "获取地址详情")
    @GetMapping("/{id}")
    public Result<UserAddress> getAddressDetail(Authentication authentication,
                                                @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        UserAddress address = addressService.getById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            return Result.error(404, "地址不存在");
        }
        return Result.success(address);
    }

    @Operation(summary = "新增地址")
    @PostMapping
    @OperLog(module = "收货地址", operation = "新增地址")
    public Result<Void> addAddress(Authentication authentication,
                                   @Valid @RequestBody AddressDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        addressService.addAddress(userId, dto);
        return Result.success();
    }

    @Operation(summary = "修改地址")
    @PutMapping("/{id}")
    @OperLog(module = "收货地址", operation = "修改地址")
    public Result<Void> updateAddress(Authentication authentication,
                                      @PathVariable Long id,
                                      @Valid @RequestBody AddressDTO dto) {
        Long userId = (Long) authentication.getPrincipal();
        dto.setId(id);
        addressService.updateAddress(userId, dto);
        return Result.success();
    }

    @Operation(summary = "删除地址")
    @DeleteMapping("/{id}")
    @OperLog(module = "收货地址", operation = "删除地址")
    public Result<Void> deleteAddress(Authentication authentication,
                                      @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        addressService.deleteAddress(userId, id);
        return Result.success();
    }

    @Operation(summary = "设为默认地址")
    @PutMapping("/{id}/default")
    @OperLog(module = "收货地址", operation = "设为默认地址")
    public Result<Void> setDefault(Authentication authentication,
                                   @PathVariable Long id) {
        Long userId = (Long) authentication.getPrincipal();
        addressService.setDefault(userId, id);
        return Result.success();
    }
}
