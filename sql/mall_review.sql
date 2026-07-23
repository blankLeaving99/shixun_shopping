-- 评价表
CREATE TABLE IF NOT EXISTS `review` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `spu_id` BIGINT NOT NULL,
    `sku_id` BIGINT NOT NULL,
    `order_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64),
    `rating` TINYINT NOT NULL COMMENT '1-5星',
    `content` VARCHAR(500) COMMENT '评价内容',
    `images` JSON COMMENT '评价图片',
    `is_anonymous` TINYINT DEFAULT 0 COMMENT '是否匿名',
    `reply` VARCHAR(500) COMMENT '商家回复',
    `reply_time` DATETIME,
    `append_content` VARCHAR(500) COMMENT '追评内容',
    `append_time` DATETIME,
    `status` TINYINT DEFAULT 1 COMMENT '0隐藏 1显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_spu` (`spu_id`),
    INDEX `idx_user` (`user_id`),
    INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评价表';
