# 电商购物平台（E-Commerce Management System）

前后端分离的电商购物系统，包含用户认证、商品管理、AI 商品生成、购物车、订单等完整功能模块。

## 技术栈

### 后端
- Java 21 + Spring Boot 3.2.x + Spring Framework 6.x
- MyBatis 3.5.x + MySQL 8 + Redis
- JWT 认证 + Druid 连接池
- Spring Validation + SpringDoc OpenAPI (Swagger3)

### 前端
- Vue 3 (Composition API) + Element Plus
- Axios + Vue Router + Pinia

## 项目结构

```
Ecommerce-shopping-platform02/
├── backend/                 # Spring Boot 后端
│   └── src/main/java/com/ecommerce/
│       ├── controller/      # 控制器层
│       ├── service/         # 服务接口
│       ├── service/impl/    # 服务实现
│       ├── mapper/          # MyBatis Mapper
│       ├── entity/          # 数据库实体
│       ├── dto/             # 请求 DTO
│       ├── vo/              # 响应 VO
│       ├── config/          # 配置类
│       ├── interceptor/     # JWT 拦截器
│       ├── exception/       # 全局异常处理
│       ├── common/          # 公共类
│       └── utils/           # 工具类
└── frontend/                # Vue3 前端
    └── src/
        ├── views/           # 页面
        ├── api/             # API 接口
        ├── stores/          # Pinia 状态
        └── router/          # 路由
```

## 环境要求

- JDK 21
- Maven 3.8+
- Node.js 18+
- MySQL 8.0+
- Redis 6.0+

## 快速启动

### 1. 初始化数据库

```bash
mysql -u root -p < backend/src/main/resources/schema.sql
```

### 2. 修改配置

编辑 `backend/src/main/resources/application.yml`，配置 MySQL 和 Redis 连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/ecommerce?...
    username: root
    password: your_password
  data:
    redis:
      host: localhost
      port: 6379
```

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端启动后访问：
- API 文档：http://localhost:8080/swagger-ui/index.html
- 服务端口：8080

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端访问：http://localhost:5173

## 默认账号

| 用户名 | 密码   | 说明     |
|--------|--------|----------|
| admin  | 123456 | 管理员（首次启动自动创建） |

也可通过注册页面创建新账号。

## 功能模块

### 用户认证
- `POST /api/auth/login` - 登录（返回 JWT）
- `POST /api/auth/register` - 注册
- `POST /api/auth/logout` - 登出（Token 加入 Redis 黑名单）

### 商品管理
- `POST /api/product` - 新增商品
- `PUT /api/product` - 修改商品
- `DELETE /api/product/{id}` - 删除商品
- `GET /api/product/{id}` - 商品详情（Redis 缓存）
- `GET /api/product/page` - 分页查询（Redis 缓存）

### AI 商品生成
- `POST /api/product/ai/generate` - 根据商品类型模拟 AI 生成

### 购物车（Redis 存储）
- `POST /api/cart` - 添加商品
- `PUT /api/cart/{productId}` - 修改数量
- `DELETE /api/cart/{productId}` - 删除商品
- `GET /api/cart` - 查询列表

### 订单管理
- `POST /api/order` - 创建订单
- `GET /api/order/{id}` - 订单详情
- `GET /api/order/page` - 分页查询（支持状态筛选）
- `PUT /api/order/{id}/cancel` - 取消订单
- `PUT /api/order/{id}/pay` - 模拟支付

## Redis 缓存策略

| Key 前缀 | 用途 | TTL |
|----------|------|-----|
| `product:detail:{id}` | 商品详情 | 1小时 |
| `product:list:*` | 商品列表 | 10分钟 |
| `cart:{userId}` | 购物车 | 24小时 |
| `token:{userId}` | JWT Token | 与 Token 过期时间一致 |
| `blacklist:{token}` | 登出黑名单 | 与 Token 过期时间一致 |

## 架构特点

- 严格分层：Controller → Service(接口+实现) → Mapper
- 统一返回结构 `Result<T>`
- 全局异常处理 `@RestControllerAdvice`
- DTO/VO 与 Entity 分离
- JWT 拦截器打印请求日志（URL + 参数 + 用户ID）
- 跨域配置支持前后端分离

## 订单状态

| 状态 | 说明 |
|------|------|
| UNPAID | 待支付 |
| PAID | 已支付 |
| CANCELLED | 已取消 |
| COMPLETED | 已完成 |
