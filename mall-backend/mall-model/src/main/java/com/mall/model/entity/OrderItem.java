package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单商品项
 */
@Data
@TableName("order_item")
public class OrderItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private Long orderId;

    private String orderNo;

    private Long spuId;

    private Long skuId;

    private String skuName;

    private String skuImage;

    private String skuSpecs;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal totalPrice;
}
