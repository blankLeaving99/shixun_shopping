-- 分类属性模板表
CREATE TABLE IF NOT EXISTS `category_attribute` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `category_id` BIGINT NOT NULL,
    `attr_name` VARCHAR(50) NOT NULL,
    `attr_values` JSON COMMENT '可选值列表',
    `sort` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类属性模板表';

-- 品牌分类关联表
CREATE TABLE IF NOT EXISTS `brand_category` (
    `brand_id` BIGINT NOT NULL,
    `category_id` BIGINT NOT NULL,
    PRIMARY KEY (`brand_id`, `category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌分类关联表';

-- 降价记录表（用于降价提醒）
CREATE TABLE IF NOT EXISTS `price_history` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `sku_id` BIGINT NOT NULL,
    `price` DECIMAL(10,2) NOT NULL,
    `record_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_sku` (`sku_id`),
    INDEX `idx_time` (`record_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='价格历史表';

-- 满减活动表
CREATE TABLE IF NOT EXISTS `full_reduction` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `scope` TINYINT DEFAULT 1 COMMENT '1全场 2分类',
    `scope_ids` JSON,
    `rules` JSON COMMENT '[{"full":200,"reduce":30},{"full":400,"reduce":60}]',
    `start_time` DATETIME,
    `end_time` DATETIME,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='满减活动表';

-- 订单操作记录表
CREATE TABLE IF NOT EXISTS `order_operation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64),
    `operator` VARCHAR(50),
    `operation` VARCHAR(50),
    `remark` VARCHAR(200),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单操作记录表';
