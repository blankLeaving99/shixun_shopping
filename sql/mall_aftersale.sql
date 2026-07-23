-- 售后工单表
CREATE TABLE IF NOT EXISTS `after_sale` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `after_sale_no` VARCHAR(64) UNIQUE NOT NULL COMMENT '售后单号',
    `order_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64) NOT NULL,
    `user_id` BIGINT NOT NULL,
    `type` TINYINT COMMENT '1仅退款 2退货退款',
    `reason` VARCHAR(200) COMMENT '售后原因',
    `description` VARCHAR(500) COMMENT '问题描述',
    `images` JSON COMMENT '凭证图片',
    `refund_amount` DECIMAL(10,2) COMMENT '退款金额',
    `status` TINYINT DEFAULT 0 COMMENT '0待审核 1审核通过 2审核拒绝 3用户寄回 4商家确认 5已完成 6已取消',
    `admin_remark` VARCHAR(200),
    `tracking_no` VARCHAR(50) COMMENT '退货快递单号',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_order` (`order_id`),
    INDEX `idx_user` (`user_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后工单表';
