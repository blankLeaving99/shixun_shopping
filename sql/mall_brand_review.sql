-- 品牌分类关联表（替代之前的简单关联）
DROP TABLE IF EXISTS `brand_category`;
CREATE TABLE `brand_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `brand_id` BIGINT NOT NULL COMMENT '品牌ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    UNIQUE KEY `uk_brand_category` (`brand_id`, `category_id`),
    INDEX `idx_brand` (`brand_id`),
    INDEX `idx_category` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='品牌-分类关联表';

-- 初始关联数据
INSERT INTO `brand_category` (`brand_id`, `category_id`) VALUES
(1, 101), (1, 102), (1, 103),  -- 华为关联手机、平板、智能穿戴
(2, 101), (2, 102),             -- 小米关联手机、平板
(3, 101), (3, 102),             -- 苹果关联手机、平板
(4, 101),                        -- 三星关联手机
(5, 201), (5, 202), (5, 203),  -- 联想关联笔记本、台式机、配件
(6, 201), (6, 202);             -- 戴尔关联笔记本、台式机

-- 评价审核字段
ALTER TABLE `review` ADD COLUMN `audit_status` TINYINT DEFAULT 0 COMMENT '审核状态：0待审核 1通过 2拒绝' AFTER `status`;
ALTER TABLE `review` ADD COLUMN `audit_remark` VARCHAR(255) COMMENT '审核备注' AFTER `audit_status`;
ALTER TABLE `review` ADD COLUMN `audit_time` DATETIME COMMENT '审核时间' AFTER `audit_remark`;
ALTER TABLE `review` ADD COLUMN `auditor_id` BIGINT COMMENT '审核人ID' AFTER `audit_time`;

-- 将现有评价设为已通过
UPDATE `review` SET `audit_status` = 1 WHERE `audit_status` = 0;
