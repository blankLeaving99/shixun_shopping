# 商城系统 (Mall System)

基于 **Spring Boot 3.2 + Vue 3 + MyBatis-Plus + MySQL 8 + Redis 7** 的B2C电商商城系统。

## 项目结构

```
mall-system/
├── mall-backend/          # 后端 Spring Boot 项目 (多模块Maven)
│   ├── mall-common/       # 公共模块 (工具类/异常/配置)
│   ├── mall-model/        # 数据模型 (Entity/DTO/VO)
│   ├── mall-dao/          # 数据访问层 (MyBatis-Plus Mapper)
│   ├── mall-service/      # 业务逻辑层
│   ├── mall-security/     # 安全认证模块 (JWT+Spring Security)
│   ├── mall-controller/   # 控制器层 (前台+后台)
│   ├── mall-admin/        # 后台管理启动模块
│   └── mall-portal/       # 前台商城启动模块
├── mall-admin-web/        # 后台管理前端 (Vue3 + Element Plus + ECharts)
├── mall-portal-web/       # 前台商城前端 (Vue3 + Vant 4)
├── sql/                   # 数据库脚本
├── docker/                # Docker部署配置
└── README.md
```

## 技术栈

### 后端
- Spring Boot 3.2.5
- Spring Security + JWT
- MyBatis-Plus 3.5.6
- MySQL 8.0 + Druid连接池
- Redis 7.x + Redisson
- Knife4j 4.x (接口文档)

### 前端
- Vue 3.4 + TypeScript
- Vite 5.x
- Element Plus 2.x (后台管理)
- Vant 4.x (前台商城)
- Pinia (状态管理)
- Vue Router 4.x
- ECharts (数据可视化)

## 快速开始

### 1. 环境要求

- JDK 17+
- Node.js 18+
- MySQL 8.0+
- Redis 7.x+

### 2. 数据库初始化

```bash
# 创建数据库并初始化表结构
mysql -u root -p < sql/mall_init.sql

# 导入初始数据 (管理员/角色/权限/分类/品牌)
mysql -u root -p < sql/mall_data.sql
```

### 3. 启动后端

```bash
cd mall-backend

# 编译项目
mvn clean install

# 启动后台管理服务 (端口8080)
cd mall-admin
mvn spring-boot:run
```

### 4. 启动前端

```bash
# 启动后台管理前端 (端口5173)
cd mall-admin-web
pnpm install
pnpm run dev

# 启动前台商城前端 (端口5174)
cd mall-portal-web
pnpm install
pnpm run dev
```

### 5. 访问系统

| 服务 | 地址 |
|------|------|
| 后台管理 | http://localhost:5173 |
| 前台商城 | http://localhost:5174 |
| 接口文档 | http://localhost:8080/doc.html |

## 默认账号

| 角色 | 账号 | 密码 |
|------|------|------|
| 管理员 | admin | admin123 |

## 功能模块

### 后台管理 (30+ 页面)
- ✅ Dashboard数据看板 (ECharts图表: 销售趋势/订单统计/商品排行/库存预警)
- ✅ 商品管理 (SPU/SKU CRUD, 规格管理, 图片上传, 上下架)
- ✅ 分类管理 (三级树形CRUD)
- ✅ 品牌管理 (CRUD + 分类关联)
- ✅ 订单管理 (列表/详情/发货/备注/关闭/退款)
- ✅ 用户管理 (列表/详情4Tab: 信息/订单/地址/优惠券)
- ✅ 优惠券管理 (创建/编辑/启停用)
- ✅ 秒杀管理 (场次管理 + 秒杀商品管理)
- ✅ 满减活动 / 拼团活动
- ✅ 内容管理 (轮播图/文章/公告/协议)
- ✅ RBAC权限管理 (管理员/角色/菜单/部门)
- ✅ 日志管理 (操作日志/登录日志)
- ✅ 系统配置 / 敏感词管理
- ✅ 管理员角色分配

### 前台商城 (25+ 页面)
- ✅ 首页 (轮播/分类/秒杀专区/推荐/新品/热销/帮助入口)
- ✅ 分类浏览 (三级分类)
- ✅ 商品搜索 (关键词/建议/热门)
- ✅ 商品详情 (图片/SKU选择/数量/评价/参数/配送/服务)
- ✅ 购物车 (增删改/全选/库存校验)
- ✅ 订单确认 (地址/优惠券选择/积分抵扣)
- ✅ 支付 (Mock支付/成功失败状态)
- ✅ 我的订单 (Tab筛选/支付/取消/收货/售后)
- ✅ 订单详情 (状态/物流/操作)
- ✅ 个人中心 (信息/头像/密码)
- ✅ 地址管理 (CRUD/默认/省市区)
- ✅ 优惠券 (我的/领取)
- ✅ 积分 (余额/流水)
- ✅ 售后 (列表/申请/详情)
- ✅ 帮助中心 (文章列表/详情)
- ✅ 登录/注册 (密码/SMS验证码)

