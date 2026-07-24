-- ============================================================
-- 多商家测试种子数据：3个正常店铺 + 1个待审核店铺 + 角色权限
-- 技术栈：Spring Boot 3 + Vue 3 + MySQL 8.0+
-- ============================================================

USE `shixun_mall`;

-- ==================== 商家角色 ====================

INSERT INTO `sys_role` (`id`, `name`, `code`, `remark`, `status`) VALUES
(10, '商家管理员',  'MERCHANT_ADMIN',  '商家后台全部权限', 1),
(11, '商家运营',    'MERCHANT_OPERATOR', '商品、订单、营销管理', 1),
(12, '商家客服',    'MERCHANT_CS',     '仅查看订单和回复消息', 1);

-- ==================== 商家权限 ====================

INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
-- 商家中心目录
(1000, 0,   '商家中心',     'merchant',           1, 1, 1),

-- 店铺管理
(1010, 1000, '店铺管理',    'merchant:shop',      2, 1, 1),
(1011, 1010, '店铺信息',    'merchant:shop:info', 3, 1, 1),
(1012, 1010, '店铺装修',    'merchant:shop:deco', 3, 2, 1),

-- 商品管理
(1020, 1000, '商品管理',     'merchant:product',   2, 2, 1),
(1021, 1020, '商品列表',     'merchant:product:list',   3, 1, 1),
(1022, 1020, '发布商品',     'merchant:product:add',    3, 2, 1),
(1023, 1020, '编辑商品',     'merchant:product:edit',   3, 3, 1),
(1024, 1020, '删除商品',     'merchant:product:delete', 3, 4, 1),

-- 订单管理
(1030, 1000, '订单管理',     'merchant:order',     2, 3, 1),
(1031, 1030, '订单列表',     'merchant:order:list',    3, 1, 1),
(1032, 1030, '订单详情',     'merchant:order:detail',  3, 2, 1),
(1033, 1030, '发货',         'merchant:order:ship',    3, 3, 1),

-- 营销管理
(1040, 1000, '营销管理',     'merchant:marketing', 2, 4, 1),
(1041, 1040, '优惠券管理',   'merchant:coupon',    3, 1, 1),
(1042, 1040, '秒杀活动',     'merchant:seckill',   3, 2, 1),

-- 财务管理
(1050, 1000, '财务管理',     'merchant:finance',   2, 5, 1),
(1051, 1050, '交易流水',     'merchant:finance:trade',    3, 1, 1),
(1052, 1050, '结算账单',     'merchant:finance:settle',   3, 2, 1),

-- 消息中心
(1060, 1000, '消息中心',     'merchant:message',   2, 6, 1),
(1061, 1060, '消息列表',     'merchant:message:list',    3, 1, 1);

-- ==================== 角色-权限关联 ====================

-- 商家管理员：全部商家权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(10, 1000), (10, 1010), (10, 1011), (10, 1012),
(10, 1020), (10, 1021), (10, 1022), (10, 1023), (10, 1024),
(10, 1030), (10, 1031), (10, 1032), (10, 1033),
(10, 1040), (10, 1041), (10, 1042),
(10, 1050), (10, 1051), (10, 1052),
(10, 1060), (10, 1061);

-- 商家运营：商品 + 订单 + 营销
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(11, 1000), (11, 1020), (11, 1021), (11, 1022), (11, 1023), (11, 1024),
(11, 1030), (11, 1031), (11, 1032), (11, 1033),
(11, 1040), (11, 1041), (11, 1042),
(11, 1060), (11, 1061);

-- 商家客服：仅订单查看 + 消息
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(12, 1000), (12, 1030), (12, 1031), (12, 1032),
(12, 1060), (12, 1061);

-- ==================== 测试店铺 ====================

