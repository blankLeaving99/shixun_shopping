package com.mall.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review")
public class Review {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long spuId;

    private Long skuId;

    private Long orderId;

    private String orderNo;

    private Integer rating;

    private String content;

    private String images;

    private Integer isAnonymous;

    private String reply;

    private LocalDateTime replyTime;

    private String appendContent;

    private LocalDateTime appendTime;

    private Integer status;

    private Integer auditStatus;

    private String auditRemark;

    private LocalDateTime auditTime;

    private Long auditorId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
