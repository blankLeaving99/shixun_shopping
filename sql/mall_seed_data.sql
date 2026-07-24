-- ================================================
-- 商城系统测试商品数据
-- ================================================

USE `shixun_mall`;

-- ==================== 测试商品 (SPU) ====================

INSERT INTO `spu` (`id`, `spu_name`, `sub_title`, `category_id`, `brand_id`, `main_images`, `detail_html`, `params`, `price_min`, `price_max`, `total_sales`, `status`, `is_new`, `is_recommend`, `sort`) VALUES
(1, '华为 Mate 60 Pro', '卫星通信 超可靠玄武架构', 1001, 1,
 '["https://via.placeholder.com/400x400/333/fff?text=Mate60Pro"]',
 '<p>华为Mate 60 Pro 搭载麒麟芯片，支持卫星通话，超可靠玄武架构，昆仑玻璃面板。</p><ul><li>6.82英寸OLED屏幕</li><li>5000万像素超光变摄像头</li><li>5000mAh大电池</li><li>88W有线超级快充</li></ul>',
 '{"屏幕尺寸":"6.82英寸","处理器":"麒麟9000S","内存":"12GB","存储":"256GB","电池":"5000mAh","分辨率":"2720x1260"}',
 6999.00, 7999.00, 12580, 2, 1, 1, 1),

(2, '小米14 Ultra', '徕卡光学 徕卡Summilux镜头', 1001, 2,
 '["https://via.placeholder.com/400x400/FF6700/fff?text=Xiaomi14Ultra"]',
 '<p>小米14 Ultra，搭载骁龙8 Gen3处理器，徕卡专业光学镜头，一英寸大底传感器。</p><ul><li>6.73英寸2K LTPO屏</li><li>5000万像素徕卡四摄</li><li>5300mAh电池</li><li>90W有线+80W无线快充</li></ul>',
 '{"屏幕尺寸":"6.73英寸","处理器":"骁龙8 Gen3","内存":"16GB","存储":"512GB","电池":"5300mAh","分辨率":"3200x1440"}',
 5999.00, 6999.00, 8920, 2, 0, 1, 2),

(3, 'iPhone 15 Pro Max', '钛金属设计 A17 Pro芯片', 1001, 3,
 '["https://via.placeholder.com/400x400/007AFF/fff?text=iPhone15ProMax"]',
 '<p>iPhone 15 Pro Max，采用钛金属设计，搭载A17 Pro芯片，4800万像素主摄像头。</p><ul><li>6.7英寸Super Retina XDR屏</li><li>A17 Pro芯片</li><li>4800万像素主摄</li><li>USB-C接口</li></ul>',
 '{"屏幕尺寸":"6.7英寸","处理器":"A17 Pro","内存":"8GB","存储":"256GB","电池":"4441mAh","分辨率":"2796x1290"}',
 9999.00, 13999.00, 15600, 2, 0, 1, 3),

(4, '联想ThinkPad X1 Carbon', '14英寸轻薄商务本', 2001, 5,
 '["https://via.placeholder.com/400x400/333/fff?text=ThinkPadX1"]',
 '<p>ThinkPad X1 Carbon Gen 11，14英寸2.8K OLED屏，英特尔13代酷睿处理器，1.12kg超轻机身。</p><ul><li>14英寸2.8K OLED</li><li>Intel i7-1365U</li><li>16GB LPDDR5x</li><li>512GB SSD</li></ul>',
 '{"屏幕尺寸":"14英寸","处理器":"Intel i7-1365U","内存":"16GB","存储":"512GB SSD","重量":"1.12kg","分辨率":"2880x1800"}',
 9999.00, 12999.00, 3200, 2, 0, 0, 4),

