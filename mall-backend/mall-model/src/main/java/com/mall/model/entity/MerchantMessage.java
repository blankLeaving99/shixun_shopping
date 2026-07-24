package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商家消息
 */
@Data
@TableName("merchant_message")
public class MerchantMessage {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long shopId;

    private Long orderId;

    private String type;

    private String title;

    private String content;

    private Integer isRead;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
