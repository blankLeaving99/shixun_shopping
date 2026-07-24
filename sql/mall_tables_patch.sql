-- ============================================================
-- 补充建表脚本：pay_order, refund_order, shipping_info, cart_item
-- ============================================================

-- 购物车表
CREATE TABLE IF NOT EXISTS `cart_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `sku_id` BIGINT NOT NULL COMMENT 'SKU ID',
    `count` INT DEFAULT 1 COMMENT '数量',
    `selected` TINYINT DEFAULT 1 COMMENT '是否选中 0否 1是',
    `invalid` TINYINT DEFAULT 0 COMMENT '是否失效 0否 1是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_sku` (`sku_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购物车表';

-- 支付单表
CREATE TABLE IF NOT EXISTS `pay_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `pay_order_no` VARCHAR(64) NOT NULL COMMENT '支付单号',
    `order_id` BIGINT NOT NULL COMMENT '关联订单ID',
    `user_id` BIGINT NOT NULL,
    `pay_channel` VARCHAR(20) COMMENT 'wechat/alipay/balance',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `pay_status` TINYINT DEFAULT 0 COMMENT '0待支付 1已支付 2已退款 3已关闭',
    `transaction_id` VARCHAR(64) COMMENT '第三方交易号',
    `pay_time` DATETIME COMMENT '支付时间',
    `expire_time` DATETIME COMMENT '过期时间',
    `notify_url` VARCHAR(200) COMMENT '回调地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE INDEX `uk_pay_no` (`pay_order_no`),
    INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付单表';

-- 退款单表
CREATE TABLE IF NOT EXISTS `refund_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `refund_no` VARCHAR(64) NOT NULL COMMENT '退款单号',
    `pay_order_no` VARCHAR(64) NOT NULL COMMENT '支付单号',
    `order_id` BIGINT NOT NULL,
    `refund_amount` DECIMAL(10,2) NOT NULL COMMENT '退款金额',
    `reason` VARCHAR(200) COMMENT '退款原因',
    `status` TINYINT DEFAULT 0 COMMENT '0处理中 1成功 2失败',
    `refund_time` DATETIME COMMENT '退款时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE INDEX `uk_refund_no` (`refund_no`),
    INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='退款单表';

-- 物流信息表
CREATE TABLE IF NOT EXISTS `shipping_info` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64) NOT NULL,
    `tracking_company` VARCHAR(50) COMMENT '快递公司',
    `tracking_no` VARCHAR(50) COMMENT '快递单号',
    `status` TINYINT DEFAULT 0 COMMENT '0已发货 1运输中 2已签收',
    `ship_time` DATETIME COMMENT '发货时间',
    `receive_time` DATETIME COMMENT '签收时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_order` (`order_id`),
    INDEX `idx_tracking` (`tracking_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流信息表';

-- ============================================================
-- 补充字段：article SEO / brand description / user_address update_time / sys_admin login tracking
-- ============================================================

-- article 表增加 SEO 字段
ALTER TABLE `article` ADD COLUMN IF NOT EXISTS `keywords` VARCHAR(200) COMMENT 'SEO关键词' AFTER `content`;
ALTER TABLE `article` ADD COLUMN IF NOT EXISTS `seo_description` VARCHAR(300) COMMENT 'SEO描述' AFTER `keywords`;

-- brand 表增加品牌故事字段
ALTER TABLE `brand` ADD COLUMN IF NOT EXISTS `description` TEXT COMMENT '品牌故事' AFTER `first_letter`;

-- user_address 表增加 update_time
ALTER TABLE `user_address` ADD COLUMN IF NOT EXISTS `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- sys_admin 表增加登录追踪字段
ALTER TABLE `sys_admin` ADD COLUMN IF NOT EXISTS `last_login_time` DATETIME COMMENT '最后登录时间';
ALTER TABLE `sys_admin` ADD COLUMN IF NOT EXISTS `last_login_ip` VARCHAR(50) COMMENT '最后登录IP';
ALTER TABLE `sys_admin` ADD COLUMN IF NOT EXISTS `pwd_update_time` DATETIME COMMENT '密码修改时间';

-- after_sale 表增加快递公司字段
ALTER TABLE `after_sale` ADD COLUMN IF NOT EXISTS `tracking_company` VARCHAR(50) COMMENT '快递公司' AFTER `tracking_no`;

-- order_operation 表增加操作者类型和ID
ALTER TABLE `order_operation` ADD COLUMN IF NOT EXISTS `operator_type` TINYINT COMMENT '1用户 2管理员 3系统' AFTER `operator`;
ALTER TABLE `order_operation` ADD COLUMN IF NOT EXISTS `operator_id` BIGINT COMMENT '操作者ID' AFTER `operator_type`;
