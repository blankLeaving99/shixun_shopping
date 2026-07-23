-- ================================================
-- 商城系统初始数据
-- ================================================

USE `shixun_mall`;

-- ==================== 系统管理初始数据 ====================

-- 初始管理员 (密码: admin123)
INSERT INTO `sys_admin` (`username`, `password`, `real_name`, `status`)
VALUES ('admin', '$2a$10$h8jxmWI37Db/o.JinIHmOOqSe.qQgCGSDyi80n5D4fuXRfBA1d9Um', '超级管理员', 1);

-- 初始角色
INSERT INTO `sys_role` (`name`, `code`, `remark`, `status`) VALUES
('超级管理员', 'SUPER_ADMIN', '拥有所有权限', 1),
('运营人员', 'OPERATOR', '运营相关权限', 1),
('客服人员', 'CUSTOMER_SERVICE', '客服相关权限', 1);

-- 管理员角色关联
INSERT INTO `sys_admin_role` (`admin_id`, `role_id`) VALUES (1, 1);

-- ==================== 商品分类初始数据 ====================

-- 一级分类
INSERT INTO `category` (`id`, `parent_id`, `name`, `level`, `sort`, `status`) VALUES
(1, 0, '手机数码', 1, 1, 1),
(2, 0, '电脑办公', 1, 2, 1),
(3, 0, '家用电器', 1, 3, 1),
(4, 0, '服饰鞋包', 1, 4, 1),
(5, 0, '食品饮料', 1, 5, 1);

-- 二级分类
INSERT INTO `category` (`id`, `parent_id`, `name`, `level`, `sort`, `status`) VALUES
(101, 1, '手机', 2, 1, 1),
(102, 1, '平板电脑', 2, 2, 1),
(103, 1, '智能穿戴', 2, 3, 1),
(201, 2, '笔记本电脑', 2, 1, 1),
(202, 2, '台式机', 2, 2, 1),
(203, 2, '电脑配件', 2, 3, 1),
(301, 3, '冰箱', 2, 1, 1),
(302, 3, '洗衣机', 2, 2, 1),
(303, 3, '空调', 2, 3, 1);

-- 三级分类
INSERT INTO `category` (`id`, `parent_id`, `name`, `level`, `sort`, `status`) VALUES
(1001, 101, '全面屏手机', 3, 1, 1),
(1002, 101, '游戏手机', 3, 2, 1),
(1003, 101, '折叠屏手机', 3, 3, 1),
(2001, 201, '轻薄本', 3, 1, 1),
(2002, 201, '游戏本', 3, 2, 1),
(2003, 201, '商务本', 3, 3, 1);

-- ==================== 品牌初始数据 ====================

INSERT INTO `brand` (`name`, `logo`, `first_letter`, `sort`, `status`) VALUES
('华为', '/brand/huawei.png', 'H', 1, 1),
('小米', '/brand/xiaomi.png', 'X', 2, 1),
('苹果', '/brand/apple.png', 'P', 3, 1),
('三星', '/brand/samsung.png', 'S', 4, 1),
('联想', '/brand/lenovo.png', 'L', 5, 1),
('戴尔', '/brand/dell.png', 'D', 6, 1);

-- ==================== 权限初始数据 ====================

-- 目录权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`) VALUES
(1, 0, '商品管理', 'product', 1, '/product', 'ShoppingCart', 1),
(2, 0, '订单管理', 'order', 1, '/order', 'Document', 2),
(3, 0, '用户管理', 'user', 1, '/user', 'User', 3),
(4, 0, '营销管理', 'marketing', 1, '/marketing', 'Present', 4),
(5, 0, '内容管理', 'content', 1, '/content', 'Notebook', 5),
(6, 0, '系统管理', 'system', 1, '/system', 'Setting', 6);

-- 菜单权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `sort`) VALUES
(101, 1, '商品列表', 'product:list', 2, '/product/list', 'product/list', 1),
(102, 1, '商品发布', 'product:add', 2, '/product/edit', 'product/edit', 2),
(103, 1, '分类管理', 'category:list', 2, '/product/category', 'product/category', 3),
(104, 1, '品牌管理', 'brand:list', 2, '/product/brand', 'product/brand', 4),
(201, 2, '订单列表', 'order:list', 2, '/order/list', 'order/list', 1),
(202, 2, '订单详情', 'order:detail', 2, '/order/detail', 'order/detail', 2),
(301, 3, '用户列表', 'user:list', 2, '/user/list', 'user/list', 1),
(401, 4, '优惠券管理', 'coupon:list', 2, '/marketing/coupon', 'marketing/coupon', 1),
(501, 5, '轮播图管理', 'banner:list', 2, '/content/banner', 'content/banner', 1),
(601, 6, '管理员管理', 'admin:list', 2, '/system/admin', 'system/admin', 1),
(602, 6, '角色管理', 'role:list', 2, '/system/role', 'system/role', 2),
(603, 6, '菜单管理', 'menu:list', 2, '/system/menu', 'system/menu', 3);

-- 按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `sort`) VALUES
(1001, 101, '新增商品', 'product:add', 3, 1),
(1002, 101, '编辑商品', 'product:edit', 3, 2),
(1003, 101, '删除商品', 'product:delete', 3, 3),
(2001, 201, '订单发货', 'order:deliver', 3, 1),
(2002, 201, '修改价格', 'order:price', 3, 2),
(2003, 201, '关闭订单', 'order:close', 3, 3);

-- 超级管理员拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `sys_permission`;
