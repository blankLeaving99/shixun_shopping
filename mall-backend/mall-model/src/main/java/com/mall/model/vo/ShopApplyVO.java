package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 店铺申请VO
 */
@Data
public class ShopApplyVO implements Serializable {

    private Long applyId;

    private Long shopId;

    private String shopName;

    private String description;

    private String contactName;

    private String contactPhone;

    private String contactEmail;

    private String businessLicense;

    private String logo;

    private String address;

    private Integer status;

    private LocalDateTime applyTime;

    private LocalDateTime auditTime;

    private String auditComments;
}