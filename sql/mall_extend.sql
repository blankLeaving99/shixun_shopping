-- 登录日志表
CREATE TABLE IF NOT EXISTS `sys_login_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT,
    `username` VARCHAR(50),
    `login_type` TINYINT COMMENT '1后台管理员 2前台用户',
    `ip` VARCHAR(50),
    `device` VARCHAR(200),
    `browser` VARCHAR(100),
    `os` VARCHAR(100),
    `status` TINYINT COMMENT '0失败 1成功',
    `message` VARCHAR(200),
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 部门表
CREATE TABLE IF NOT EXISTS `sys_dept` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `parent_id` BIGINT DEFAULT 0,
    `name` VARCHAR(50) NOT NULL,
    `leader` VARCHAR(50),
    `phone` VARCHAR(20),
    `email` VARCHAR(100),
    `sort` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='部门表';

-- 敏感词表
CREATE TABLE IF NOT EXISTS `sensitive_word` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `word` VARCHAR(50) NOT NULL,
    `level` TINYINT DEFAULT 1 COMMENT '1低 2中 3高',
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词表';

-- 公告表
CREATE TABLE IF NOT EXISTS `notice` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `title` VARCHAR(100) NOT NULL,
    `content` TEXT,
    `type` TINYINT COMMENT '1滚动公告 2弹窗公告',
    `status` TINYINT DEFAULT 1,
    `start_time` DATETIME,
    `end_time` DATETIME,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 运费模板表
CREATE TABLE IF NOT EXISTS `shipping_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `charge_type` TINYINT COMMENT '1按件 2按重量',
    `first_fee` DECIMAL(10,2) COMMENT '首费',
    `first_count` INT DEFAULT 1 COMMENT '首件数/首重(g)',
    `add_fee` DECIMAL(10,2) COMMENT '续费',
    `add_count` INT DEFAULT 1 COMMENT '续件数/续重(g)',
    `free_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '满额包邮金额',
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';
