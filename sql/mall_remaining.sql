-- 实名认证表
CREATE TABLE IF NOT EXISTS `user_realname` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `real_name` VARCHAR(50) NOT NULL,
    `id_card` VARCHAR(20) NOT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0待审核 1通过 2拒绝',
    `reject_reason` VARCHAR(200),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实名认证表';

-- 账户注销表
CREATE TABLE IF NOT EXISTS `user_cancel` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0冷静期 1已注销',
    `cancel_time` DATETIME,
    `expire_time` DATETIME COMMENT '冷静期截止时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户注销表';

-- 用户积分表
CREATE TABLE IF NOT EXISTS `user_points` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `points` INT DEFAULT 0,
    `total_earned` INT DEFAULT 0 COMMENT '累计获得',
    `total_used` INT DEFAULT 0 COMMENT '累计使用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户积分表';

-- 积分流水表
CREATE TABLE IF NOT EXISTS `points_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `type` TINYINT COMMENT '1获得 2使用',
    `points` INT NOT NULL,
    `source` VARCHAR(50) COMMENT '来源：order/review/register/admin',
    `source_id` BIGINT COMMENT '关联ID',
    `remark` VARCHAR(200),
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分流水表';

-- 拼团活动表
CREATE TABLE IF NOT EXISTS `group_buy` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `spu_id` BIGINT NOT NULL,
    `sku_id` BIGINT NOT NULL,
    `group_price` DECIMAL(10,2) NOT NULL COMMENT '拼团价',
    `group_count` INT DEFAULT 2 COMMENT '成团人数',
    `time_limit` INT DEFAULT 24 COMMENT '拼团时限(小时)',
    `max_groups` INT DEFAULT 0 COMMENT '最大团数(0无限)',
    `current_groups` INT DEFAULT 0 COMMENT '当前团数',
    `status` TINYINT DEFAULT 1,
    `start_time` DATETIME,
    `end_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团活动表';

-- 拼团订单表
CREATE TABLE IF NOT EXISTS `group_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `group_buy_id` BIGINT NOT NULL,
    `order_id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL,
    `group_no` VARCHAR(64) COMMENT '团编号',
    `is_leader` TINYINT DEFAULT 0 COMMENT '是否团长',
    `status` TINYINT DEFAULT 0 COMMENT '0拼团中 1已成团 2已失败',
    `expire_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_group_buy` (`group_buy_id`),
    INDEX `idx_group_no` (`group_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='拼团订单表';

-- 用户协议表
CREATE TABLE IF NOT EXISTS `agreement` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `type` TINYINT COMMENT '1用户协议 2隐私政策',
    `title` VARCHAR(100),
    `content` LONGTEXT,
    `version` VARCHAR(20),
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户协议表';