INSERT INTO `shop` (`id`, `user_id`, `shop_name`, `shop_logo`, `shop_desc`, `contact_name`, `contact_phone`, `business_license`, `province`, `city`, `district`, `detail_address`, `status`, `commission_rate`, `score`, `sales_count`) VALUES
(1, 2, '华为官方旗舰店',
 'https://via.placeholder.com/200x200/333/fff?text=Huawei',
 '华为终端官方授权店铺，正品保障',
 '张经理', '13800001111',
 'https://via.placeholder.com/400x300/ddd/333?text=License+Huawei',
 '广东省', '深圳市', '龙岗区', '华为总部基地',
 1, 5.00, 4.9, 12580),

(2, 3, '小米之家',
 'https://via.placeholder.com/200x200/FF6700/fff?text=Xiaomi',
 '小米官方直营，高性价比好物',
 '李经理', '13800002222',
 'https://via.placeholder.com/400x300/ddd/333?text=License+Xiaomi',
 '北京市', '北京市', '海淀区', '小米科技园',
 1, 5.00, 4.8, 8920),

(3, 4, 'Apple授权专营店',
 'https://via.placeholder.com/200x200/007AFF/fff?text=Apple',
 'Apple产品授权经销商，全国联保',
 '王经理', '13800003333',
 'https://via.placeholder.com/400x300/ddd/333?text=License+Apple',
 '上海市', '上海市', '浦东新区', '陆家嘴金融中心',
 1, 4.50, 4.7, 15600),

(4, 5, '联想智选专卖店',
 'https://via.placeholder.com/200x200/E2231A/fff?text=Lenovo',
 '联想全品类产品专卖，企业采购优惠',
 '赵经理', '13800004444',
 'https://via.placeholder.com/400x300/ddd/333?text=License+Lenovo',
 '北京市', '北京市', '昌平区', '联想总部',
 0, 5.00, 5.0, 0);

-- ==================== 待审核入驻申请 ====================

INSERT INTO `shop_apply` (`user_id`, `shop_name`, `business_license`, `contact_name`, `contact_phone`, `apply_reason`, `status`) VALUES
(5, '联想智选专卖店',
 'https://via.placeholder.com/400x300/ddd/333?text=License+Lenovo',
 '赵经理', '13800004444',
 '联想授权经销商，希望入驻平台销售电脑及外设产品',
 0);

-- ==================== 现有SPU分配店铺 ====================

UPDATE `spu` SET `shop_id` = 1 WHERE `id` IN (1);
UPDATE `spu` SET `shop_id` = 2 WHERE `id` IN (2);
UPDATE `spu` SET `shop_id` = 3 WHERE `id` IN (3);
UPDATE `spu` SET `shop_id` = 4 WHERE `id` IN (4);
UPDATE `spu` SET `shop_id` = 3 WHERE `id` IN (5);
UPDATE `spu` SET `shop_id` = 0 WHERE `id` IN (6);

-- ==================== 现有SKU分配店铺 ====================

UPDATE `sku` SET `shop_id` = 1 WHERE `id` IN (1, 2, 3);
UPDATE `sku` SET `shop_id` = 2 WHERE `id` IN (4, 5, 6);
UPDATE `sku` SET `shop_id` = 3 WHERE `id` IN (7, 8, 9, 12, 13);
UPDATE `sku` SET `shop_id` = 4 WHERE `id` IN (10, 11);
UPDATE `sku` SET `shop_id` = 0 WHERE `id` IN (14, 15);

-- ==================== 商家消息测试数据 ====================

INSERT INTO `merchant_message` (`shop_id`, `title`, `content`, `type`, `is_read`) VALUES
(1, '店铺审核通过', '恭喜您的店铺"华为官方旗舰店"已通过审核，可以开始发布商品了。', 3, 1),
(1, '新订单提醒', '您有1笔新订单，请及时处理发货。订单号：2025070112000001', 2, 0),
(2, '店铺审核通过', '恭喜您的店铺"小米之家"已通过审核，可以开始发布商品了。', 3, 1),
(3, '店铺审核通过', '恭喜您的店铺"Apple授权专营店"已通过审核，可以开始发布商品了。', 3, 1),
(3, '系统公告：平台佣金调整通知', '尊敬的商家，自下月起平台佣金比例将进行调整，详见公告。', 1, 0);
