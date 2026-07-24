-- ============================================================
-- 多商家入驻模块：店铺表、入驻申请表、商家消息表
-- 技术栈：Spring Boot 3 + Vue 3 + MySQL 8.0+
-- ============================================================

USE `shixun_mall`;

-- ==================== 店铺表 ====================

CREATE TABLE IF NOT EXISTS `shop` (
    `id`                BIGINT          PRIMARY KEY AUTO_INCREMENT,
    `user_id`           BIGINT          NOT NULL COMMENT '店主用户ID',
    `shop_name`         VARCHAR(100)    NOT NULL COMMENT '店铺名称',
    `shop_logo`         VARCHAR(500)    COMMENT '店铺Logo',
    `shop_desc`         VARCHAR(500)    COMMENT '店铺简介',
    `contact_name`      VARCHAR(50)     COMMENT '联系人姓名',
    `contact_phone`     VARCHAR(20)     COMMENT '联系电话',
    `business_license`  VARCHAR(500)    COMMENT '营业执照图片URL',
    `province`          VARCHAR(50)     COMMENT '省份',
    `city`              VARCHAR(50)     COMMENT '城市',
    `district`          VARCHAR(50)     COMMENT '区县',
    `detail_address`    VARCHAR(200)    COMMENT '详细地址',
    `status`            TINYINT         DEFAULT 0 COMMENT '0待审核 1正常 2冻结 3拒绝',
    `commission_rate`   DECIMAL(5,2)    DEFAULT 5.00 COMMENT '平台佣金比例(%)',
    `score`             DECIMAL(3,1)    DEFAULT 5.0 COMMENT '店铺评分',
    `sales_count`       INT             DEFAULT 0 COMMENT '累计销量',
    `create_time`       DATETIME        DEFAULT CURRENT_TIMESTAMP,
    `update_time`       DATETIME        DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted`           TINYINT         DEFAULT 0,

    INDEX `idx_user_id`     (`user_id`),
    INDEX `idx_status`      (`status`),
    INDEX `idx_shop_name`   (`shop_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='店铺表';

-- ==================== 入驻申请表 ====================

CREATE TABLE IF NOT EXISTS `shop_apply` (
    `id`                BIGINT          PRIMARY KEY AUTO_INCREMENT,
    `user_id`           BIGINT          NOT NULL COMMENT '申请人用户ID',
    `shop_name`         VARCHAR(100)    NOT NULL COMMENT '申请店铺名称',
    `business_license`  VARCHAR(500)    NOT NULL COMMENT '营业执照图片URL',
    `contact_name`      VARCHAR(50)     NOT NULL COMMENT '联系人姓名',
    `contact_phone`     VARCHAR(20)     NOT NULL COMMENT '联系电话',
    `apply_reason`      VARCHAR(500)    COMMENT '申请理由',
    `status`            TINYINT         DEFAULT 0 COMMENT '0待审核 1通过 2拒绝',
    `audit_remark`      VARCHAR(500)    COMMENT '审核备注',
    `create_time`       DATETIME        DEFAULT CURRENT_TIMESTAMP,
    `audit_time`        DATETIME        COMMENT '审核时间',

    INDEX `idx_user_id`     (`user_id`),
    INDEX `idx_status`      (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='入驻申请表';

-- ==================== 商家消息表 ====================

CREATE TABLE IF NOT EXISTS `merchant_message` (
    `id`            BIGINT          PRIMARY KEY AUTO_INCREMENT,
    `shop_id`       BIGINT          NOT NULL COMMENT '所属店铺ID',
    `title`         VARCHAR(200)    NOT NULL COMMENT '消息标题',
    `content`       TEXT            COMMENT '消息内容',
    `type`          TINYINT         DEFAULT 1 COMMENT '1系统通知 2订单提醒 3审核通知',
    `is_read`       TINYINT         DEFAULT 0 COMMENT '0未读 1已读',
    `create_time`   DATETIME        DEFAULT CURRENT_TIMESTAMP,

    INDEX `idx_shop_id`      (`shop_id`),
    INDEX `idx_is_read`      (`is_read`),
    INDEX `idx_create_time`  (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商家消息表';
