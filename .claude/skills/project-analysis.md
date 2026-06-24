---
name: project-analysis
description: 分析 spzx-parent 微服务电商平台的项目结构、模块依赖、技术栈和业务领域
---

# 项目分析 Skill

对 spzx-parent 项目进行全面分析，包括：

## 1. 项目结构分析
- 扫描所有 Maven 模块及其依赖关系
- 分析每个模块的职责（gateway / manager / service-*）
- 检查模块间调用关系（Feign 客户端）

## 2. 技术栈分析
- 核心框架版本（Spring Boot / Spring Cloud / Spring Cloud Alibaba）
- 中间件配置（Nacos / Redis / MySQL / MinIO）
- 依赖版本和兼容性

## 3. 业务领域分析
- 商品模块：品牌、分类、SPU/SKU、属性/规格
- 订单模块：订单信息、订单项、支付记录
- 用户模块：用户信息、地址、浏览历史、收藏
- 营销模块：优惠券
- 系统管理：RBAC 权限、操作日志

## 4. 数据库分析
- 分析 `src/main/resources/db_spzx.sql` 中的表结构
- 检查表间关系和索引
- 识别核心业务表

## 5. 配置分析
- 检查各模块的 `application-dev.yml` 配置
- 端口分配和路由规则
- 数据源和缓存配置

## 使用方式

直接输入 `/project-analysis` 即可触发分析。支持指定分析范围：
- 完整分析：`/project-analysis`
- 指定模块：`/project-analysis service-order`
- 指定领域：`/project-analysis --domain=order`
