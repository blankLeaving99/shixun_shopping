package com.mall.model.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商家消息VO
 */
@Data
public class MerchantMessageVO implements Serializable {

    private Long messageId;

    private Long merchantId;

    private String title;

    private String content;

    private Integer type;

    private Boolean isRead;

    private LocalDateTime sendTime;
}