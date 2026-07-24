package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家仪表盘VO
 */
@Data
public class MerchantDashboardVO implements Serializable {

    private Long merchantId;

    private Integer totalOrders;

    private BigDecimal totalRevenue;

    private Integer newCustomers;

    private Integer pendingOrders;

    private Integer completedOrders;

    private BigDecimal averageOrderValue;

    private Integer productCount;

    private Integer reviewCount;
}