(5, '戴尔XPS 15', '15.6英寸创作本', 2001, 6,
 '["https://via.placeholder.com/400x400/0076CE/fff?text=DellXPS15"]',
 '<p>Dell XPS 15 9530，15.6英寸3.5K OLED屏，第13代英特尔酷睿处理器，CNC铝合金机身。</p><ul><li>15.6英寸3.5K OLED</li><li>Intel i7-13700H</li><li>16GB DDR5</li><li>512GB SSD</li></ul>',
 '{"屏幕尺寸":"15.6英寸","处理器":"Intel i7-13700H","内存":"16GB","存储":"512GB SSD","重量":"1.86kg","分辨率":"3456x2160"}',
 8999.00, 11999.00, 2100, 2, 1, 0, 5),

(6, '海尔冰箱 BCD-510WDPF', '510升对开门冰箱', 301, NULL,
 '["https://via.placeholder.com/400x400/4CAF50/fff?text=HaierFridge"]',
 '<p>海尔510升对开门风冷无霜冰箱，一级能效，DEO净味，干湿分储。</p><ul><li>510升大容量</li><li>风冷无霜</li><li>一级能效</li><li>DEO净味杀菌</li></ul>',
 '{"容量":"510升","能效等级":"一级","制冷方式":"风冷无霜","尺寸":"908x1775x647mm","日耗电量":"0.98度"}',
 3299.00, 3999.00, 5600, 2, 0, 1, 6);

-- ==================== 测试SKU ====================

INSERT INTO `sku` (`id`, `spu_id`, `sku_name`, `sku_code`, `specs`, `price`, `original_price`, `stock`, `locked_stock`, `sales`, `image`, `status`) VALUES
-- 华为 Mate 60 Pro
(1, 1, '华为Mate60Pro 12+256GB 雅丹黑', 'HUAWEI-M60P-256-BK',
 '{"颜色":"雅丹黑","存储":"256GB"}', 6999.00, 7499.00, 500, 0, 8500, 'https://via.placeholder.com/200x200/333/fff?text=M60P-BK', 1),
(2, 1, '华为Mate60Pro 12+256GB 雅川青', 'HUAWEI-M60P-256-GN',
 '{"颜色":"雅川青","存储":"256GB"}', 6999.00, 7499.00, 300, 0, 4080, 'https://via.placeholder.com/200x200/4CAF50/fff?text=M60P-GN', 1),
(3, 1, '华为Mate60Pro 12+512GB 雅丹黑', 'HUAWEI-M60P-512-BK',
 '{"颜色":"雅丹黑","存储":"512GB"}', 7999.00, 8499.00, 200, 0, 0, 'https://via.placeholder.com/200x200/333/fff?text=M60P-512', 1),

-- 小米14 Ultra
(4, 2, '小米14Ultra 16+512GB 黑色', 'MI-14U-512-BK',
 '{"颜色":"黑色","存储":"512GB"}', 5999.00, 6499.00, 800, 0, 6200, 'https://via.placeholder.com/200x200/333/fff?text=MI14U-BK', 1),
(5, 2, '小米14Ultra 16+512GB 白色', 'MI-14U-512-WH',
 '{"颜色":"白色","存储":"512GB"}', 5999.00, 6499.00, 600, 0, 2720, 'https://via.placeholder.com/200x200/fff/333?text=MI14U-WH', 1),
(6, 2, '小米14Ultra 16+1TB 黑色', 'MI-14U-1TB-BK',
 '{"颜色":"黑色","存储":"1TB"}', 6999.00, 7499.00, 300, 0, 0, 'https://via.placeholder.com/200x200/333/fff?text=MI14U-1TB', 1),

-- iPhone 15 Pro Max
(7, 3, 'iPhone15ProMax 256GB 原色钛金属', 'IPHONE-15PM-256-NAT',
 '{"颜色":"原色钛金属","存储":"256GB"}', 9999.00, 10999.00, 1000, 0, 10000, 'https://via.placeholder.com/200x200/C0C0C0/333?text=iPM-NAT', 1),
(8, 3, 'iPhone15ProMax 256GB 蓝色钛金属', 'IPHONE-15PM-256-BLU',
 '{"颜色":"蓝色钛金属","存储":"256GB"}', 9999.00, 10999.00, 800, 0, 3000, 'https://via.placeholder.com/200x200/4169E1/fff?text=iPM-BLU', 1),
