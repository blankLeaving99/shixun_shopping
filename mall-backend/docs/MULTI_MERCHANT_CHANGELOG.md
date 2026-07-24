# 多商家（Multi-Merchant）改造总览

> 版本：V1.0 | 日期：2025-07-24 | 技术栈：Spring Boot 3.2 + MyBatis-Plus + MySQL 8.0

---

## 一、改造背景

当前系统为单商家 B2C 模式，所有商品、订单、优惠券均归属平台。需改造为支持多商家入驻（Marketplace），每个商家独立管理自己的商品、订单子集、优惠券、评价回复。

**已有数据库基础设施**（`mall_merchant_patch.sql`）：
- `spu.shop_id`、`sku.shop_id` — 商品归属
- `order.shop_id`、`order_item.shop_id` — 订单归属
- `coupon.shop_id` — 优惠券归属（0=平台券）
- `shipping_template.shop_id`、`seckill_session.shop_id`、`seckill_product.shop_id` — 其他模块

**尚未补丁**（需本次新增 DDL）：
- `cart_item.shop_id` — 购物车按店铺分组
- `review.shop_id` — 评价关联店铺

---

## 二、改造范围

### 2.1 购物车 — `CartServiceMerchantPatch`

| 变更点 | 说明 |
|--------|------|
| `CartItem` 新增 `shopId` 字段 | 加入购物车时通过 SKU 反查 `shopId`，持久化到 cart_item |
| `getCartList` 按店铺分组 | 返回结构改为 `Map<Long /*shopId*/, List<CartItemVO>>`，前端按店铺分组展示 |
| `checkInvalidItems` | 校验时同步刷新 `shopId`（防止商品转移店铺后脏数据） |
| 结算选中项 | 按 `shopId` 分组，为后续拆单做准备 |

### 2.2 订单 — `OrderServiceMerchantPatch`

| 变更点 | 说明 |
|--------|------|
| `submitOrder` 按店铺拆子订单 | 同一用户一次下单包含多个店铺商品时，每个店铺生成独立子订单 |
| 订单号生成 | 主订单号不变，子订单号追加 `-S{shopIdx}` 后缀 |
| 库存扣减 | 按 SKU 逐个扣减（已有逻辑，需确保 shopId 回填） |
| 优惠券核销 | 平台券只核销一次（主订单），店铺券按店铺维度分别核销 |
| 运费计算 | 每个子订单独立计算运费 |
| 积分抵扣 | 在主订单维度统一抵扣，按子订单 payAmount 比例分摊 |
| 清理购物车 | 一次清理所有已下单的 SKU |
| 订单查询 | `getOrderList` 支持 `shopId` 过滤（商家后台视角） |

### 2.3 优惠券 — `CouponServiceMerchantPatch`

| 变更点 | 说明 |
|--------|------|
| 优惠券类型区分 | `shopId=0` 为平台券，`shopId>0` 为店铺券 |
| `getAvailableCoupons` | 返回时标注券的归属（平台/店铺），店铺券额外展示店铺名 |
| `matchCoupons` | 平台券按整单金额匹配；店铺券按该店铺子订单金额匹配 |
| `calculateDiscount` | 店铺券只能抵扣对应店铺的商品金额 |
| `useCoupon` / `releaseCoupon` | 子订单场景：平台券绑主订单，店铺券绑子订单 |
| `scanExpiredCoupons` | 无变更，逻辑兼容 |

### 2.4 商品 — `ProductServiceMerchantPatch`

| 变更点 | 说明 |
|--------|------|
| `getProductDetail` | 详情页展示店铺名称、店铺评分 |
| `getShopProducts` (新增) | 按 `shopId` 筛选店铺下的 SPU 列表（分页） |
| `getProductsByShop` (新增) | 商家后台：获取自己店铺的全部商品 |

### 2.5 评价 — `ReviewServiceMerchantPatch`

| 变更点 | 说明 |
|--------|------|
| `Review` 新增 `shopId` 字段 | 发表评价时通过 SKU 反查 `shopId` 写入 |
| `replyReview` | 限定商家只能回复本店铺的评价 |
| `getProductReviews` | 无变更（按 SPU 查询已隐含店铺归属） |
| `getShopReviews` (新增) | 商家后台：获取本店铺所有评价，支持按星级、时间筛选 |
| `getShopReviewStats` (新增) | 商家后台：店铺维度的评价统计 |
| `deleteReview` | 商家只能删除本店铺的评价 |

### 2.6 需同步修改的 V0/V1

| 文件 | 说明 |
|------|------|
| `CartItem` 实体 | 新增 `shopId` 字段 |
| `Review` 实体 | 新增 `shopId` 字段 |
| `CartItemVO` | 新增 `shopId`、`shopName` 字段 |
| `OrderDetailVO` | 新增 `shopId`、`shopName` 字段 |
| `OrderItemVO` | 新增 `shopId` 字段 |
| `OrderSubmitDTO` | 新增 `List<OrderItemDTO>` 支持按店铺分组提交 |
| DDL `cart_item` 表 | `ALTER TABLE cart_item ADD COLUMN shop_id BIGINT DEFAULT 0` |
| DDL `review` 表 | `ALTER TABLE review ADD COLUMN shop_id BIGINT DEFAULT 0` |

---

## 三、核心设计决策

### 3.1 拆单策略

```
用户提交订单 (含 3 个店铺的商品)
  ├── 主订单 (parentId=null, payAmount=总额)
  │     ├── 子订单 A (shopId=101, payAmount=店铺A金额)
  │     ├── 子订单 B (shopId=102, payAmount=店铺B金额)
  │     └── 子订单 C (shopId=103, payAmount=店铺C金额)
  │
  支付：用户只需一次支付 → 主订单
  发货：各商家独立发货自己的子订单
  退款：可按子订单粒度退款
```

### 3.2 优惠券核销规则

| 券类型 | 核销方式 | 退款处理 |
|--------|----------|----------|
| 平台券 (shopId=0) | 仅在主订单核销一次 | 主订单取消时退还 |
| 店铺券 (shopId>0) | 按子订单分别核销 | 对应子订单取消时退还 |

### 3.3 数据隔离原则

- 商家后台只能看到 `shop_id = 自己店铺ID` 的数据
- 平台管理员可看所有数据
- 前台用户看到的是所有有效店铺的商品

---

## 四、文件清单

| 文件 | 类型 | 职责 |
|------|------|------|
| `CartServiceMerchantPatch.java` | Patch 类 | 购物车按店铺分组 |
| `OrderServiceMerchantPatch.java` | Patch 类 | 订单按店铺拆子订单 |
| `CouponServiceMerchantPatch.java` | Patch 类 | 平台券/店铺券区分 |
| `ProductServiceMerchantPatch.java` | Patch 类 | 商品按店铺筛选 |
| `ReviewServiceMerchantPatch.java` | Patch 类 | 评价关联店铺 |

> Patch 类设计为独立的 `@Component`，注入对应的 `Mapper` 和 `Service`，通过组合而非继承方式增强现有 ServiceImpl。
> 现有 Controller 在调用处通过注入 Patch 类来获得多商家能力，实现向后兼容。

---

## 五、兼容性说明

1. **历史数据**：所有 `shop_id` 默认值为 0，兼容单商家数据
2. **API 向后兼容**：现有接口返回结构不变，Patch 类提供的是**新增**方法和**增强**逻辑
3. **前端适配**：前端需根据新的返回结构（含 `shopId`、`shopName`）进行分组渲染
4. **渐进式上线**：可先上线购物车分组和订单拆单，优惠券和评价跟进
