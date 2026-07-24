package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("pay_order")
public class PayOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String payOrderNo;
    private Long orderId;
    private Long userId;
    private String payChannel;
    private BigDecimal payAmount;
    private Integer payStatus; // 0待支付 1已支付 2已退款 3已关闭
    private String transactionId;
    private LocalDateTime payTime;
    private LocalDateTime expireTime;
    private String notifyUrl;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