(9, 3, 'iPhone15ProMax 512GB 黑色钛金属', 'IPHONE-15PM-512-BLK',
 '{"颜色":"黑色钛金属","存储":"512GB"}', 11999.00, 12999.00, 500, 0, 2600, 'https://via.placeholder.com/200x200/333/fff?text=iPM-512', 1),

-- 联想ThinkPad X1 Carbon
(10, 4, 'ThinkPad X1 Carbon i7/16G/512G', 'THINKPAD-X1C-I7',
 '{"配置":"i7/16G/512G"}', 9999.00, 11999.00, 200, 0, 2000, 'https://via.placeholder.com/200x200/333/fff?text=X1C-i7', 1),
(11, 4, 'ThinkPad X1 Carbon i7/32G/1T', 'THINKPAD-X1C-I7T',
 '{"配置":"i7/32G/1T"}', 12999.00, 14999.00, 100, 0, 1200, 'https://via.placeholder.com/200x200/333/fff?text=X1C-i7T', 1),

-- 戴尔XPS 15
(12, 5, 'Dell XPS15 i7/16G/512G', 'DELL-XPS15-I7',
 '{"配置":"i7/16G/512G"}', 8999.00, 10999.00, 150, 0, 1500, 'https://via.placeholder.com/200x200/0076CE/fff?text=XPS15', 1),
(13, 5, 'Dell XPS15 i9/32G/1T', 'DELL-XPS15-I9',
 '{"配置":"i9/32G/1T"}', 11999.00, 13999.00, 80, 0, 600, 'https://via.placeholder.com/200x200/0076CE/fff?text=XPS15-i9', 1),

-- 海尔冰箱
(14, 6, '海尔510L对开门冰箱 金色', 'HAIER-510-GD',
 '{"颜色":"金色"}', 3299.00, 3999.00, 300, 0, 4000, 'https://via.placeholder.com/200x200/FFD700/333?text=Haier-GD', 1),
(15, 6, '海尔510L对开门冰箱 银色', 'HAIER-510-SV',
 '{"颜色":"银色"}', 3499.00, 4199.00, 250, 0, 1600, 'https://via.placeholder.com/200x200/C0C0C0/333?text=Haier-SV', 1);

-- ==================== 测试评价 ====================

INSERT INTO `review` (`user_id`, `spu_id`, `sku_id`, `order_id`, `order_no`, `rating`, `content`, `images`, `is_anonymous`, `audit_status`, `status`) VALUES
(1, 1, 1, 1, '2025070112000001', 5, '手机非常好用，拍照清晰，系统流畅，值得推荐！', '[]', 0, 1, 1),
(1, 3, 7, 2, '2025070112000002', 4, '做工精致，性能强大，就是价格有点贵。', '[]', 0, 1, 1),
(1, 2, 4, 3, '2025070112000003', 5, '拍照效果很棒，徕卡调色真的绝了，续航也不错。', '[]', 0, 1, 1);

-- ==================== 测试轮播图 ====================

INSERT INTO `banner` (`title`, `image`, `url`, `sort`, `status`) VALUES
('新品首发', 'https://via.placeholder.com/750x300/333/fff?text=新品首发', '/product/1', 1, 1),
('限时秒杀', 'https://via.placeholder.com/750x300/FF6700/fff?text=限时秒杀', '/seckill', 2, 1),
('品牌特惠', 'https://via.placeholder.com/750x300/007AFF/fff?text=品牌特惠', '/category', 3, 1);

-- ==================== 测试公告 ====================

INSERT INTO `notice` (`title`, `content`, `type`, `status`) VALUES
('商城正式上线', '欢迎使用商城系统，全场商品满200减30！', 1, 1),
('物流时效说明', '下单后48小时内发货，一般3-5天到达。', 1, 1),
('售后服务升级', '7天无理由退换，让您购物无忧。', 1, 1);
