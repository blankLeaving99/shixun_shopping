package com.mall.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 收货地址DTO
 */
@Data
public class AddressDTO {

    private Long id;

    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "联系电话不能为空")
    private String receiverPhone;

    private String province;

    private String city;

    private String district;

    @NotBlank(message = "详细地址不能为空")
    private String detailAddress;

    private Integer isDefault;

    private String tag;
}
