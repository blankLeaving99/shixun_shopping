-- ================================================
-- 商城系统数据库初始化脚本
-- 技术栈：MySQL 8.0+
-- ================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `shixun_mall` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `shixun_mall`;

-- ==================== 用户模块 ====================

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) UNIQUE COMMENT '用户名',
    `password` VARCHAR(100) COMMENT 'BCrypt加密',
    `phone` VARCHAR(20) UNIQUE COMMENT '手机号',
    `email` VARCHAR(100),
    `nickname` VARCHAR(50) COMMENT '昵称',
    `avatar` VARCHAR(500) COMMENT '头像URL',
    `gender` TINYINT DEFAULT 0 COMMENT '0未知 1男 2女',
    `birthday` DATE,
    `status` TINYINT DEFAULT 1 COMMENT '0禁用 1正常',
    `level` TINYINT DEFAULT 1 COMMENT '会员等级',
    `points` INT DEFAULT 0 COMMENT '积分',
    `password_update_time` DATETIME COMMENT '密码最后修改时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_phone` (`phone`),
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 收货地址表
CREATE TABLE IF NOT EXISTS `user_address` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `receiver_name` VARCHAR(50) NOT NULL,
    `receiver_phone` VARCHAR(20) NOT NULL,
    `province` VARCHAR(50),
    `city` VARCHAR(50),
    `district` VARCHAR(50),
    `detail_address` VARCHAR(200) NOT NULL,
    `is_default` TINYINT DEFAULT 0,
    `tag` VARCHAR(20) COMMENT '标签：家/公司/学校',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收货地址表';

-- ==================== 商品模块 ====================

