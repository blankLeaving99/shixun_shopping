-- ============================================================
-- 多商家字段补丁：为现有业务表添加 shop_id 字段
-- 说明：shop_id 默认值为 0，兼容单商家历史数据
-- 技术栈：Spring Boot 3 + Vue 3 + MySQL 8.0+
-- ============================================================

USE `shixun_mall`;

-- ==================== 商品模块 ====================

ALTER TABLE `spu`   ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;
ALTER TABLE `sku`   ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;

-- ==================== 订单模块 ====================

ALTER TABLE `order`       ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;
ALTER TABLE `order_item`  ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;

-- ==================== 营销模块 ====================

ALTER TABLE `coupon`      ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID 0为平台券' AFTER `id`;

-- ==================== 运费模块 ====================

ALTER TABLE `shipping_template` ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;

-- ==================== 秒杀模块 ====================

ALTER TABLE `seckill_session`   ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID 0为平台活动' AFTER `id`;
ALTER TABLE `seckill_product`   ADD COLUMN IF NOT EXISTS `shop_id` BIGINT DEFAULT 0 COMMENT '所属店铺ID' AFTER `id`;

-- ==================== 添加索引 ====================

CREATE INDEX IF NOT EXISTS `idx_spu_shop`       ON `spu`              (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_sku_shop`       ON `sku`              (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_order_shop`     ON `order`            (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_order_item_shop` ON `order_item`      (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_coupon_shop`    ON `coupon`           (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_shipping_template_shop` ON `shipping_template` (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_seckill_session_shop`   ON `seckill_session`   (`shop_id`);
CREATE INDEX IF NOT EXISTS `idx_seckill_product_shop`   ON `seckill_product`   (`shop_id`);
