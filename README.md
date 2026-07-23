# 商城系统 (Mall System)

基于 **Spring Boot 3.2 + Vue 3 + MyBatis-Plus + MySQL 8 + Redis 7** 的B2C电商商城系统。

## 项目结构

```
mall-system/
├── mall-backend/          # 后端 Spring Boot 项目
├── mall-admin-web/        # 后台管理前端 (Vue3 + Element Plus)
├── mall-portal-web/       # 前台商城前端 (Vue3 + Vant)
├── sql/                   # 数据库脚本
├── docker/                # Docker配置
└── README.md
```

## 技术栈

### 后端
- Spring Boot 3.2.5
- Spring Security + JWT
- MyBatis-Plus 3.5.6
- MySQL 8.0
- Redis 7.x
- Knife4j (接口文档)

### 前端
- Vue 3.4 + TypeScript
- Vite 5.x
- Element Plus 2.x (后台管理)
- Vant 4.x (前台商城)
- Pinia (状态管理)
- Vue Router 4.x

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

# 导入初始数据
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
npm install
npm run dev

# 启动前台商城前端 (端口5174)
cd mall-portal-web
npm install
npm run dev
```

### 5. 访问系统

- 后台管理: http://localhost:5173
- 前台商城: http://localhost:5174
- 接口文档: http://localhost:8080/doc.html

## 默认账号

### 管理员
- 用户名: admin
- 密码: admin123

### 测试用户
- 注册手机号: 任意手机号
- 密码: 自定义

## 功能模块

### 后台管理
- ✅ 管理员登录
- ✅ 商品管理 (SPU/SKU)
- ✅ 分类管理 (三级树形)
- ✅ 品牌管理
- ✅ 订单管理
- ✅ 用户管理
- ✅ 角色管理
- ✅ 菜单管理
- ✅ 数据看板

### 前台商城
- ✅ 用户注册/登录
- ✅ 商品浏览
- ✅ 商品分类
- ✅ 购物车
- ✅ 下单流程
- ✅ 订单管理
- ✅ 个人中心

## API接口

### 前台接口 (`/api/portal/`)
- `POST /auth/register` - 用户注册
- `POST /auth/login` - 用户登录
- `GET /product/list` - 商品列表
- `GET /product/{id}` - 商品详情
- `GET /cart/list` - 购物车列表
- `POST /cart/add` - 加入购物车
- `POST /order/submit` - 提交订单
- `GET /order/list` - 订单列表

### 后台接口 (`/api/admin/`)
- `POST /admin/auth/login` - 管理员登录
- `GET /admin/product/page` - 商品分页
- `POST /admin/product` - 新增商品
- `GET /admin/order/page` - 订单分页
- `GET /admin/user/page` - 用户列表

## Docker部署

```bash
cd docker

# 启动所有服务
docker-compose up -d

# 查看日志
docker-compose logs -f
```

## 项目规范

### 后端规范
- 分层架构: Controller → Service → Mapper
- 统一响应: `Result<T>`
- 全局异常处理: `GlobalExceptionHandler`
- 参数校验: `@Valid` + `@NotNull`等注解

### 前端规范
- 组件: `<script setup lang="ts">`
- 状态管理: Pinia
- 请求封装: Axios拦截器
- 路由守卫: 登录校验

## License

MIT
# shixun_shopping
