# spzx-parent 项目说明

## 项目概览
尚硅谷 Java 微服务电商平台后端，基于 Spring Boot 3.0.5 + Spring Cloud 2022 + Spring Cloud Alibaba。

## 模块结构
```
spzx-parent/
├── spzx-server-gateway/    # API 网关 (端口 8500)
├── spzx-manager/           # 后台管理服务 (端口 8501)
├── spzx-model/             # 公共实体/DTO/VO
├── spzx-common/            # 公共工具库
│   ├── common-util/        # 工具类 (AuthContextUtil, HttpUtils, Minio)
│   ├── common-service/     # 服务层公共 (异常处理, 拦截器, Feign token)
│   └── common-log/         # AOP 操作日志
├── spzx-service/           # 微服务集群
│   ├── service-product/    # 商品服务 (端口 8511)
│   ├── service-user/       # 用户服务 (端口 8512)
│   ├── service-cart/       # 购物车服务 (端口 8513)
│   └── service-order/      # 订单服务 (端口 8514)
└── spzx-service-client/    # Feign 客户端接口
    ├── service-product-client/
    ├── service-user-client/
    └── service-cart-client/
```

## 技术栈
- Java 17, Maven 多模块
- Spring Boot 3.0.5, Spring Cloud 2022.0.2
- Nacos (注册中心), Sentinel (限流)
- MySQL 8.0.30, MyBatis 3.0.1, PageHelper
- Redis (会话/购物车), MinIO (文件存储)
- 支付宝 SDK, Knife4j (API 文档), EasyExcel

## 服务间调用
- order → product (查商品 SKU)
- order → user (查收货地址)
- order → cart (获取/删除购物车)

## 认证机制
- 后台管理: Token 存 Redis, LoginAuthInterceptor 拦截
- H5 用户端: Token 前缀 `user:spzx:`, 网关层 AuthGlobalFilter 鉴权

## 数据库
- 数据库名: `db_spzx`
- 约 30 张表，覆盖商品/订单/用户/营销/系统管理
- Schema 位于 `src/main/resources/db_spzx.sql`