-- 商品分类表
CREATE TABLE IF NOT EXISTS `category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `parent_id` BIGINT DEFAULT 0,
    `name` VARCHAR(50) NOT NULL,
    `level` TINYINT COMMENT '1/2/3级',
    `icon` VARCHAR(500),
    `sort` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 品牌表
CREATE TABLE IF NOT EXISTS `brand` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `logo` VARCHAR(500),
    `first_letter` CHAR(1),
    `sort` INT DEFAULT 0,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌表';

-- SPU表（标准产品单元）
CREATE TABLE IF NOT EXISTS `spu` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `spu_name` VARCHAR(200) NOT NULL,
    `sub_title` VARCHAR(300),
    `category_id` BIGINT NOT NULL,
    `brand_id` BIGINT,
    `main_images` JSON COMMENT '主图列表',
    `video_url` VARCHAR(500),
    `detail_html` LONGTEXT COMMENT '详情富文本',
    `params` JSON COMMENT '规格参数',
    `price_min` DECIMAL(10,2) COMMENT '最低价(冗余)',
    `price_max` DECIMAL(10,2),
    `total_sales` INT DEFAULT 0,
    `status` TINYINT DEFAULT 0 COMMENT '0草稿 1待审 2上架 3下架',
    `is_new` TINYINT DEFAULT 0,
    `is_recommend` TINYINT DEFAULT 0,
    `sort` INT DEFAULT 0,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_category` (`category_id`),
    INDEX `idx_brand` (`brand_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SPU表';

-- SKU表（最小库存单位）
CREATE TABLE IF NOT EXISTS `sku` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `spu_id` BIGINT NOT NULL,
    `sku_name` VARCHAR(200),
    `sku_code` VARCHAR(50) UNIQUE,
    `specs` JSON COMMENT '{"颜色":"红","内存":"128G"}',
    `price` DECIMAL(10,2) NOT NULL,
    `original_price` DECIMAL(10,2),
    `cost_price` DECIMAL(10,2),
    `stock` INT DEFAULT 0,
    `locked_stock` INT DEFAULT 0,
    `sales` INT DEFAULT 0,
    `image` VARCHAR(500),
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_spu` (`spu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='SKU表';

-- ==================== 订单模块 ====================

-- 订单表
CREATE TABLE IF NOT EXISTS `order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_no` VARCHAR(64) UNIQUE NOT NULL COMMENT '订单号',
    `user_id` BIGINT NOT NULL,
    `status` TINYINT DEFAULT 0 COMMENT '0待付款 1待发货 2待收货 3已完成 4已取消 5退款中',
    `total_amount` DECIMAL(10,2) COMMENT '商品总额',
    `freight_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '运费',
    `discount_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '优惠金额',
    `points_deduct` DECIMAL(10,2) DEFAULT 0 COMMENT '积分抵扣',
    `pay_amount` DECIMAL(10,2) NOT NULL COMMENT '实付金额',
    `pay_type` TINYINT COMMENT '1微信 2支付宝 3余额',
    `pay_time` DATETIME,
    `receiver_name` VARCHAR(50),
    `receiver_phone` VARCHAR(20),
    `receiver_address` VARCHAR(300),
    `remark` VARCHAR(200) COMMENT '用户备注',
    `admin_remark` VARCHAR(200) COMMENT '后台备注',
    `coupon_id` BIGINT COMMENT '使用的优惠券',
    `delivery_time` DATETIME COMMENT '发货时间',
    `receive_time` DATETIME COMMENT '收货时间',
    `expire_time` DATETIME COMMENT '支付截止时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted` TINYINT DEFAULT 0,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单商品项表
CREATE TABLE IF NOT EXISTS `order_item` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_id` BIGINT NOT NULL,
    `order_no` VARCHAR(64),
    `spu_id` BIGINT,
    `sku_id` BIGINT NOT NULL,
    `sku_name` VARCHAR(200),
    `sku_image` VARCHAR(500),
    `sku_specs` JSON,
    `price` DECIMAL(10,2) COMMENT '成交单价',
    `quantity` INT NOT NULL,
    `total_price` DECIMAL(10,2),
    INDEX `idx_order` (`order_id`),
    INDEX `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单商品项表';

-- ==================== 营销模块 ====================

-- 优惠券表
CREATE TABLE IF NOT EXISTS `coupon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `type` TINYINT COMMENT '1满减 2折扣 3无门槛',
    `discount_value` DECIMAL(10,2),
    `min_amount` DECIMAL(10,2) DEFAULT 0,
    `scope` TINYINT DEFAULT 1 COMMENT '1全场 2分类 3商品',
    `scope_ids` JSON,
    `total_count` INT,
    `remain_count` INT,
    `per_limit` INT DEFAULT 1,
    `start_time` DATETIME,
    `end_time` DATETIME,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='优惠券表';

-- 用户优惠券表
CREATE TABLE IF NOT EXISTS `user_coupon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT,
    `coupon_id` BIGINT,
    `status` TINYINT COMMENT '0未使用 1已使用 2已过期',
    `order_id` BIGINT COMMENT '使用订单',
    `receive_time` DATETIME,
    `use_time` DATETIME,
    `expire_time` DATETIME,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_coupon` (`coupon_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户优惠券表';

-- ==================== 系统管理 ====================

-- 管理员表
CREATE TABLE IF NOT EXISTS `sys_admin` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(50) UNIQUE NOT NULL,
    `password` VARCHAR(100) NOT NULL,
    `real_name` VARCHAR(50),
    `avatar` VARCHAR(500),
    `phone` VARCHAR(20),
    `email` VARCHAR(100),
    `dept_id` BIGINT,
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员表';

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(50) NOT NULL,
    `code` VARCHAR(50) UNIQUE,
    `remark` VARCHAR(200),
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 权限表
CREATE TABLE IF NOT EXISTS `sys_permission` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `parent_id` BIGINT DEFAULT 0,
    `name` VARCHAR(50) NOT NULL,
    `code` VARCHAR(100) COMMENT '如 product:add',
    `type` TINYINT COMMENT '1目录 2菜单 3按钮',
    `path` VARCHAR(200),
    `component` VARCHAR(200),
    `icon` VARCHAR(50),
    `sort` INT DEFAULT 0,
    `visible` TINYINT DEFAULT 1,
    `status` TINYINT DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 管理员角色关联表
CREATE TABLE IF NOT EXISTS `sys_admin_role` (
    `admin_id` BIGINT,
    `role_id` BIGINT,
    PRIMARY KEY (`admin_id`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员角色关联表';

-- 角色权限关联表
CREATE TABLE IF NOT EXISTS `sys_role_permission` (
    `role_id` BIGINT,
    `permission_id` BIGINT,
    PRIMARY KEY (`role_id`, `permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS `sys_operation_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `admin_id` BIGINT,
    `username` VARCHAR(50),
    `module` VARCHAR(50) COMMENT '操作模块',
    `operation` VARCHAR(50) COMMENT '操作类型',
    `method` VARCHAR(200),
    `params` TEXT,
    `result` TEXT,
    `ip` VARCHAR(50),
    `duration` BIGINT COMMENT '耗时ms',
    `status` TINYINT,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_admin_id` (`admin_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ==================== 签到模块 ====================

-- 签到记录表
CREATE TABLE IF NOT EXISTS `sign_in_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `continuous_days` INT DEFAULT 1 COMMENT '连续签到天数',
    `points` INT DEFAULT 0 COMMENT '获得积分',
    `source` VARCHAR(50) DEFAULT 'daily_sign' COMMENT '签到来源',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='签到记录表';

-- ==================== 消息模块 ====================

-- 用户消息表
CREATE TABLE IF NOT EXISTS `user_message` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `title` VARCHAR(200) NOT NULL,
    `content` TEXT,
    `type` TINYINT DEFAULT 1 COMMENT '1订单 2活动 3系统',
    `is_read` TINYINT DEFAULT 0 COMMENT '0未读 1已读',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_user` (`user_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户消息表';

-- ==================== 运费模块 ====================

-- 运费模板表
CREATE TABLE IF NOT EXISTS `shipping_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `charge_type` TINYINT DEFAULT 1 COMMENT '1按件 2按重量 3按体积',
    `first_fee` DECIMAL(10,2) DEFAULT 0 COMMENT '首件/首重/首体积费用',
    `first_count` INT DEFAULT 1 COMMENT '首件/首重(g)/首体积(cm³)',
    `add_fee` DECIMAL(10,2) DEFAULT 0 COMMENT '续件/续重/续体积费用',
    `add_count` INT DEFAULT 1 COMMENT '续件/续重(g)/续体积(cm³)',
    `free_amount` DECIMAL(10,2) DEFAULT 0 COMMENT '满额免邮',
    `status` TINYINT DEFAULT 1,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费模板表';

-- 运费地区配置表
CREATE TABLE IF NOT EXISTS `shipping_region` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `template_id` BIGINT NOT NULL,
    `region_type` TINYINT DEFAULT 1 COMMENT '1包邮 2不配送 3加价',
    `regions` JSON COMMENT '省市区编码列表',
    `extra_fee` DECIMAL(10,2) DEFAULT 0 COMMENT '加价金额(仅region_type=3时生效)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_template` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='运费地区配置表';
