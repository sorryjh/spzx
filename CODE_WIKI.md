# 尚品甄选（SPZX）电商平台 Code Wiki

## 目录

- [1. 项目概述](#1-项目概述)
- [2. 技术栈](#2-技术栈)
- [3. 项目整体架构](#3-项目整体架构)
- [4. 模块详细说明](#4-模块详细说明)
  - [4.1 spzx-parent（父 POM）](#41-spzxparent父-pom)
  - [4.2 spzx-model（数据模型层）](#42-spzx-model数据模型层)
  - [4.3 spzx-common（公共组件层）](#43-spzx-common公共组件层)
  - [4.4 spzx-manager（后台管理服务）](#44-spzx-manager后台管理服务)
  - [4.5 spzx-server-gateway（API 网关）](#45-spzx-server-gatewayapi-网关)
  - [4.6 spzx-service（微服务集群）](#46-spzx-service微服务集群)
  - [4.7 spzx-service-client（Feign 客户端）](#47-spzx-service-clientfeign-客户端)
  - [4.8 spzx-h5（H5 前端 — Clay 风格）](#48-spzx-h5h5-前端--clay-风格)
  - [4.9 spzx-hh5（H5 前端 — Glass 风格）](#49-spzx-hh5h5-前端--glass-风格)
- [5. 关键类与函数说明](#5-关键类与函数说明)
- [6. 依赖关系](#6-依赖关系)
- [7. 数据库设计](#7-数据库设计)
- [8. 认证与安全机制](#8-认证与安全机制)
- [9. 项目运行方式](#9-项目运行方式)
- [10. 业务流程](#10-业务流程)

---

## 1. 项目概述

尚品甄选（SPZX）是一个基于 **Java 微服务架构** 的 B2C 电商平台，采用前后端分离设计。后端包含完整的后台管理服务、API 网关和微服务集群，前端包含两套独立的 H5 移动端应用，覆盖了商品管理、用户管理、购物车、订单、支付、优惠券、收藏、浏览历史等电商业务全流程。系统集成了 **小米 MiMo AI 智能客服** 和 **基于用户行为的个性化商品推荐** 能力。

### 项目定位

- **后台管理服务**：商品分类/品牌/SPU/SKU 管理、订单统计、RBAC 权限管理、操作日志
- **C 端 API 服务**：商品查询、购物车、订单、地址管理、优惠券、收藏、浏览历史、虚拟支付等接口
- **AI 智能客服**：基于小米 MiMo 大模型的 SSE 流式对话客服，支持对话历史持久化
- **个性化推荐**：基于用户浏览/收藏行为构建兴趣画像，首页展示个性化商品推荐
- **H5 移动端**：两套不同设计风格的 H5 商城前端（Clay 风格 / Glass 风格）
- **教学项目**：尚硅谷 Java 微服务课程配套项目，采用虚拟支付方案

### 仓库目录结构

```
spzx-parent/
├── pom.xml                       # 父 POM，统一管理依赖版本
├── spzx-model/                   # 公共实体/DTO/VO（52 个类）
├── spzx-common/                  # 公共工具库
│   ├── common-util/              # 基础工具类（AuthContextUtil, HttpUtils）
│   ├── common-service/           # 服务层公共（异常处理, 拦截器, Feign token）
│   └── common-log/               # AOP 操作日志
├── spzx-manager/                 # 后台管理服务（端口 8501）
├── spzx-server-gateway/          # API 网关（端口 8500）
├── spzx-service/                 # 微服务集群
│   ├── service-product/          # 商品服务（端口 8511）
│   ├── service-user/             # 用户服务（端口 8512）
│   ├── service-cart/             # 购物车服务（端口 8513）
│   ├── service-order/            # 订单服务（端口 8514）
│   └── service-pay/              # 支付服务（端口 8515）
├── spzx-service-client/          # Feign 客户端接口
│   ├── service-product-client/
│   ├── service-user-client/
│   ├── service-cart-client/
│   └── service-order-client/
├── spzx-h5/                      # H5 前端 — Clay 风格（端口 5179）
├── spzx-hh5/                     # H5 前端 — Glass 风格（端口 5180）
└── src/main/resources/db_spzx.sql # 数据库 Schema
```

---

## 2. 技术栈

### 后端技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 语言 | Java | 17 |
| 构建工具 | Maven | 多模块 |
| 框架 | Spring Boot | 3.0.5 |
| 微服务 | Spring Cloud | 2022.0.2 |
| 微服务 | Spring Cloud Alibaba | 2022.0.0.0-RC2 |
| 注册中心 | Nacos | - |
| 流量控制 | Sentinel | - |
| 网关 | Spring Cloud Gateway | - |
| 远程调用 | OpenFeign | - |
| ORM | MyBatis | 3.0.1 |
| 分页 | PageHelper | - |
| 数据库 | MySQL | 8.0.30 |
| 连接池 | HikariCP | 内置 |
| 缓存 | Redis | - |
| 文件存储 | MinIO | 8.5.2 |
| JSON | Fastjson | 2.0.21 |
| 工具库 | Hutool | 5.8.40 |
| 工具库 | Lombok | 1.18.20 |
| Excel | EasyExcel | 3.1.0 |
| API 文档 | Knife4j (OpenAPI 3) | 4.1.0 |
| 支付 | 支付宝 SDK | 4.8.73.ALL |

### 前端技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 框架 | Vue 3 | 3.5.35 |
| 构建工具 | Vite | 5.4.21 |
| 语言 | TypeScript | 6.0.2 |
| 路由 | Vue Router | 4.6.4 |
| 状态管理 | Pinia | 3.0.4 |
| HTTP 客户端 | Axios | 1.16.1 |
| UI 组件库 | Vant 4 | 4.9.24 |
| 自动导入 | unplugin-vue-components + unplugin-auto-import | - |

---

## 3. 项目整体架构

### 3.1 架构拓扑图

```
┌──────────────────────────────────────────────────────────────┐
│                   API Gateway (端口 8500)                      │
│              Spring Cloud Gateway + AuthGlobalFilter          │
│  ┌─────────┐  ┌──────────┐  ┌──────────┐  ┌───────────────┐ │
│  │路由转发  │  │ 认证校验  │  │ CORS 跨域│  │ Nacos 服务发现 │ │
│  └─────────┘  └──────────┘  └──────────┘  └───────────────┘ │
└──────────┬──────────┬──────────┬──────────┬──────────────────┘
           │          │          │          │
     ┌─────┘    ┌─────┘    ┌─────┘    ┌─────┘
     ▼          ▼          ▼          ▼
┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐ ┌─────────┐
│ 商品服务 │ │ 用户服务 │ │购物车服务│ │ 订单服务 │ │ 支付服务 │
│:8511    │ │:8512    │ │:8513    │ │:8514    │ │:8515    │
│ MySQL   │ │ MySQL   │ │ Redis   │ │ MySQL   │ │ MySQL   │
└─────────┘ └─────────┘ └─────────┘ └────┬────┘ └────┬────┘
                                          │           │
                                          ▼           ▼
                                    ┌──────────┐ ┌──────────┐
                                    │ Nacos    │ │ Sentinel │
                                    │:8848     │ │ 限流熔断  │
                                    └──────────┘ └──────────┘

┌──────────────────────────────────────┐
│         后台管理服务 (端口 8501)        │
│  独立单体服务，不经过 Gateway 网关       │
│  直接连接 MySQL + Redis + MinIO       │
└──────────────────────────────────────┘
```

### 3.2 请求流转路径

```
客户端请求 → Gateway(:8500) → AuthGlobalFilter(认证校验)
                                    │
                                    ├── 路径含 /auth/ → Redis 验 Token → 放行/拒绝
                                    └── 路径无 /auth/ → 直接放行
                                    │
                                    ▼
                              路由转发到目标微服务
                                    │
                                    ▼
                              Nacos 服务发现 + LoadBalancer 负载均衡
                                    │
                                    ▼
                              目标微服务处理请求
                                    │
                                    ├── 需要跨服务调用 → Feign Client
                                    │   └── UserTokenFeignInterceptor 自动透传 Token
                                    │
                                    ▼
                              返回 Result 统一响应
```

### 3.3 服务端口分配

| 服务 | 端口 | 说明 |
|------|------|------|
| API Gateway | 8500 | 统一入口 |
| Manager (后台管理) | 8501 | 独立单体 |
| service-product | 8511 | 商品微服务 |
| service-user | 8512 | 用户微服务 |
| service-cart | 8513 | 购物车微服务 |
| service-order | 8514 | 订单微服务 |
| service-pay | 8515 | 支付微服务 |
| spzx-h5 (Clay) | 5179 | H5 前端开发服务器 |
| spzx-hh5 (Glass) | 5180 | H5 前端开发服务器 |

---

## 4. 模块详细说明

### 4.1 spzx-parent（父 POM）

**角色**：Maven 多模块聚合工程的顶层父 POM

**核心职责**：
- 定义所有子模块（10 个模块）
- 统一管理依赖版本（dependencyManagement）
- 指定 Java 17 编译版本
- 继承 `spring-boot-starter-parent:3.0.5`

**版本管理的关键依赖**：

| 依赖 | 版本 |
|------|------|
| MySQL Connector | 8.0.30 |
| Fastjson | 2.0.21 |
| Lombok | 1.18.20 |
| MyBatis Spring Boot Starter | 3.0.1 |
| Spring Cloud | 2022.0.2 |
| Spring Cloud Alibaba | 2022.0.0.0-RC2 |
| Alipay SDK | 4.8.73.ALL |

---

### 4.2 spzx-model（数据模型层）

**角色**：实体类、DTO、VO 的统一定义模块

**模块依赖**：Lombok、Knife4j (OpenAPI 3)、EasyExcel、Fastjson

**包结构**：

```
com.atguigu.spzx.model
├── entity
│   ├── base          # 基础实体（BaseEntity, Region, ProductUnit）
│   ├── product       # 商品域（Category, Brand, Product, ProductSku, ProductSpec, ProductDetails, CategoryBrand）
│   ├── system        # 系统域（SysUser, SysRole, SysMenu, SysRoleUser, SysOperLog）
│   ├── user          # C端用户域（UserInfo, UserAddress, UserBrowseHistory, UserCollect）
│   ├── order         # 订单域（OrderInfo, OrderItem, OrderLog, OrderStatistics）
│   ├── pay           # 支付域（PaymentInfo）
│   ├── coupon        # 优惠券域（Coupon, CouponUser）
│   └── h5            # 购物车（CartInfo）
├── dto
│   ├── system        # 系统DTO（LoginDto, SysUserDto, SysRoleDto, SysOperLogDto, AssginRoleDto, AssginMenuDto）
│   ├── product       # 商品DTO（ProductDto, CategoryBrandDto, SkuSaleDto）
│   ├── order         # 订单DTO（OrderStatisticsDto）
│   └── h5            # C端DTO（UserLoginDto, UserRegisterDto, ProductSkuDto, OrderInfoDto）
└── vo
│   ├── common        # 通用VO（Result, ResultCodeEnum）
│   ├── system        # 系统VO（LoginVo, SysMenuVo, ValidateCodeVo）
│   ├── product       # 商品VO（CategoryExcelVo）
│   ├── order         # 订单VO（OrderStatisticsVo）
│   └── h5            # C端VO（UserInfoVo, TradeVo, ProductItemVo, IndexVo）
```

**共计 52 个类**：27 个 Entity + 14 个 DTO + 11 个 VO

#### 核心实体类

| 实体 | 说明 | 核心字段 |
|------|------|----------|
| **BaseEntity** | 所有实体基类 | id, createTime, updateTime, isDeleted |
| **Product** | 商品 SPU | name, brandId, category1/2/3Id, status, auditStatus, specValue |
| **ProductSku** | 商品最小库存单元 | skuCode, salePrice, marketPrice, stockNum, saleNum, skuSpec |
| **Category** | 三级分类树 | name, parentId, status, orderNum, children |
| **Brand** | 品牌 | name, logo |
| **OrderInfo** | 订单主表 | orderNo, userId, totalAmount, orderStatus, receiverName/Phone/Address |
| **OrderItem** | 订单明细 | orderId, skuId, skuName, skuPrice, skuNum |
| **CartInfo** | 购物车 | userId, skuId, cartPrice, skuNum, isChecked |
| **UserInfo** | C端用户 | username, password, nickName, phone, openId |
| **UserAddress** | 收货地址 | userId, name, phone, provinceCode, cityCode, districtCode, address, isDefault |
| **SysUser** | 后台管理员 | userName, password, name, phone, status |
| **SysRole** | 角色 | roleName, roleCode |
| **SysMenu** | 菜单/权限 | parentId, title, component, sortValue, status, children |
| **PaymentInfo** | 支付记录 | orderNo, payType, amount, paymentStatus |
| **Coupon** | 优惠券模板 | couponName, couponType(1满减/2折扣), amount, discount, minAmount, startTime, endTime, status |
| **CouponUser** | 用户优惠券 | userId, couponId, couponName, couponType, amount, discount, minAmount, useStatus(0未用/1已用/2过期), useTime, orderId, startTime, endTime |
| **UserBrowseHistory** | 用户浏览历史 | userId, skuId |
| **UserCollect** | 用户收藏 | userId, skuId |

#### 统一响应格式

```java
public class Result<T> {
    private Integer code;    // 业务状态码
    private String message;  // 响应消息
    private T data;          // 业务数据
}
```

**ResultCodeEnum 关键状态码**：

| 枚举值 | Code | 说明 |
|--------|------|------|
| SUCCESS | 200 | 操作成功 |
| LOGIN_ERROR | 201 | 用户名或密码错误 |
| VALIDATECODE_ERROR | 202 | 验证码错误 |
| LOGIN_AUTH | 208 | 用户未登录 |
| USER_NAME_IS_EXISTS | 209 | 用户名已存在 |
| STOCK_LESS | 219 | 库存不足 |
| SYSTEM_ERROR | 9999 | 系统异常 |

---

### 4.3 spzx-common（公共组件层）

#### 4.3.1 common-util（基础工具）

**依赖**：spzx-model, Fastjson, MinIO SDK, HttpClient, Hutool

**核心类**：

| 类 | 职责 | 关键方法 |
|----|------|----------|
| **AuthContextUtil** | 基于 ThreadLocal 的用户上下文 | `set(SysUser)` / `get()` / `setUserInfo(UserInfo)` / `getUserInfo()` |
| **HttpUtils** | HTTP 请求工具（含 SSL） | `doGet()` / `doPost()` / `doPut()` / `doDelete()` |

#### 4.3.2 common-service（服务层公共）

**依赖**：common-util, spzx-model, Spring Web, Redis, OpenFeign（后两者为 provided）

**核心组件**：

| 组件 | 类型 | 职责 |
|------|------|------|
| **@EnableUserWebMvcConfiguration** | 开关注解 | 导入 UserLoginAuthInterceptor + UserWebMvcConfiguration |
| **@EnableUserTokenFeignInterceptor** | 开关注解 | 导入 UserTokenFeignInterceptor |
| **UserLoginAuthInterceptor** | 拦截器 | 从 Redis 解析 Token → 存入 AuthContextUtil |
| **UserWebMvcConfiguration** | MVC 配置 | 注册拦截器，拦截 `/api/**` |
| **UserTokenFeignInterceptor** | Feign 拦截器 | 微服务间调用时透传 Token |
| **GuiguException** | 自定义异常 | 封装业务错误码和消息 |
| **GlobalExceptionHandler** | 异常处理器 | 统一捕获异常，返回 Result |
| **Knife4jConfig** | API 文档配置 | 分组: admin-api, user-api, web-api |

#### 4.3.3 common-log（操作日志）

**依赖**：common-util, spzx-model, Spring AOP

**核心组件**：

| 组件 | 类型 | 职责 |
|------|------|------|
| **@EnableLogAspect** | 开关注解 | 导入 LogAspect 切面 |
| **@Log** | 方法注解 | 标记需记录日志的方法（title, businessType, operatorType） |
| **LogAspect** | AOP 切面 | 环绕通知拦截 @Log 方法，采集请求/响应信息 |
| **LogUtil** | 工具类 | 从方法签名和 HTTP 请求中提取日志信息 |
| **AsyncOperLogService** | SPI 接口 | 异步日志存储接口，由业务服务实现 |
| **OperatorType** | 枚举 | OTHER / MANAGE / MOBILE |

---

### 4.4 spzx-manager（后台管理服务）

**端口**：8501 | **类型**：独立单体服务（不经过 Gateway）

**依赖**：common-log, common-service, MyBatis, MySQL, Redis, PageHelper

**启动类注解**：
- `@EnableAsync` — 异步方法支持
- `@EnableLogAspect` — 操作日志切面
- `@EnableScheduling` — 定时任务
- `@ComponentScan(basePackages = "com.atguigu.spzx")` — 扫描所有子模块

**Controller 端点总览（13 个 Controller，约 45 个端点）**：

| Controller | 基础路径 | 核心端点 |
|------------|----------|----------|
| **IndexController** | `/admin/system/index` | POST /login, GET /generateValidateCode, GET /getUserInfo, GET /logout, GET /menus |
| **SysUserController** | `/admin/system/sysUser` | GET /findByPage/{page}/{size}, POST /saveSysUser, PUT /updateSysUser, DELETE /deleteById/{id}, POST /doAssign |
| **SysRoleController** | `/admin/system/sysRole` | POST /findByPage/{page}/{size}, POST /saveSysRole, PUT /updateSysRole, DELETE /deleteById/{id}, GET /findAllRoles/{userId} |
| **SysMenuController** | `/admin/system/sysMenu` | GET /findNodes, POST /save, PUT /updateById, DELETE /removeById/{id}, PUT /updateStatus/{id}/{status} |
| **SysRoleMenuController** | `/admin/system/sysRoleMenu` | GET /findSysRoleMenuByRoleId/{id}, POST /doAssign |
| **CategoryController** | `/admin/product/category` | GET /findByParentId/{id}, GET /exportData, POST /importData |
| **BrandController** | `/admin/product/brand` | GET /{page}/{limit}, POST /save, PUT /updateById, DELETE /deleteById/{id}, GET /findAll |
| **CategoryBrandController** | `/admin/product/categoryBrand` | CRUD + GET /findBrandByCategoryId/{id} |
| **ProductController** | `/admin/product/product` | CRUD + GET /updateAuditStatus, GET /updateStatus |
| **ProductSpecController** | `/admin/product/productSpec` | CRUD + GET /findAll |
| **ProductUnitController** | `/admin/product/productUnit` | GET /findAll |
| **OrderInfoController** | `/admin/order/orderInfo` | GET /getOrderStatisticsData |
| **FileUploadController** | `/admin/system` | POST /fileUpload (MinIO) |

**关键业务逻辑**：

| Service | 核心逻辑 |
|---------|----------|
| **SysUserServiceImpl** | 登录流程：Redis 验证码校验 → MD5 密码比对 → UUID Token 存 Redis（30 分钟） |
| **SysMenuServiceImpl** | 菜单树构建、级联禁用子菜单、用户动态菜单 |
| **ProductServiceImpl** | 新增商品时级联保存 SPU + SKU + 详情图片，SKU 编码格式 `{商品ID}_{序号}` |
| **CategoryServiceImpl** | 分类树查询、EasyExcel 导入/导出 |
| **FileUploadServiceImpl** | MinIO 上传，路径格式 `{日期}/{UUID}{原文件名}` |
| **ValidateCodeServiceImpl** | Hutool 验证码（150x48，4 位，20 条干扰线），存 Redis 5 分钟 |
| **OrderStatisticsTask** | 定时任务 `@Scheduled(cron = "0 0 2 * * ?")`，每天凌晨 2 点统计前一天订单 |

**基础设施**：

| 组件 | 职责 |
|------|------|
| **LoginAuthInterceptor** | 后台登录拦截器，Token 存 Redis key `user:login:{token}`，30 分钟续期 |
| **WebMvcConfiguration** | CORS 跨域 + 拦截器注册，排除 noAuthUrls |
| **MenuHelper** | 扁平列表 → 树形结构构建 |
| **ExcelListener** | EasyExcel 分批导入（每 100 条批量插入） |

---

### 4.5 spzx-server-gateway（API 网关）

**端口**：8500 | **类型**：Spring Cloud Gateway

**依赖**：Spring Cloud Gateway, LoadBalancer, Nacos Discovery, Sentinel, Redis

**路由规则**：

| 路由 ID | 目标服务 | 路径匹配 | 说明 |
|---------|---------|---------|------|
| service-product | service-product | `/*/product/**` | 商品服务 |
| service-user | service-user | `/*/user/**` | 用户服务 |
| service-cart | service-cart | `/api/order/cart/**` | 购物车服务 |
| service-order | service-order | `/api/order/orderInfo/**` | 订单服务 |
| service-pay | service-pay | `/api/order/alipay/**` | 支付服务 |

**全局认证过滤器 (AuthGlobalFilter)**：

```
请求进入 → 获取请求路径 → 提取请求头 Token
    │
    ├── 路径匹配 /api/**/auth/** ?
    │   ├── 是 → Token 为空 ? → 返回 208 未登录
    │   │         Redis 查询 user:spzx:{token} → 不存在 ? → 返回 208
    │   │         存在 → 放行
    │   └── 否 → 直接放行
    │
    ▼
转发到目标服务
```

**CORS 配置**：允许所有来源、所有方法、所有请求头，预检缓存 36000 秒

**Redis 配置**：Key 使用 `StringRedisSerializer`，Value 使用 `GenericJackson2JsonRedisSerializer`

---

### 4.6 spzx-service（微服务集群）

#### 4.6.1 service-product（商品服务）

**端口**：8511 | **数据库**：MySQL (db_spzx) | **缓存**：Redis

**启动类注解**：`@EnableCaching`, `@EnableFeignClients`, `@MapperScan`

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/product/brand/findAll` | GET | 所有品牌 |
| `/api/product/category/findCategoryTree` | GET | 三级分类树 |
| `/api/product/index` | GET | 首页聚合数据（已登录用户返回个性化推荐+热销，未登录返回热销 TOP 20） |
| `/api/product/{page}/{limit}` | GET | 商品分页列表 |
| `/api/product/sku/{skuId}` | GET | 商品详情页 |
| `/api/product/getBySkuId/{skuId}` | GET | 获取 SKU（Feign 用） |
| `/api/product/updateSkuSaleNum` | POST | 更新销量（Feign 用） |

**个性化推荐系统**：
- `RecommendServiceImpl`：基于用户行为的商品推荐服务
- 算法：加权兴趣画像 + 内容匹配
  - 浏览权重 1.0，收藏权重 3.0
  - 从用户行为 SKU 中提取 category3Id 和 brandId 构建兴趣画像
  - 按偏好分类/品牌查询候选商品，按销量排序取 TOP 20
- 首页逻辑：推荐商品（前） + 热销 TOP（后） → 去重合并返回
- Feign 依赖：`service-user-client`（调用 `getUserBehaviorSkuIds`）

**缓存策略**：
- 品牌列表：`@Cacheable(value = "brandList")`
- 分类树：`@Cacheable(value = "category", key = "'all'")`
- 一级分类：手动操作 Redis（key: `category:one`，TTL 7 天）

#### 4.6.2 service-user（用户服务）

**端口**：8512 | **数据库**：MySQL (db_spzx) | **缓存**：Redis

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `api/user/userInfo/register` | POST | 用户注册 |
| `api/user/userInfo/login` | POST | 用户登录 |
| `api/user/userInfo/auth/getCurrentUserInfo` | GET | 获取当前用户信息 |
| `api/user/sms/sendCode/{phone}` | GET | 发送短信验证码 |
| `api/user/region/findByParentCode/{code}` | GET | 查询地区 |
| `/api/user/userAddress/auth/findUserAddressList` | GET | 地址列表 |
| `/api/user/userAddress/getUserAddress/{id}` | GET | 获取地址（Feign 用） |
| `/api/user/userAddress/auth/save` | POST | 新增地址 |
| `/api/user/userAddress/auth/updateById` | PUT | 修改地址 |
| `/api/user/userAddress/auth/removeById/{id}` | DELETE | 删除地址 |

**认证机制**：
- 登录：MD5 密码比对 → UUID Token 存 Redis（key: `user:spzx:{token}`，30 天有效期）
- 注册：Redis 短信验证码校验 → 用户名唯一性检查 → MD5 加密保存
- 短信：4 位随机数字验证码，Redis 存储 5 分钟
- 注册成功后自动调用 `CouponService.assignNewUserCoupons()` 分配新用户优惠券

#### 用户行为内部接口 (UserBehaviorController)

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/user/userInfo/inner/getUserBehaviorSkuIds/{userId}` | GET | 获取用户浏览/收藏的 SKU 列表（Feign 内部调用） |

**返回格式**：`{ "browseSkuIds": [Long], "collectSkuIds": [Long] }`，浏览历史限 50 条，收藏全量返回。

#### AI 智能客服功能 (AiChatController)

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/user/ai/auth/chat` | GET (SSE) | AI 对话流式接口，返回 `text/event-stream` |
| `/api/user/ai/auth/history` | GET | 获取当前用户的对话历史 |

**核心组件**：
- `MiMoClient`：封装小米 MiMo API 的 SSE 流式调用，使用 JDK 17 HttpClient，零额外依赖
- `AiChatServiceImpl`：构建 System Prompt（电商平台知识）→ 从 Redis 加载对话历史 → 异步调用 MiMo → SSE 推送前端 → 保存对话到 Redis
- 对话历史存储：Redis List，key 为 `user:ai:chat:{userId}`，保留最近 10 轮，TTL 24 小时
- MiMo API 配置：`ai.mimo.*` 前缀，支持环境变量 `MIMO_API_KEY`

#### 用户收藏功能 (UserCollectController)

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/user/collect/auth/add/{skuId}` | GET | 添加收藏 |
| `/api/user/collect/auth/cancel/{skuId}` | GET | 取消收藏 |
| `/api/user/collect/auth/isCollected/{skuId}` | GET | 查询是否已收藏 |
| `/api/user/collect/auth/list` | GET | 获取收藏列表 |

**业务逻辑**：基于 `userId + skuId` 唯一键，添加前先检查是否已收藏（幂等），取消时采用逻辑删除（`is_deleted = id`）。

#### 用户浏览历史功能 (UserBrowseHistoryController)

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/user/browseHistory/auth/add/{skuId}` | GET | 添加浏览历史 |
| `/api/user/browseHistory/auth/list` | GET | 获取浏览历史列表 |

**业务逻辑**：添加时先删除已有的同用户同 SKU 记录（去重），再插入新记录，确保最新浏览排在最前。列表按 id 降序返回。

#### 优惠券功能 (CouponController)

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/user/coupon/newUserCoupons` | GET | 获取新用户优惠券模板（无需登录） |
| `/api/user/coupon/auth/list` | GET | 获取我的优惠券列表 |
| `/api/user/coupon/auth/{id}` | GET | 根据 ID 获取优惠券详情 |
| `/api/user/coupon/auth/claimNewUserCoupons` | POST | 领取新用户优惠券 |
| `/api/user/coupon/auth/checkClaimed` | GET | 检查是否已领取新用户优惠券 |
| `/api/user/coupon/inner/getUnusedByUserId/{userId}` | GET | 内部调用 - 获取用户未使用优惠券 |
| `/api/user/coupon/inner/getById/{id}` | GET | 内部调用 - 根据 ID 获取优惠券 |
| `/api/user/coupon/inner/useCoupon` | POST | 内部调用 - 使用优惠券 |

**优惠券类型**：满减券（`couponType=1`，减免 `amount` 元，门槛 `minAmount` 元）、折扣券（`couponType=2`，折扣 `discount` 折，门槛 `minAmount` 元）

**新用户优惠券流程**：注册时自动分配启用状态的新用户优惠券模板（最多 3 条），创建 `CouponUser` 记录。前端 spzx-hh5 提供 `CouponGiftPopup` 弹窗组件展示领取结果。

**内部调用接口**（`/inner/` 前缀）：供订单服务等其他微服务通过 Feign 调用，用于结算时获取可用优惠券和下单后核销优惠券。

#### 4.6.3 service-cart（购物车服务）

**端口**：8513 | **数据库**：无（纯 Redis）| **排除**：DataSourceAutoConfiguration

**数据存储**：Redis Hash
- Key: `user:cart:{userId}`
- Hash Key: `skuId`
- Hash Value: `CartInfo` JSON

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/order/cart/auth/addToCart/{skuId}/{skuNum}` | GET | 添加购物车 |
| `/api/order/cart/auth/cartList` | GET | 购物车列表 |
| `/api/order/cart/auth/deleteCart/{skuId}` | DELETE | 删除商品 |
| `/api/order/cart/auth/checkCart/{skuId}/{isChecked}` | GET | 勾选/取消 |
| `/api/order/cart/auth/allCheckCart/{isChecked}` | GET | 全选/全不选 |
| `/api/order/cart/auth/clearCart` | GET | 清空购物车 |
| `/api/order/cart/auth/getAllCkecked` | GET | 获取已选中项（Feign 用） |
| `/api/order/cart/auth/deleteChecked` | DELETE | 删除已选中项（Feign 用） |

**跨服务调用**：通过 `ProductFeignClient.getBySkuId()` 获取商品 SKU 信息

#### 4.6.4 service-order（订单服务）

**端口**：8514 | **数据库**：MySQL (db_spzx) | **缓存**：Redis

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/order/orderInfo/auth/trade` | GET | 确认下单页 |
| `/api/order/orderInfo/auth/submitOrder` | POST | 提交订单 |
| `/api/order/orderInfo/auth/{orderId}` | GET | 订单详情 |
| `/api/order/orderInfo/auth/buy/{skuId}` | GET | 立即购买 |
| `/api/order/orderInfo/auth/{page}/{limit}` | GET | 订单列表 |
| `/api/order/orderInfo/auth/getOrderInfoByOrderNo/{orderNo}` | GET | 按订单号查询（Feign 用） |
| `/api/order/orderInfo/auth/updateOrderStatusPayed/{orderNo}/{status}` | GET | 更新订单状态（Feign 用） |

**跨服务调用链**：
- `CartFeignClient.getAllCkecked()` → 获取选中购物项
- `ProductFeignClient.getBySkuId()` → 校验 SKU 和库存
- `UserFeignClient.getUserAddress()` → 获取收货地址
- `CartFeignClient.deleteChecked()` → 清空已选购物项

**订单状态流转**：
```
0(待付款) → 1(待发货) → 2(已发货) → 3(已完成)
    ↘ -1(已取消)
```

#### 4.6.5 service-pay（支付服务）

**端口**：8515 | **数据库**：MySQL (db_spzx) | **支付方式**：虚拟支付宝

**Controller 端点**：

| 路径 | 方法 | 说明 |
|------|------|------|
| `/api/order/alipay/submitAlipay/{orderNo}` | GET | 发起支付（返回收银台 HTML） |
| `/api/order/alipay/directPay/{orderNo}` | GET | 一键支付 |
| `/api/order/alipay/confirmVirtualPay/{orderNo}` | POST | 确认支付 |

**支付流程**：
1. 发起支付 → 保存 `payment_info` 记录 → 返回虚拟收银台 HTML
2. 确认支付 → 更新支付状态 → 调用 Feign 更新订单状态和商品销量

**跨服务调用**：
- `OrderFeignClient.getOrderInfoByOrderNo()` → 获取订单信息
- `OrderFeignClient.updateOrderStatus()` → 更新订单为已支付
- `ProductFeignClient.updateSkuSaleNum()` → 更新商品销量

---

### 4.7 spzx-service-client（Feign 客户端）

**角色**：定义微服务间远程调用的接口契约

| Feign Client | 目标服务 | 方法 |
|-------------|---------|------|
| **ProductFeignClient** | service-product | `getBySkuId(skuId)` → ProductSku, `updateSkuSaleNum(list)` → Result |
| **UserFeignClient** | service-user | `getUserAddress(id)` → UserAddress, `getUserBehaviorSkuIds(userId)` → Map\<String, List\<Long\>\> |
| **CartFeignClient** | service-cart | `getAllCkecked()` → List\<CartInfo\>, `deleteChecked()` → Result |
| **OrderFeignClient** | service-order | `getOrderInfoByOrderNo(orderNo)` → Result\<OrderInfo\>, `updateOrderStatus(orderNo, status)` → Result |

**安全设计**：Feign 接口路径不含 `/auth/` 段时无需认证（如 ProductFeignClient、UserFeignClient），含 `/auth/` 段时需携带 Token（如 CartFeignClient、OrderFeignClient）。

---

### 4.8 spzx-h5（H5 前端 — Clay 风格）

**端口**：5179 | **UI 风格**：Clay（粘土拟态）| **主题色**：暖棕色系（#C4956A）

**技术栈**：Vue 3 + TypeScript + Vite + Pinia + Vue Router + Vant 4 + Axios

**设计系统**：Aurora-Clay 设计体系
- CSS 变量前缀 `--aurora-*` 和 `--clay-*`
- 粘土拟态视觉风格，暖棕色/赤陶色/鼠尾草绿配色
- 自定义动画组件：`ClayButton`、`ClayCard`、`ClayInput`、`ClayTag`
- `useClayAnimation` 组合式函数提供 clayPress/clayBounce/claySlideUp 交互动效

**页面路由**：

| 路径 | 页面 | 认证要求 |
|------|------|----------|
| `/` | 首页（Home） | 否 |
| `/category` | 分类（Category） | 否 |
| `/product/list` | 商品列表 | 否 |
| `/product/:skuId` | 商品详情 | 否 |
| `/cart` | 购物车 | 是 |
| `/order/confirm` | 确认下单 | 是 |
| `/order/list` | 订单列表 | 是 |
| `/order/:orderNo` | 订单详情 | 是 |
| `/pay/:orderNo` | 支付 | 是 |
| `/login` | 登录 | 否 |
| `/register` | 注册 | 否 |
| `/profile` | 个人中心 | 是 |
| `/address` | 地址管理 | 是 |

**API 模块**：user, product, cart, order, address（共 5 个）

**状态管理**：user（登录/注册/用户信息）、cart（购物车）、trade（交易）

**布局结构**：顶部固定导航栏（品牌名 + 搜索框 + 导航链接），首页/分类/购物车/个人中心四个 Tab 页使用 `keep-alive` 缓存。

**代理配置**：`/api` → Gateway(:8500)，`/spzx-bucket` → MinIO(:9001)

---

### 4.9 spzx-hh5（H5 前端 — Glass 风格）

**端口**：5180 | **UI 风格**：Glass（玻璃拟态）| **主题色**：金色系（#CA8A04）

**技术栈**：Vue 3 + TypeScript + Vite + Pinia + Vue Router + Vant 4 + Axios

**设计系统**：Glass-Morphism 设计体系
- CSS 变量前缀 `--glass-*`
- 玻璃拟态视觉风格，半透明背景 + backdrop-filter 模糊效果
- 引入 Google Fonts（Nunito Sans + Rubik）
- `useGlassAnimation` 组合式函数提供 glassPress/glassBounce/glassSlideUp 交互动效

**与 spzx-h5 的差异**：

| 维度 | spzx-h5 (Clay) | spzx-hh5 (Glass) |
|------|----------------|-------------------|
| 设计风格 | 粘土拟态，实色背景 | 玻璃拟态，半透明背景 |
| 主题色 | 暖棕 #C4956A | 金色 #CA8A04 |
| 导航方式 | 顶部导航栏 | 底部 TabBar |
| 额外依赖 | — | @vant/area-data（地区数据） |
| 额外页面 | — | 收藏(Favorite)、浏览历史(BrowseHistory)、优惠券(Coupon) |
| 额外 API | — | favorite, browseHistory, coupon |
| 额外组件 | — | CouponGiftPopup（新用户优惠券弹窗）、FloatingAiButton（AI客服浮动按钮）、ChatPanel（聊天面板）、ChatMessage（消息气泡） |
| 额外工具 | — | mockOrder.ts（订单 Mock 工具） |
| 额外 Store | — | ai.ts（AI 聊天状态管理，含 localStorage 持久化） |
| 额外 Composable | — | useAiChat.ts（AI 聊天组合式函数） |

**独有页面路由**：

| 路径 | 页面 | 说明 |
|------|------|------|
| `/favorite` | 我的收藏 | 需认证 |
| `/browseHistory` | 浏览历史 | 需认证 |
| `/coupon` | 我的优惠券 | 需认证 |

**独有 API 模块**（除通用 5 个外）：
- `favorite.ts`：addCollect / cancelCollect / isCollected / getCollectList
- `browseHistory.ts`：addBrowseHistory / getBrowseHistoryList
- `coupon.ts`：getMyCoupons / getCouponById / getNewUserCouponTemplates / claimNewUserCoupons / checkCouponClaimed
- `ai.ts`：chatStream（SSE 流式对话，fetch + ReadableStream）/ fetchHistory（获取对话历史）

**AI 智能客服前端架构**：
- `FloatingAiButton`：右下角浮动金色按钮，带呼吸脉冲动画，登录/注册页自动隐藏
- `ChatPanel`：全屏聊天面板，底部弹出动画，包含欢迎页 + 快捷标签 + 消息列表 + 输入区
- `ChatMessage`：消息气泡组件，支持用户/AI/错误三种样式，AI 消息带打字光标动画
- `store/ai.ts`：Pinia Store，消息列表自动同步 localStorage（key: `spzx_ai_chat_messages`）
- `useAiChat.ts`：`sendMessage()` 组合式函数，串联 store 和 API
- 打开面板时自动从后端加载 Redis 中的历史对话，与本地 localStorage 合并

---

## 5. 关键类与函数说明

### 5.1 认证与上下文

| 类/方法 | 位置 | 说明 |
|---------|------|------|
| `AuthContextUtil.setUserInfo(UserInfo)` | common-util | 将C端用户信息存入当前线程 ThreadLocal |
| `AuthContextUtil.getUserInfo()` | common-util | 从 ThreadLocal 获取当前C端用户 |
| `AuthContextUtil.set(SysUser)` | common-util | 将后台管理员信息存入 ThreadLocal |
| `AuthContextUtil.get()` | common-util | 从 ThreadLocal 获取当前后台用户 |
| `AuthContextUtil.removeUserInfo()` | common-util | 清除 ThreadLocal（防内存泄漏） |
| `UserLoginAuthInterceptor.preHandle()` | common-service | 从 Redis 解析 Token，存入 AuthContextUtil |
| `UserTokenFeignInterceptor.apply()` | common-service | Feign 调用时透传 Token 请求头 |
| `AuthGlobalFilter.filter()` | gateway | 网关层认证校验，匹配 `/api/**/auth/**` |
| `LoginAuthInterceptor.preHandle()` | manager | 后台管理登录拦截，Token 存 Redis 30 分钟续期 |

### 5.2 核心业务逻辑

| 类/方法 | 位置 | 说明 |
|---------|------|------|
| `SysUserServiceImpl.login()` | manager | 后台登录：验证码校验 → MD5 → Token 存 Redis |
| `UserInfoServiceImpl.login()` | service-user | C端用户登录：MD5 校验 → Token 存 Redis（30 天） |
| `UserInfoServiceImpl.register()` | service-user | 用户注册：验证码校验 → 用户名唯一 → MD5 加密 |
| `CartServiceImpl.addToCart()` | service-cart | 添加购物车到 Redis Hash（Feign 获取 SKU 信息） |
| `OrderInfoServiceImpl.submitOrder()` | service-order | 提交订单：校验库存 → 获取地址 → 保存订单 → 清空购物车 |
| `OrderInfoServiceImpl.getTrade()` | service-order | 确认下单：获取选中购物项 → 计算总金额 |
| `PaymentInfoServiceImpl.updatePaymentStatus()` | service-pay | 更新支付状态 → 更新订单状态 → 更新商品销量 |
| `ProductServiceImpl.save()` | manager | 新增商品：级联保存 SPU + SKU + 详情图片 |
| `FileUploadServiceImpl.upload()` | manager | MinIO 文件上传 |
| `CategoryServiceImpl.exportData()` | manager | EasyExcel 分类导出 |
| `UserCollectServiceImpl.addCollect()` | service-user | 添加收藏（幂等） |
| `UserCollectServiceImpl.cancelCollect()` | service-user | 取消收藏（逻辑删除） |
| `UserBrowseHistoryServiceImpl.addHistory()` | service-user | 添加浏览历史（去重后插入） |
| `CouponServiceImpl.assignNewUserCoupons()` | service-user | 注册时分配新用户优惠券 |
| `CouponServiceImpl.useCoupon()` | service-user | 核销优惠券（更新状态+记录订单） |
| `RecommendServiceImpl.getRecommendProductSkuList()` | service-product | 个性化推荐：构建兴趣画像 → 匹配候选商品 → 打分排序 |
| `MiMoClient.chatStream()` | service-user | 封装 MiMo API SSE 流式调用（JDK HttpClient） |
| `AiChatServiceImpl.chat()` | service-user | AI 客服对话：System Prompt → Redis 历史 → 异步调用 MiMo → SSE 推送 |
| `UserBehaviorController.getUserBehaviorSkuIds()` | service-user | 内部接口：返回用户浏览/收藏 SKU 列表 |

### 5.3 工具与基础设施

| 类/方法 | 位置 | 说明 |
|---------|------|------|
| `MenuHelper.buildTree()` | manager | 扁平菜单列表 → 树形结构 |
| `LogAspect.doAroundAdvice()` | common-log | AOP 环绕通知，拦截 @Log 方法记录操作日志 |
| `ValidateCodeServiceImpl.generateValidateCode()` | manager | Hutool 生成图片验证码，存 Redis 5 分钟 |
| `OrderStatisticsTask.execute()` | manager | 定时统计前一天订单数据（每天凌晨 2 点） |
| `ExcelListener.invoke()` | manager | EasyExcel 分批导入（每 100 条批量插入） |
| `RedisConfig` | gateway / service-product | Redis 序列化配置（String Key + JSON Value） |

---

## 6. 依赖关系

### 6.1 Maven 模块依赖图

```
spzx-parent (父 POM)
    │
    ├── spzx-model ← 所有模块的公共依赖
    │
    ├── spzx-common
    │   ├── common-util ← 依赖 spzx-model
    │   ├── common-service ← 依赖 common-util, spzx-model
    │   └── common-log ← 依赖 common-util, spzx-model
    │
    ├── spzx-manager ← 依赖 common-log, common-service
    │
    ├── spzx-server-gateway ← 依赖 common-util, spzx-model
    │
    ├── spzx-service-client ← 依赖 spzx-model
    │   ├── service-product-client
    │   ├── service-user-client
    │   ├── service-cart-client
    │   └── service-order-client
    │
    └── spzx-service
        ├── service-product ← 依赖 spzx-manager, service-user-client, common-service
        ├── service-user ← 依赖 common-service
        ├── service-cart ← 依赖 service-product-client, common-service
        ├── service-order ← 依赖 service-cart-client, service-user-client, service-product-client, common-service
        └── service-pay ← 依赖 service-order-client, service-product-client, common-service
```

### 6.2 微服务间 Feign 调用关系

```
service-cart  ──Feign──>  service-product
                          (ProductFeignClient: 获取 SKU 信息)

service-product ──Feign──>  service-user
                          (UserFeignClient: 获取用户行为 SKU 数据，用于个性化推荐)

service-order ──Feign──>  service-cart
                          (CartFeignClient: 获取/删除已选购物项)

service-order ──Feign──>  service-user
                          (UserFeignClient: 获取收货地址)

service-order ──Feign──>  service-product
                          (ProductFeignClient: 校验 SKU 和库存)

service-pay   ──Feign──>  service-order
                          (OrderFeignClient: 获取/更新订单状态)

service-pay   ──Feign──>  service-product
                          (ProductFeignClient: 更新商品销量)
```

---

## 7. 数据库设计

### 7.1 数据库信息

- **数据库名**：`db_spzx`
- **MySQL 版本**：8.0.30
- **字符集**：utf8mb4
- **Schema 位置**：`src/main/resources/db_spzx.sql`
- **表数量**：约 34 张

### 7.2 核心表结构

#### 商品域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `category` | 商品分类（三级树） | id, name, image_url, parent_id, status, order_num |
| `brand` | 品牌 | id, name, logo |
| `category_brand` | 分类-品牌关联 | id, brand_id, category_id |
| `product` | 商品 SPU | id, name, brand_id, category1/2/3_id, status, audit_status |
| `product_sku` | 商品 SKU | id, sku_code, product_id, sale_price, stock_num, sale_num |
| `product_details` | 商品详情图片 | id, product_id, image_urls |
| `product_spec` | 商品规格模板 | id, spec_name, spec_value |
| `product_unit` | 计量单位 | id, name |

#### 用户域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `user_info` | C端用户 | id, username, password, nick_name, phone, open_id, status |
| `user_address` | 收货地址 | id, user_id, name, phone, province_code, city_code, district_code, address, is_default |

#### 订单域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `order_info` | 订单主表 | id, user_id, order_no, total_amount, order_status, receiver_name, receiver_phone, receiver_address |
| `order_item` | 订单明细 | id, order_id, sku_id, sku_name, sku_price, sku_num |
| `order_log` | 订单日志 | id, order_id, operate_user, process_status, note |
| `order_statistics` | 订单统计 | id, order_date, total_amount, total_num |

#### 支付域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `payment_info` | 支付记录 | id, user_id, order_no, pay_type, amount, payment_status |

#### 优惠券域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `coupon` | 优惠券模板 | id, coupon_name, coupon_type(1满减/2折扣), amount, discount, min_amount, start_time, end_time, status |
| `coupon_user` | 用户优惠券 | id, user_id, coupon_id, coupon_name, coupon_type, amount, discount, min_amount, use_status(0未用/1已用/2过期), use_time, order_id, start_time, end_time |

#### 用户行为域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `user_browse_history` | 用户浏览历史 | id, user_id, sku_id |
| `user_collect` | 用户收藏 | id, user_id, sku_id |

#### 系统管理域

| 表名 | 说明 | 核心字段 |
|------|------|----------|
| `sys_user` | 后台管理员 | id, user_name, password, name, phone, status |
| `sys_role` | 角色 | id, role_name, role_code |
| `sys_menu` | 菜单/权限 | id, parent_id, title, component, sort_value, status |
| `sys_role_user` | 角色-用户关联 | id, role_id, user_id |
| `sys_role_menu` | 角色-菜单关联 | id, role_id, menu_id |
| `sys_oper_log` | 操作日志 | id, title, method, business_type, oper_name, oper_url, status |

### 7.3 表关系

```
sys_user ──N:N──> sys_role ──N:N──> sys_menu
    (通过 sys_role_user 关联)    (通过 sys_role_menu 关联)

category ──自关联──> category (parent_id 三级树)
category ──N:N──> brand (通过 category_brand)

product ──1:N──> product_sku
product ──1:1──> product_details
product ──N:1──> brand
product ──N:1──> category (三级: category1/2/3_id)

order_info ──1:N──> order_item ──N:1──> product_sku
order_info ──1:N──> order_log
order_info ──1:1──> payment_info

user_info ──1:N──> user_address
user_info ──1:N──> order_info
user_info ──1:N──> user_browse_history ──N:1──> product_sku
user_info ──1:N──> user_collect ──N:1──> product_sku
user_info ──1:N──> coupon_user ──N:1──> coupon
user_info ──Redis──> cart_info (Hash 结构，非 MySQL)

coupon ──1:N──> coupon_user
coupon_user ──N:1──> order_info (使用时关联)
```

---

## 8. 认证与安全机制

### 8.1 双轨认证体系

项目存在两套独立的认证体系：

#### 后台管理认证（spzx-manager）

```
客户端请求 → LoginAuthInterceptor
    │
    ├── URL 在 noAuthUrls 中 → 放行
    │   (/admin/system/index/login, /admin/system/index/generateValidateCode)
    │
    ├── Header 获取 token → 空 → 返回 208
    │
    └── Redis 查询 user:login:{token}
        ├── 不存在 → 返回 208
        └── 存在 → AuthContextUtil.set(SysUser)
                    续期 30 分钟 → 放行
```

- **Token 存储**：Redis, key = `user:login:{UUID}`, TTL = 30 分钟
- **密码加密**：MD5
- **验证码**：Redis, key = `user:login:validatecode:{UUID}`, TTL = 5 分钟

#### C端用户认证（spzx-service + gateway）

```
客户端请求 → Gateway AuthGlobalFilter
    │
    ├── 路径不含 /auth/ → 直接放行（公开接口）
    │
    └── 路径含 /auth/ → Header 获取 token
        ├── 空 → 返回 208
        └── Redis 查询 user:spzx:{token}
            ├── 不存在 → 返回 208
            └── 存在 → 放行（UserInfo 在微服务拦截器中解析）
                        │
                        ▼
                   微服务 UserLoginAuthInterceptor
                        │
                        ├── 从 Header 获取 token
                        └── Redis 查询 user:spzx:{token} → AuthContextUtil.setUserInfo()
```

- **Token 存储**：Redis, key = `user:spzx:{UUID}`, TTL = 30 天
- **密码加密**：MD5
- **短信验证码**：Redis, key = `phone:code:{phone}`, TTL = 5 分钟

### 8.2 Feign 跨服务 Token 透传

`@EnableUserTokenFeignInterceptor` 注解激活 `UserTokenFeignInterceptor`，在 Feign 调用时自动将当前请求的 `token` 请求头传递到下游服务。

### 8.3 认证路径规则

| 路径模式 | 认证要求 | 说明 |
|---------|---------|------|
| `/admin/**` (除 noAuthUrls) | 后台管理 Token | LoginAuthInterceptor |
| `/api/**/auth/**` | C端用户 Token | 网关 AuthGlobalFilter + 微服务 UserLoginAuthInterceptor |
| `/api/product/**` (无 auth) | 无需认证 | 公开的商品查询接口 |
| `/api/user/**` (无 auth) | 无需认证 | 注册、登录、短信等公开接口 |

---

## 9. 项目运行方式

### 9.1 环境要求

| 组件 | 版本要求 |
|------|----------|
| JDK | 17+ |
| Maven | 3.6+ |
| Node.js | 16+ |
| MySQL | 8.0+ |
| Redis | 6.0+ |
| Nacos | 2.x |
| MinIO | 最新版 |

### 9.2 基础设施启动

```bash
# 1. 启动 MySQL，导入数据库
mysql -u root -p < src/main/resources/db_spzx.sql

# 2. 启动 Redis
redis-server

# 3. 启动 Nacos (端口 8848)
sh startup.sh -m standalone

# 4. 启动 MinIO (端口 9001)
minio server /data --console-address ":9001"
```

### 9.3 后端服务启动顺序

```bash
# 1. 构建所有模块
mvn clean install -DskipTests

# 2. 按顺序启动微服务
# (1) API 网关
cd spzx-server-gateway && mvn spring-boot:run    # 端口 8500

# (2) 商品服务
cd spzx-service/service-product && mvn spring-boot:run  # 端口 8511

# (3) 用户服务
cd spzx-service/service-user && mvn spring-boot:run     # 端口 8512

# (4) 购物车服务
cd spzx-service/service-cart && mvn spring-boot:run     # 端口 8513

# (5) 订单服务
cd spzx-service/service-order && mvn spring-boot:run    # 端口 8514

# (6) 支付服务
cd spzx-service/service-pay && mvn spring-boot:run      # 端口 8515

# (7) 后台管理服务（独立启动）
cd spzx-manager && mvn spring-boot:run                   # 端口 8501
```

### 9.4 前端项目启动

```bash
# spzx-h5 (Clay 风格)
cd spzx-h5
npm install
npm run dev    # 端口 5179，访问 http://localhost:5179

# spzx-hh5 (Glass 风格)
cd spzx-hh5
npm install
npm run dev    # 端口 5180，访问 http://localhost:5180
```

### 9.5 配置文件说明

各服务的配置文件位于 `src/main/resources/` 目录：

| 文件 | 说明 |
|------|------|
| `application.yml` | 主配置（激活 dev 环境） |
| `application-dev.yml` | 开发环境配置（端口、数据源、Redis、Nacos 等） |
| `application-alipay.yml` | 支付宝配置（仅 service-pay） |
| `mybatis-config.xml` | MyBatis 全局配置 |
| `logback-spring.xml` | 日志配置 |

**关键配置项**：

| 配置 | 值 | 说明 |
|------|-----|------|
| MySQL | `192.168.252.132:3306/db_spzx` | 数据库连接 |
| Redis | `192.168.252.132:6379` | 缓存/会话存储 |
| Nacos | `192.168.252.132:8848` | 注册中心 |
| MinIO | `192.168.252.132:9001` | 文件存储 |

---

## 10. 业务流程

### 10.1 用户注册/登录

```
[客户端]
    │
    ├── 发送验证码
    │   GET /api/user/sms/sendCode/{phone}
    │   → 生成 4 位随机码 → 存 Redis(5min) → 调用阿里云短信 API
    │
    ├── 注册
    │   POST /api/user/userInfo/register
    │   → 校验 Redis 验证码 → 检查用户名唯一 → MD5 加密 → 保存用户
    │
    └── 登录
        POST /api/user/userInfo/login
        → 查询用户 → MD5 校验 → 检查状态 → UUID Token → 存 Redis(30天) → 返回 Token
```

### 10.2 购物流程

```
[客户端]
    │
    ├── 浏览商品
    │   GET /api/product/{page}/{limit} → service-product → MySQL 查询
    │
    ├── 查看商品详情
    │   GET /api/product/sku/{skuId} → service-product → SKU + SPU + 规格映射 + 详情图
    │
    ├── 加入购物车
    │   GET /api/order/cart/auth/addToCart/{skuId}/{skuNum}
    │   → service-cart → Feign 调用商品服务获取 SKU 信息 → 存 Redis Hash
    │
    ├── 确认下单
    │   GET /api/order/orderInfo/auth/trade
    │   → service-order → Feign 获取选中购物项 → 计算总金额 → 返回 TradeVo
    │
    ├── 提交订单
    │   POST /api/order/orderInfo/auth/submitOrder
    │   → service-order
    │   → Feign 校验库存 → Feign 获取地址 → 保存订单 → Feign 清空购物车
    │
    └── 支付
        GET /api/order/alipay/submitAlipay/{orderNo}
        → service-pay → 保存支付记录 → 返回收银台 HTML
        POST /api/order/alipay/confirmVirtualPay/{orderNo}
        → 更新支付状态 → Feign 更新订单状态 → Feign 更新商品销量
```

### 10.3 后台商品管理

```
[管理后台]
    │
    ├── 登录
    │   POST /admin/system/index/login
    │   → 验证码校验 → MD5 → Token 存 Redis(30min)
    │
    ├── 分类管理
    │   GET /admin/product/category/findByParentId/{id}
    │   GET /admin/product/category/exportData → EasyExcel 导出
    │   POST /admin/product/category/importData → EasyExcel 导入
    │
    ├── 商品管理
    │   POST /admin/product/product/save
    │   → 保存 Product → 保存 ProductSku 列表 → 保存 ProductDetails
    │
    └── 审核/上下架
        GET /admin/product/product/updateAuditStatus/{id}/{status}
        GET /admin/product/product/updateStatus/{id}/{status}
```

### 10.4 RBAC 权限管理

```
管理员 ──N:N──> 角色 ──N:N──> 菜单/权限
(sys_user)   (sys_role)    (sys_menu)
     ↑              ↑
sys_role_user  sys_role_menu

登录后获取菜单:
  GET /admin/system/index/menus
  → 根据 userId 查询权限菜单 → buildTree() → 返回菜单树
```

### 10.5 优惠券业务流程

```
[新用户注册]
    │
    ├── 注册成功
    │   POST /api/user/userInfo/register
    │   → CouponService.assignNewUserCoupons()
    │   → 查询启用的新用户优惠券模板(最多3条)
    │   → 为用户逐一创建 CouponUser 记录
    │
    ├── 领取新用户优惠券（可选，手动触发）
    │   POST /api/user/coupon/auth/claimNewUserCoupons
    │   → 检查是否已领取 → 分配优惠券
    │
    ├── 查看我的优惠券
    │   GET /api/user/coupon/auth/list
    │   → 查询当前用户所有优惠券（按状态筛选）
    │
    └── 下单时使用优惠券
        GET /api/order/orderInfo/auth/trade
        → Feign 调用 CouponService.getUnusedByUserId() 获取可用优惠券
        → TradeVo.usableCouponList 返回前端选择
        → 提交订单后 Feign 调用 CouponService.useCoupon() 核销
```

### 10.6 收藏与浏览历史

```
[客户端]
    │
    ├── 浏览商品自动记录
    │   GET /api/user/browseHistory/auth/add/{skuId}
    │   → 去重（删除旧记录）→ 插入新记录
    │
    ├── 查看浏览历史
    │   GET /api/user/browseHistory/auth/list
    │   → 按 id 降序返回浏览记录
    │
    ├── 收藏商品
    │   GET /api/user/collect/auth/add/{skuId}
    │   → 幂等检查 → 插入收藏记录
    │
    ├── 取消收藏
    │   GET /api/user/collect/auth/cancel/{skuId}
    │   → 逻辑删除（is_deleted = id）
    │
    └── 查看收藏列表
        GET /api/user/collect/auth/list
        → 返回当前用户收藏的 SKU 列表
```

### 10.7 前端请求流程

```
[H5 客户端 (spzx-h5 / spzx-hh5)]
    │
    ├── Axios 请求拦截器
    │   → 自动附加 localStorage 中的 token 到请求头
    │
    ├── Vite 代理转发
    │   /api/** → http://localhost:8500 (Gateway)
    │   /spzx-bucket/** → http://192.168.252.132:9001 (MinIO)
    │
    ├── 响应拦截器
    │   → code=200 → 返回 data
    │   → code=208 → 清除 token，跳转 /login
    │   → 其他 → Promise.reject
    │
    └── 路由守卫
        → requiresAuth 路由检查 Pinia userStore.isLoggedIn
        → 未登录 → 跳转 /login?redirect=原路径
```

### 10.8 AI 智能客服流程

```
[spzx-hh5 前端]
    │
    ├── 用户点击右下角浮动客服按钮 (FloatingAiButton)
    │   → 检查登录状态 → 打开 ChatPanel
    │
    ├── ChatPanel 打开时
    │   → 从 localStorage 恢复聊天记录
    │   → 若本地无记录 → fetch /api/user/ai/auth/history 从 Redis 加载
    │
    ├── 用户发送消息
    │   → fetch /api/user/ai/auth/chat?message=xxx (GET SSE)
    │   → 后端 AiChatService.chat()
    │       ├── 从 Redis 加载最近 10 轮对话历史
    │       ├── 拼接 System Prompt + 历史 + 用户消息
    │       ├── 异步调用 MiMoClient.chatStream()
    │       │   → POST https://api.xiaomimimo.com/v1/chat/completions
    │       │   → model: mimo-v2-flash, stream: true
    │       ├── 逐 chunk 通过 SseEmitter 推送给前端
    │       └── 完成后保存对话到 Redis (user:ai:chat:{userId})
    │
    ├── 前端逐字渲染 AI 回复（打字光标效果）
    │
    └── 聊天记录持久化
        ├── localStorage: spzx_ai_chat_messages（永久）
        └── Redis: user:ai:chat:{userId}（24 小时过期）
```

### 10.9 首页个性化推荐流程

```
[首页请求 GET /api/product/index]
    │
    ├── 获取分类列表 + 热销 TOP 20（原有逻辑）
    │
    ├── 检查请求头 token
    │   ├── 无 token → 返回热销 TOP 20
    │   └── 有 token ↓
    │
    ├── 从 Redis 获取 userId (user:spzx:{token} → UserInfo)
    │
    ├── Feign 调用 service-user 获取用户行为数据
    │   → getUserBehaviorSkuIds(userId)
    │   → 返回 { browseSkuIds, collectSkuIds }
    │
    ├── 无行为数据 → 返回热销 TOP 20（兜底）
    │
    ├── 构建兴趣画像
    │   ├── 查询行为 SKU 的商品维度信息 (category3Id, brandId)
    │   ├── 分类权重：浏览×1.0 + 收藏×3.0
    │   └── 品牌权重：浏览×1.0 + 收藏×3.0
    │
    ├── 查询候选商品（匹配偏好分类/品牌，排除已收藏，限 100 条）
    │
    ├── 按销量排序取 TOP 20
    │
    └── 合并返回：推荐商品（前） + 热销 TOP（后） → 去重
```

---

> **文档生成时间**：2026-06-01
> **最后更新时间**：2026-06-10
> **文档版本**：v3.0
> **项目版本**：spzx-parent 1.0-SNAPSHOT
> **更新内容**：新增 AI 智能客服系统（MiMo API 集成 + SSE 流式对话 + 聊天记录持久化），新增首页个性化推荐系统（用户行为画像 + 内容匹配算法），新增 service-product → service-user Feign 调用，更新 service-product 依赖和启动类注解
