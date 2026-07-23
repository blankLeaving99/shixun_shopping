package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("shipping_info")
public class ShippingInfo {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String orderNo;

    private String company;

    private String trackingNo;

    private String logisticsInfo;

    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