### 核心业务逻辑
- ✅ JWT认证 + Token刷新 + Redis存储
- ✅ RBAC权限控制 (菜单+按钮级)
- ✅ 购物车Redis/DB存储 + 登录合并
- ✅ 订单状态机 (待付款→待发货→待收货→已完成)
- ✅ 订单超时自动取消 (定时任务)
- ✅ 发货超15天自动确认收货
- ✅ 库存扣减 (下单锁定 + 释放)
- ✅ 优惠券匹配 + 过期扫描
- ✅ 秒杀Redis Lua原子扣库存 + 限购
- ✅ Mock SMS验证码 (Redis存储)
- ✅ 操作日志AOP切面
- ✅ 文件上传 (类型白名单 + 大小限制)
- ✅ 接口限流注解 (@RateLimit)
- ✅ 数据脱敏 (@Sensitive)

## API接口

### 前台接口 (`/api/portal/`)

#### 认证
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /auth/register | 用户注册 |
| POST | /auth/login | 密码登录 |
| POST | /auth/login/sms | 验证码登录 |
| POST | /auth/sms/send | 发送验证码 |
| POST | /auth/refresh | 刷新Token |
| POST | /auth/logout | 退出登录 |
| POST | /auth/password/reset | 找回密码 |
| PUT | /auth/password | 修改密码 |

#### 商品
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /product/list | 商品列表 |
| GET | /product/{id} | 商品详情 |
| GET | /product/search | 搜索商品 |
| GET | /product/search/suggest | 搜索建议 |
| GET | /product/search/hot | 热门搜索 |
| GET | /category/tree | 分类树 |
| GET | /brand/list | 品牌列表 |
| GET | /product/{id}/reviews | 商品评价 |

#### 购物车
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /cart/list | 购物车列表 |
| POST | /cart/add | 加入购物车 |
| PUT | /cart/update | 修改数量/选中 |
| DELETE | /cart/remove | 删除商品 |
| PUT | /cart/select-all | 全选/取消全选 |
| GET | /cart/count | 购物车数量 |

#### 订单
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /order/confirm | 订单确认页数据 |
| POST | /order/submit | 提交订单 |
| GET | /order/list | 我的订单 |
| GET | /order/{orderNo} | 订单详情 |
| PUT | /order/{orderNo}/cancel | 取消订单 |
| PUT | /order/{orderNo}/receive | 确认收货 |
| DELETE | /order/{orderNo} | 删除订单 |
| POST | /order/{orderNo}/rebuy | 再次购买 |

#### 支付
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /pay/create | 创建支付 |
| POST | /pay/mock | 模拟支付 |
| GET | /pay/status/{orderNo} | 支付状态 |

#### 优惠券/秒杀/售后/评价
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /coupon/available | 可领取优惠券 |
| POST | /coupon/receive/{id} | 领取优惠券 |
| GET | /coupon/mine | 我的优惠券 |
| GET | /coupon/match | 匹配可用优惠券 |
| GET | /seckill/list | 秒杀商品列表 |
| POST | /seckill/buy | 秒杀抢购 |
| POST | /aftersale/apply | 申请售后 |
| GET | /aftersale/list | 我的售后 |
| POST | /review/add | 发表评价 |
| GET | /home/data | 首页聚合数据 |
| GET | /article/list | 文章列表 |
| GET | /logistics/{orderNo} | 物流查询 |

### 后台接口 (`/api/admin/`)
- 完整CRUD: 商品/分类/品牌/订单/用户/优惠券/秒杀/满减/拼团/轮播图/文章/公告/管理员/角色/菜单/部门/配置/敏感词
- Dashboard: 概览/销售趋势/商品排行/用户统计/库存预警
- 文件上传: 图片/文件

## Docker部署

```bash
cd docker

# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f

# 停止服务
docker-compose down
```

服务列表:
- MySQL: 3306
- Redis: 6379
- Backend: 8080
- Nginx: 80/443

## 项目规范

### 后端规范
- 分层架构: Controller → Service → Mapper
- 统一响应: `Result<T>` / `PageResult<T>`
- 全局异常处理: `GlobalExceptionHandler`
- 参数校验: `@Valid` + Bean Validation
- 事务管理: `@Transactional`
- 日志: Slf4j + Logback

### 前端规范
- 组件: `<script setup lang="ts">`
- 状态管理: Pinia (按模块拆分)
- 请求封装: Axios拦截器 (Token注入/错误处理)
- 路由守卫: 登录校验
- 代码规范: ESLint + Prettier

## License

MIT
