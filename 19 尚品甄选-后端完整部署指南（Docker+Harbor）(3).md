# 尚品甄选 - 后端完整部署指南（Docker + Harbor）

> 本文档覆盖：Harbor 私有镜像仓库部署、全部 7 个后端服务容器化、Docker Compose 统一编排、前端静态文件托管。
> 
> **修复记录**：
> - 2026-06-13：修复 7 个可执行子模块缺少 `spring-boot-maven-plugin` 的问题，现在 `java -jar` 可正常运行。
> - 2026-06-13：`docker-compose.yml` 中的基础中间件服务与 `E:\23-2025-2026-2\docker-compose.yml` 保持一致。
> - 2026-06-13：`spzx-manager` 服务添加 Nacos Discovery 依赖和配置，全部 7 个后端服务均已注册到 Nacos。
> - 2026-06-13：前端 `baseURL` 改为直接访问网关 `http://192.168.67.128:8500`，Nginx 仅用于托管前端静态文件，不再做反向代理。

---

## 目录

1. [部署架构](#1-部署架构)
2. [原始服务清单](#2-原始服务清单)
3. [项目结构](#3-项目结构)
4. [环境前置条件](#4-环境前置条件)
5. [Harbor 私有镜像仓库部署](#5-harbor-私有镜像仓库部署)
6. [Maven 打包修复](#6-maven-打包修复)
7. [后端服务 Docker 化](#7-后端服务-docker-化)
8. [配置修改](#8-配置修改)
9. [Maven 打包](#9-maven-打包)
10. [构建镜像并推送到 Harbor](#10-构建镜像并推送到-harbor)
11. [Docker Compose 统一编排](#11-docker-compose-统一编排)
12. [Nginx 静态文件托管](#12-nginx-静态文件托管)
13. [MySQL 数据库初始化](#13-mysql-数据库初始化)
14. [Nacos 配置导入](#14-nacos-配置导入)
15. [MinIO 初始化](#15-minio-初始化)
16. [前端部署](#16-前端部署)
17. [启动与验证](#17-启动与验证)
18. [服务访问地址汇总](#18-服务访问地址汇总)
19. [常见问题](#19-常见问题)

---

## 1. 部署架构

```
┌─────────────────────────────────────────────────────────────────────┐
│                           用户浏览器                                 │
│                                                                     │
│    http://192.168.67.128/  ──►  Nginx-spzx (80)                    │
│                              （仅托管前端静态文件）                   │
│                                                                     │
│    http://192.168.67.128:8500/api/xxx  ──►  Gateway (8500)         │
│                              （前端直接访问网关）                     │
│                                                                     │
│    http://192.168.67.128:8501/admin/xxx  ──►  Manager (8501)       │
│                              （后台管理直接访问）                     │
│                                                                     │
│    ┌──────────┐  ┌──────────┐  ┌──────────┐                       │
│    │ spzxmysql│  │redis_only│  │  nacos   │                       │
│    │ (3306)   │  │ (6379)   │  │(8848/9848)                       │
│    └──────────┘  └──────────┘  └──────────┘                       │
│                                                                     │
│    ┌──────────┐                                                     │
│    │  minio   │                                                     │
│    │(9001/9091)│                                                    │
│    └──────────┘                                                     │
└─────────────────────────────────────────────────────────────────────┘
```

**说明**：
- 所有后端服务（manager + gateway + 5 个业务服务）均注册到 Nacos。
- 前端直接访问网关 `http://192.168.67.128:8500`。
- Nginx 只用于托管前端静态文件，不做反向代理。

---

## 2. 原始服务清单

本部署方案严格基于以下实际使用的服务，未擅自增减：

### 2.1 基础中间件

| 服务 | 镜像 | 版本 | 容器名 | 端口 |
|------|------|------|--------|------|
| MySQL | mysql | 8.0.30 | spzxmysql | 3306:3306 |
| Redis | redis | 7.0.10 | redis_only | 6379:6379 |
| Nacos | nacos/nacos-server | v2.2.2 | nacos | 8848:8848 / 9848:9848 |
| MinIO | minio/minio | RELEASE.2025-04-22T22-12-26Z | minio | 9001:9000 / 9091:9090 |
| Nginx | nginx | latest | nginx-spzx | 80:80 |

### 2.2 自构建 Spring Boot 服务

| 服务 | artifactId | 容器名 | 端口 | 说明 |
|------|-----------|--------|------|------|
| 后台管理 | spzx-manager | spzx-manager | 8501:8501 | 注册到 Nacos |
| 服务网关 | spzx-server-gateway | spzx-gateway | 8500:8500 | 注册到 Nacos，路由转发 |
| 商品服务 | service-product | spzx-service-product | 8511 | 注册到 Nacos |
| 用户服务 | service-user | spzx-service-user | 8512 | 注册到 Nacos |
| 购物车服务 | service-cart | spzx-service-cart | 8513 | 注册到 Nacos |
| 订单服务 | service-order | spzx-service-order | 8514 | 注册到 Nacos |
| 支付服务 | service-pay | spzx-service-pay | 8515 | 注册到 Nacos |

---

## 3. 项目结构

```
E:\23-2025-2026-2\spzx-parent-1/
├── pom.xml                              # 父工程（已添加 pluginManagement）
├── spzx-common/
│   ├── common-log/
│   ├── common-service/                  # GlobalExceptionHandler 所在模块
│   ├── common-util/
│   └── pom.xml
├── spzx-manager/
│   ├── pom.xml                          # ✅ 已添加 spring-boot-maven-plugin + nacos-discovery
│   ├── Dockerfile
│   └── src/main/resources/
│       ├── application.yml
│       └── application-dev.yml
├── spzx-model/
│   └── pom.xml
├── spzx-server-gateway/
│   ├── pom.xml                          # ✅ 已添加 spring-boot-maven-plugin
│   ├── Dockerfile
│   └── src/main/resources/
│       ├── application.yml
│       └── application-dev.yml
├── spzx-service/
│   ├── pom.xml
│   ├── service-product/
│   │   ├── pom.xml                      # ✅ 已添加 spring-boot-maven-plugin
│   │   ├── Dockerfile
│   │   └── src/main/resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   ├── service-user/
│   │   ├── pom.xml                      # ✅ 已添加 spring-boot-maven-plugin
│   │   ├── Dockerfile
│   │   └── src/main/resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   ├── service-cart/
│   │   ├── pom.xml                      # ✅ 已添加 spring-boot-maven-plugin
│   │   ├── Dockerfile
│   │   └── src/main/resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   ├── service-order/
│   │   ├── pom.xml                      # ✅ 已添加 spring-boot-maven-plugin
│   │   ├── Dockerfile
│   │   └── src/main/resources/
│   │       ├── application.yml
│   │       └── application-dev.yml
│   └── service-pay/
│       ├── pom.xml                      # ✅ 已添加 spring-boot-maven-plugin
│       ├── Dockerfile
│       └── src/main/resources/
│           ├── application.yml
│           ├── application-dev.yml
│           └── application-alipay.yml
└── spzx-service-client/
    ├── service-cart-client/
    ├── service-order-client/
    ├── service-product-client/
    └── service-user-client/
```

---

## 4. 环境前置条件

### 4.1 开发机（构建镜像）

| 软件 | 版本要求 | 验证命令 |
|------|---------|---------|
| JDK | 17 | `java -version` |
| Maven | 3.8+ | `mvn -v` |
| Docker | 20.10+ | `docker --version` |
| Docker Compose | 2.0+ | `docker compose version` |
| Node.js | 18+ | `node -v` |

### 4.2 服务器（运行容器）

| 软件 | 版本要求 | 验证命令 |
|------|---------|---------|
| Linux 系统 | CentOS 7 / Ubuntu 20.04 等 | `uname -a` |
| Docker | 20.10+ | `docker --version` |
| Docker Compose | 2.0+ | `docker compose version` |

### 4.3 端口占用检查

部署前确保以下端口未被占用：

```shell
netstat -tlnp | grep -E ':80|:3306|:6379|:8848|:9848|:9001|:9091|:8500|:8501'
```

---

## 5. Harbor 私有镜像仓库部署

### 5.1 安装 Harbor

```shell
# 1. 下载 Harbor 安装包（在线版，体积小）
cd /opt
wget https://github.com/goharbor/harbor/releases/download/v2.8.4/harbor-online-installer-v2.8.4.tgz

# 2. 解压
tar -zxvf harbor-online-installer-v2.8.4.tgz
cd harbor

# 3. 复制配置文件模板
cp harbor.yml.tmpl harbor.yml

# 4. 修改配置（教学环境使用 HTTP，无需 HTTPS 证书）
vim harbor.yml
```

**harbor.yml 关键配置**：

```yaml
hostname: 192.168.67.128          # 你的服务器 IP

http:
  port: 85                        # Harbor 访问端口

# https 部分全部注释掉（教学环境不用 HTTPS）
# https:
#   port: 443
#   certificate: /your/certificate/path
#   private_key: /your/private/key/path

harbor_admin_password: Harbor12345  # 管理员密码

data_volume: /data/harbor           # 数据存储目录
```

```shell
# 5. 执行安装（会自动下载并启动 Harbor 所需的容器）
sh install.sh

# 6. 查看状态
docker compose -f docker-compose.yml ps

# 7. 访问 Harbor
# URL: http://192.168.67.128:85
# 账号: admin
# 密码: Harbor12345
```

### 5.2 配置 Docker 客户端信任 Harbor

**在开发机（构建镜像的机器）和服务器（运行容器的机器）上都要执行**：

```shell
# 编辑 Docker 守护进程配置
sudo vim /etc/docker/daemon.json
```

添加 `insecure-registries`（教学环境允许 HTTP 访问）：

```json
{
  "insecure-registries": ["192.168.67.128:85"]
}
```

```shell
# 重启 Docker
sudo systemctl daemon-reload
sudo systemctl restart docker

# 验证配置
docker info | grep -A 10 "Insecure Registries"
```

Windows Docker Desktop：
- Settings → Docker Engine → 添加 `"insecure-registries": ["192.168.67.128:85"]` → Apply & Restart

### 5.3 在 Harbor 中创建项目

1. 浏览器访问 `http://192.168.67.128:85/`
2. 登录：`admin` / `Harbor12345`
3. 点击 **"新建项目"**
4. 项目名称：`spzx`
5. 访问级别：**公开**（教学环境方便拉取，生产环境建议私有）

---

## 6. Maven 打包修复

### 6.1 问题说明

原项目 7 个可独立运行的 Spring Boot 子模块的 `pom.xml` 中**缺少 `spring-boot-maven-plugin`**，导致 `mvn package` 生成的 jar 包没有主类清单，无法通过 `java -jar` 运行，Docker 启动后立即退出。

### 6.2 修复方式

#### 6.2.1 父工程统一管理插件版本

**文件**：`spzx-parent-1/pom.xml`

在 `</dependencyManagement>` 后添加 `pluginManagement`：

```xml
  </dependencyManagement>

  <build>
    <pluginManagement>
      <plugins>
        <plugin>
          <groupId>org.springframework.boot</groupId>
          <artifactId>spring-boot-maven-plugin</artifactId>
        </plugin>
      </plugins>
    </pluginManagement>
  </build>

</project>
```

#### 6.2.2 7 个可执行子模块分别添加插件

以下每个子模块的 `pom.xml` 中，在 `</dependencies>` 后添加：

```xml
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

需要修改的文件清单：

1. `spzx-manager/pom.xml`
2. `spzx-server-gateway/pom.xml`
3. `spzx-service/service-product/pom.xml`
4. `spzx-service/service-user/pom.xml`
5. `spzx-service/service-cart/pom.xml`
6. `spzx-service/service-order/pom.xml`
7. `spzx-service/service-pay/pom.xml`

### 6.3 spzx-manager 添加 Nacos 服务注册

为了让 `spzx-manager` 也注册到 Nacos，需要：

#### ① 添加依赖

**文件**：`spzx-parent-1/spzx-manager/pom.xml`

在 `common-service` 依赖后添加：

```xml
<!-- nacos服务注册发现 -->
<dependency>
    <groupId>com.alibaba.cloud</groupId>
    <artifactId>spring-cloud-starter-alibaba-nacos-discovery</artifactId>
</dependency>
```

#### ② 添加 Nacos 注册配置

**文件**：`spzx-parent-1/spzx-manager/src/main/resources/application-dev.yml`

在 `spring` 下添加：

```yaml
spring:
  application:
    name: spzx-manager
  cloud:
    nacos:
      discovery:
        server-addr: 192.168.67.128:8848
```

### 6.4 修复验证

执行打包后，检查 jar 包的 MANIFEST.MF：

```shell
cd E:\23-2025-2026-2\spzx-parent-1\spzx-manager\target
jar xf spzx-manager-1.0-SNAPSHOT.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF | findstr "Main-Class Start-Class"
```

**预期输出**：

```text
Main-Class: org.springframework.boot.loader.JarLauncher
Start-Class: com.atguigu.spzx.manager.ManagerApplication
```

---

## 7. 后端服务 Docker 化

### 7.1 所有服务的 Dockerfile

以下 7 个 Dockerfile 已经过 Maven 打包验证，jar 文件名与 `pom.xml` 中的 `artifactId` 完全匹配。

#### ① 后台管理系统（spzx-manager）— 端口 8501

**文件路径**：`spzx-manager/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 后台管理系统"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/spzx-manager-1.0-SNAPSHOT.jar app.jar

EXPOSE 8501

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ② 服务网关（spzx-server-gateway）— 端口 8500

**文件路径**：`spzx-server-gateway/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 服务网关"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/spzx-server-gateway-1.0-SNAPSHOT.jar app.jar

EXPOSE 8500

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ③ 商品服务（service-product）— 端口 8511

**文件路径**：`spzx-service/service-product/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 商品服务"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/service-product-1.0-SNAPSHOT.jar app.jar

EXPOSE 8511

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ④ 用户服务（service-user）— 端口 8512

**文件路径**：`spzx-service/service-user/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 用户服务"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/service-user-1.0-SNAPSHOT.jar app.jar

EXPOSE 8512

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ⑤ 购物车服务（service-cart）— 端口 8513

**文件路径**：`spzx-service/service-cart/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 购物车服务"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/service-cart-1.0-SNAPSHOT.jar app.jar

EXPOSE 8513

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ⑥ 订单服务（service-order）— 端口 8514

**文件路径**：`spzx-service/service-order/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 订单服务"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/service-order-1.0-SNAPSHOT.jar app.jar

EXPOSE 8514

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

#### ⑦ 支付服务（service-pay）— 端口 8515

**文件路径**：`spzx-service/service-pay/Dockerfile`

```dockerfile
FROM eclipse-temurin:17-jre-alpine

LABEL maintainer="atguigu"
LABEL description="尚品甄选 - 支付服务"

ENV TZ=Asia/Shanghai
WORKDIR /app

COPY target/service-pay-1.0-SNAPSHOT.jar app.jar

EXPOSE 8515

ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

---

## 8. 配置修改

### 8.1 为什么要在打包前修改？

项目的 `application-dev.yml` 配置文件在 Maven 打包时会被**打进 jar 包**内部。

```
源代码中的 application-dev.yml
        ↓
    Maven package
        ↓
    被打包进 xxx.jar 内部
        ↓
    Docker build 生成镜像
        ↓
    配置就固化在镜像里了
```

**所以必须在 `mvn clean package` 之前修改好配置，否则镜像里的配置还是旧的。**

### 8.2 当前方案说明

本文档采用 **IP 地址访问中间件** 的方案：
- 后端服务部署在 Docker 容器中
- MySQL/Redis/Nacos 也是 Docker 容器，但端口映射到宿主机
- 后端服务通过 `192.168.67.128:3306`、`:6379`、`:8848` 访问中间件

> 此方案的优点是不需要修改地址为容器名，本地 IDEA 开发和 Docker 部署可以使用同一套配置。

### 8.3 需要修改的配置文件清单

以下文件中的中间件地址需要确认是否正确：

| 服务 | 文件路径 | 需要确认的内容 |
|------|---------|---------------|
| 服务网关 | `spzx-server-gateway/src/main/resources/application.yml` | Redis: `host: 192.168.67.128` |
| 服务网关 | `spzx-server-gateway/src/main/resources/application-dev.yml` | Nacos: `server-addr: 192.168.67.128:8848` |
| 后台管理 | `spzx-manager/src/main/resources/application-dev.yml` | MySQL、Redis、MinIO、Nacos |
| 商品服务 | `spzx-service/service-product/src/main/resources/application-dev.yml` | Nacos、Redis、MySQL |
| 用户服务 | `spzx-service/service-user/src/main/resources/application-dev.yml` | Nacos、MySQL、Redis |
| 购物车服务 | `spzx-service/service-cart/src/main/resources/application-dev.yml` | Nacos、Redis |
| 订单服务 | `spzx-service/service-order/src/main/resources/application-dev.yml` | Nacos、MySQL、Redis |
| 支付服务 | `spzx-service/service-pay/src/main/resources/application-dev.yml` | Nacos、MySQL、Redis |

### 8.4 中间件地址配置

| 中间件 | 地址 | 说明 |
|--------|------|------|
| MySQL | `192.168.67.128:3306` | 容器 `spzxmysql` 映射到宿主机 3306 端口 |
| Redis | `192.168.67.128:6379` | 容器 `redis_only` 映射到宿主机 6379 端口 |
| Nacos | `192.168.67.128:8848` | 容器 `nacos` 映射到宿主机 8848 端口 |
| MinIO | `http://192.168.67.128:9001` | 容器 `minio` 的 API 端口映射到宿主机 9001 |

### 8.5 配置示例

#### service-user 的 application-dev.yml

```yaml
server:
  port: 8512

spring:
  application:
    name: service-user
  cloud:
    nacos:
      discovery:
        server-addr: 192.168.67.128:8848
  datasource:
    type: com.zaxxer.hikari.HikariDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://192.168.67.128:3306/db_spzx?serverTimezone=UTC&characterEncoding=utf8&useUnicode=true&useSSL=true
    username: root
    password: 1234
  data:
    redis:
      host: 192.168.67.128
      port: 6379

mybatis:
  config-location: classpath:mybatis-config.xml
  mapper-locations: classpath:mapper/*/*.xml
```

### 8.6 不需要修改的配置

以下地址属于**外部访问地址**，保持 `192.168.67.128` 不变：

| 文件 | 配置 | 原因 |
|------|------|------|
| `service-pay/src/main/resources/application-alipay.yml` | `frontend_url: http://192.168.67.128` | 支付宝支付完成后跳转给用户浏览器访问 |

---

## 9. Maven 打包

### 9.1 前置条件

- JDK 17 已安装
- Maven 3.8+ 已安装
- 能正常执行 `mvn -v` 看到版本信息

### 9.2 执行打包

打开终端（Windows 下用 Git Bash 或 CMD），**进入父工程根目录**：

```shell
# 进入项目根目录
cd E:\23-2025-2026-2\spzx-parent-1

# 执行打包（跳过测试，加快构建速度）
mvn clean package -DskipTests
```

**打包成功标志**：

```text
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  24.807 s
```

### 9.3 打包后生成的 jar 文件位置

```text
spzx-parent-1/
├── spzx-manager/target/spzx-manager-1.0-SNAPSHOT.jar
├── spzx-server-gateway/target/spzx-server-gateway-1.0-SNAPSHOT.jar
└── spzx-service/
    ├── service-product/target/service-product-1.0-SNAPSHOT.jar
    ├── service-user/target/service-user-1.0-SNAPSHOT.jar
    ├── service-cart/target/service-cart-1.0-SNAPSHOT.jar
    ├── service-order/target/service-order-1.0-SNAPSHOT.jar
    └── service-pay/target/service-pay-1.0-SNAPSHOT.jar
```

### 9.4 验证 jar 可执行

```shell
cd spzx-manager/target
jar xf spzx-manager-1.0-SNAPSHOT.jar META-INF/MANIFEST.MF
cat META-INF/MANIFEST.MF | grep -E "Main-Class|Start-Class"
```

**预期输出**：

```text
Main-Class: org.springframework.boot.loader.JarLauncher
Start-Class: com.atguigu.spzx.manager.ManagerApplication
```

### 9.5 打包常见问题

**问题 1：`spzx-service-client/pom.xml` 报 "duplicate child module" 错误**

```text
[ERROR] 'modules.module[3]' specifies duplicate child module service-cart-client
```

**解决**：打开 `spzx-service-client/pom.xml`，删除重复的 `<module>service-cart-client</module>` 行，只保留一个。

**问题 2：打包时报 "编码 GBK 的不可映射字符"**

**解决**：在父工程 `pom.xml` 的 `<properties>` 中确认已添加：

```xml
<project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
```

**问题 3：Maven 下载依赖很慢**

**解决**：配置阿里云 Maven 镜像。打开 `~/.m2/settings.xml`（没有则创建），添加：

```xml
<mirrors>
    <mirror>
        <id>aliyun</id>
        <name>Aliyun Maven</name>
        <url>https://maven.aliyun.com/repository/public</url>
        <mirrorOf>central</mirrorOf>
    </mirror>
</mirrors>
```

---

## 10. 构建镜像并推送到 Harbor

### 10.1 批量构建脚本

在 **父工程根目录**（`spzx-parent-1/`）下创建文件 `build-and-push.sh`。

**文件内容**：

```shell
#!/bin/bash
# ============================================================
# build-and-push.sh
# 功能：批量构建所有服务的 Docker 镜像，并推送到 Harbor 私有仓库
# 执行位置：必须放在 spzx-parent-1/ 父工程根目录下执行
# 前置条件：已完成 mvn clean package -DskipTests 打包
# ============================================================

# Harbor 配置（根据你的实际环境修改）
HARBOR_IP="192.168.67.128:85"
HARBOR_PROJECT="spzx"
VERSION="1.0-SNAPSHOT"
HARBOR_USER="admin"
HARBOR_PASS="Harbor12345"

# Step 0: 登录 Harbor
echo "===== Step 0: 登录 Harbor ====="
docker login ${HARBOR_IP} -u ${HARBOR_USER} -p ${HARBOR_PASS}

if [ $? -ne 0 ]; then
    echo "[错误] Harbor 登录失败，请检查 IP、账号密码是否正确"
    exit 1
fi

# 服务列表：目录名:jar前缀
declare -a SERVICES=(
    "spzx-manager:spzx-manager"
    "spzx-server-gateway:spzx-server-gateway"
    "spzx-service/service-product:service-product"
    "spzx-service/service-user:service-user"
    "spzx-service/service-cart:service-cart"
    "spzx-service/service-order:service-order"
    "spzx-service/service-pay:service-pay"
)

TOTAL=${#SERVICES[@]}
CURRENT=0

# Step 1: 逐个构建并推送
echo ""
echo "===== Step 1: 开始构建并推送 ${TOTAL} 个服务 ====="

for service in "${SERVICES[@]}"; do
    IFS=':' read -r dir jar_prefix <<< "$service"
    image_name="${HARBOR_IP}/${HARBOR_PROJECT}/${jar_prefix}:${VERSION}"
    
    CURRENT=$((CURRENT + 1))
    echo ""
    echo "===== [${CURRENT}/${TOTAL}] 正在处理: ${jar_prefix} ====="
    echo "目录: ${dir}"
    echo "镜像: ${image_name}"
    
    cd "${dir}" || {
        echo "[错误] 无法进入目录: ${dir}"
        exit 1
    }
    
    echo "--> 构建镜像..."
    docker build -t "${image_name}" .
    
    if [ $? -ne 0 ]; then
        echo "[错误] ${jar_prefix} 镜像构建失败"
        exit 1
    fi
    
    echo "--> 推送镜像到 Harbor..."
    docker push "${image_name}"
    
    if [ $? -ne 0 ]; then
        echo "[错误] ${jar_prefix} 镜像推送失败"
        exit 1
    fi
    
    echo "[成功] ${image_name}"
    
    cd - > /dev/null || exit 1
done

echo ""
echo "============================================================"
echo "全部 ${TOTAL} 个服务构建并推送完成！"
echo "============================================================"
```

**执行脚本**：

```shell
cd E:\23-2025-2026-2\spzx-parent-1
chmod +x build-and-push.sh
./build-and-push.sh
```

**验证推送结果**：浏览器访问 `http://192.168.67.128:85/`，进入 `spzx` 项目，应能看到 7 个镜像。

---

## 11. Docker Compose 统一编排

### 11.1 准备部署目录

在服务器（`192.168.67.128`）上创建部署目录：

```shell
mkdir -p /opt/spzx-deploy
cd /opt/spzx-deploy
```

### 11.2 提前创建外部数据卷

`docker-compose.yml` 中的基础中间件 volumes 全部使用 `external: true`，因此启动前必须手动创建：

```shell
docker volume create redis-data
docker volume create redis-config
docker volume create nginx_conf
docker volume create nginx_logs
docker volume create nginx_html
docker volume create mysql_conf
docker volume create mysql_data
```

### 11.3 准备 Redis 配置文件

`redis_only` 服务启动时会读取 `/usr/local/etc/redis/redis.conf`，需要先把配置文件放入 `redis-config` 外部卷。

```shell
# 创建一个最小化的 redis.conf 并放入卷中
cat > /tmp/redis.conf << 'EOF'
bind 0.0.0.0
port 6379
daemonize no
appendonly yes
protected-mode no
EOF

# 使用临时容器把配置文件复制到外部卷
docker run --rm -v redis-config:/data -v /tmp/redis.conf:/tmp/redis.conf redis:7.0.10 cp /tmp/redis.conf /data/redis.conf
```

### 11.4 完整的 docker-compose.yml

**文件路径**：`/opt/spzx-deploy/docker-compose.yml`

```yaml
services:
  # ==================== 基础中间件（与 E:\23-2025-2026-2\docker-compose.yml 保持一致）====================
  nacos:
    container_name: nacos
    image: nacos/nacos-server:v2.2.2
    ports:
      - "8848:8848"
      - "9848:9848"
    environment:
      - MODE=standalone
    restart: unless-stopped

  minio:
    container_name: minio
    image: minio/minio:RELEASE.2025-04-22T22-12-26Z
    ports:
      - "9001:9000"
      - "9091:9090"
    environment:
      - MINIO_ROOT_USER=admin
      - MINIO_ROOT_PASSWORD=admin123456
    volumes:
      - /root/minio/data:/data
    command: server /data --console-address :9090
    restart: unless-stopped

  redis_only:
    container_name: redis_only
    image: redis:7.0.10
    ports:
      - "6379:6379"
    volumes:
      - redis-data:/data
      - redis-config:/usr/local/etc/redis
    command: redis-server /usr/local/etc/redis/redis.conf
    restart: unless-stopped

  nginx-spzx:
    container_name: nginx-spzx
    image: nginx:latest
    ports:
      - "80:80"
    volumes:
      - nginx_conf:/etc/nginx
      - nginx_logs:/var/log/nginx
      - nginx_html:/usr/share/nginx/html
    restart: unless-stopped

  spzxmysql:
    container_name: spzxmysql
    image: mysql:8.0.30
    ports:
      - "3306:3306"
    environment:
      - MYSQL_ROOT_PASSWORD=1234
    volumes:
      - mysql_conf:/etc/mysql
      - mysql_data:/var/lib/mysql
    restart: unless-stopped

  # ==================== 自构建后端服务 ====================
  manager:
    container_name: spzx-manager
    image: 192.168.67.128:85/spzx/spzx-manager:1.0-SNAPSHOT
    ports:
      - "8501:8501"
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - spzxmysql
      - redis_only
      - nacos

  gateway:
    container_name: spzx-gateway
    image: 192.168.67.128:85/spzx/spzx-server-gateway:1.0-SNAPSHOT
    ports:
      - "8500:8500"
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - redis_only

  service-product:
    container_name: spzx-service-product
    image: 192.168.67.128:85/spzx/service-product:1.0-SNAPSHOT
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - spzxmysql
      - redis_only
      - gateway

  service-user:
    container_name: spzx-service-user
    image: 192.168.67.128:85/spzx/service-user:1.0-SNAPSHOT
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - spzxmysql
      - redis_only
      - gateway

  service-cart:
    container_name: spzx-service-cart
    image: 192.168.67.128:85/spzx/service-cart:1.0-SNAPSHOT
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - redis_only
      - gateway

  service-order:
    container_name: spzx-service-order
    image: 192.168.67.128:85/spzx/service-order:1.0-SNAPSHOT
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - spzxmysql
      - redis_only
      - gateway

  service-pay:
    container_name: spzx-service-pay
    image: 192.168.67.128:85/spzx/service-pay:1.0-SNAPSHOT
    environment:
      TZ: Asia/Shanghai
      JAVA_OPTS: "-Xms256m -Xmx512m"
    restart: unless-stopped
    depends_on:
      - nacos
      - spzxmysql
      - redis_only
      - gateway

volumes:
  redis-data:
    external: true
  redis-config:
    external: true
  nginx_conf:
    external: true
  nginx_logs:
    external: true
  nginx_html:
    external: true
  mysql_conf:
    external: true
  mysql_data:
    external: true
```

### 11.5 docker-compose.yml 说明

- **基础中间件服务**（nacos、minio、redis_only、nginx-spzx、spzxmysql）与 `E:\23-2025-2026-2\docker-compose.yml` 保持完全一致。
- **自构建后端服务**附加在后，镜像均来自 Harbor `192.168.67.128:85/spzx/...`。
- 后端服务访问中间件使用**宿主机 IP 地址**（如 `192.168.67.128:3306`），不依赖容器名。
- 所有后端服务均注册到 Nacos `192.168.67.128:8848`。
- 没有使用 `healthcheck` 和 `condition: service_healthy`，依赖关系使用简单的 `depends_on`。

---

## 12. Nginx 静态文件托管

### 12.1 配置文件位置

由于 `nginx-spzx` 使用 `nginx_conf` 外部卷挂载 `/etc/nginx`，因此 Nginx 配置文件必须提前放入该卷中。

当前方案下，Nginx **只托管前端静态文件**，不做反向代理。

```shell
# 创建 Nginx 配置目录并放入配置文件
docker run --rm -v nginx_conf:/etc/nginx nginx:latest mkdir -p /etc/nginx/conf.d

# 复制 default.conf 到外部卷
cat > /tmp/default.conf << 'EOF'
server {
    listen       80;
    server_name  localhost;
    charset utf-8;

    # 前端静态文件
    location / {
        root   /usr/share/nginx/html;
        index  index.html;
        try_files $uri $uri/ /index.html;
    }

    error_page   500 502 503 504  /50x.html;
    location = /50x.html {
        root   /usr/share/nginx/html;
    }
}
EOF

# 将配置文件写入 nginx_conf 外部卷
docker run --rm -v nginx_conf:/etc/nginx -v /tmp/default.conf:/tmp/default.conf nginx:latest cp /tmp/default.conf /etc/nginx/conf.d/default.conf
```

---

## 13. MySQL 数据库初始化

### 13.1 启动 MySQL 容器

```shell
cd /opt/spzx-deploy
docker compose up -d spzxmysql
```

### 13.2 导入数据库脚本

将项目提供的 `db_spzx.sql` 复制到服务器，然后导入：

```shell
# 复制 SQL 文件到 /tmp
cp db_spzx.sql /tmp/db_spzx.sql

# 使用临时容器导入数据
docker run --rm -v /tmp/db_spzx.sql:/tmp/db_spzx.sql --network host mysql:8.0.30 \
  mysql -h192.168.67.128 -uroot -p1234 < /tmp/db_spzx.sql
```

> 注意：如果 SQL 文件中没有创建数据库，需要先创建：
> ```sql
> CREATE DATABASE IF NOT EXISTS db_spzx DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
> ```

### 13.3 允许 root 远程访问

```shell
docker run --rm --network host mysql:8.0.30 \
  mysql -h192.168.67.128 -uroot -p1234 -e "CREATE USER IF NOT EXISTS 'root'@'%' IDENTIFIED BY '1234'; GRANT ALL PRIVILEGES ON *.* TO 'root'@'%' WITH GRANT OPTION; FLUSH PRIVILEGES;"
```

---

## 14. Nacos 配置导入

### 14.1 启动 Nacos 容器

```shell
cd /opt/spzx-deploy
docker compose up -d nacos
```

### 14.2 登录 Nacos 控制台

浏览器访问：`http://192.168.67.128:8848/nacos`

默认账号密码：`nacos` / `nacos`

### 14.3 导入微服务配置

如果项目提供了 Nacos 配置文件（如 `nacos_config_export.zip`）：

1. 进入 **配置管理 → 配置列表**
2. 点击右上角 **"导入配置"**
3. 选择配置文件上传

如果没有提供导出文件，需要手动创建每个服务的配置。

### 14.4 手动创建 service-user-dev.yml

进入 **配置管理 → 配置列表 → 创建配置**：

- Data ID：`service-user-dev.yml`
- Group：`DEFAULT_GROUP`
- 配置格式：`YAML`
- 配置内容：

```yaml
server:
  port: 8512

spring:
  application:
    name: service-user
  cloud:
    nacos:
      discovery:
        server-addr: 192.168.67.128:8848
  datasource:
    type: com.zaxxer.hikari.HikariDataSource
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://192.168.67.128:3306/db_spzx?serverTimezone=UTC&characterEncoding=utf8&useUnicode=true&useSSL=true
    username: root
    password: 1234
  data:
    redis:
      host: 192.168.67.128
      port: 6379

mybatis:
  config-location: classpath:mybatis-config.xml
  mapper-locations: classpath:mapper/*/*.xml
```

### 14.5 其他服务配置

| 服务 | Data ID | 端口 |
|------|---------|------|
| service-user | service-user-dev.yml | 8512 |
| service-product | service-product-dev.yml | 8511 |
| service-cart | service-cart-dev.yml | 8513 |
| service-order | service-order-dev.yml | 8514 |
| service-pay | service-pay-dev.yml | 8515 |
| spzx-server-gateway | spzx-server-gateway-dev.yml | 8500 |
| spzx-manager | spzx-manager-dev.yml | 8501 |

> **重要**：如果服务从本地 `application-dev.yml` 加载配置，则不需要在 Nacos 中创建；如果从 Nacos 加载，则必须在 Nacos 中创建对应的 Data ID。

### 14.6 Nacos 配置持久化提醒

当前 `docker-compose.yml` 中的 Nacos 没有配置外部 MySQL 持久化，**Nacos 容器重启后，手动添加的配置会丢失**。

**建议**：每次修改 Nacos 配置后，在 Nacos 控制台 → 配置列表 → 选中配置 → 导出备份。

---

## 15. MinIO 初始化

### 15.1 启动 MinIO 容器

```shell
cd /opt/spzx-deploy
docker compose up -d minio
```

### 15.2 登录 MinIO 控制台

浏览器访问：`http://192.168.67.128:9091`

账号：`admin`
密码：`admin123456`

### 15.3 创建 bucket

1. 点击左侧 **Buckets**
2. 点击 **Create Bucket**
3. 输入名称：`spzx-bucket`
4. 点击 **Create Bucket**

### 15.4 配置 bucket 访问权限

1. 进入 `spzx-bucket` 详情
2. 点击 **Access Policy**
3. 选择 **Public**
4. 点击 **Save**

---

## 16. 前端部署

### 16.1 修改前端 baseURL

**文件**：`spzx-h5-vue3/src/utils/config.js`

当前已改为直接访问网关：

```javascript
const defaultConfig = {
  apiBaseUrl: 'http://192.168.67.128:8500', // 生产环境直接访问网关
}
```

### 16.2 本地开发说明

本地开发时，可以临时改回空字符串，使用 Vite 代理：

```javascript
const defaultConfig = {
  apiBaseUrl: '', // 本地开发走 Vite 代理
}
```

`vite.config.js` 中配置：

```javascript
server: {
  proxy: {
    '/api': {
      target: 'http://192.168.67.128:8500',
      changeOrigin: true
    }
  }
}
```

### 16.3 生产环境打包

```shell
cd E:\23-2025-2026-2\spzx-h5-vue3
npm run build
```

### 16.4 部署到服务器

```shell
# 将 dist/ 目录下的所有文件复制到服务器
scp -r dist/* root@192.168.67.128:/tmp/spzx-html/

# 在服务器上，将文件复制到 nginx_html 外部卷
docker run --rm -v nginx_html:/usr/share/nginx/html -v /tmp/spzx-html:/tmp/html nginx:latest cp -r /tmp/html/* /usr/share/nginx/html/
```

---

## 17. 启动与验证

### 17.1 分阶段启动（推荐）

```shell
cd /opt/spzx-deploy

# 第一阶段：启动基础中间件
docker compose up -d nacos spzxmysql redis_only minio

# 等待 30-60 秒，确认中间件都启动成功
docker compose ps

# 第二阶段：启动 gateway 和 manager
docker compose up -d gateway manager

# 第三阶段：启动业务微服务
docker compose up -d service-product service-user service-cart service-order service-pay

# 第四阶段：启动 Nginx（托管前端静态文件）
docker compose up -d nginx-spzx
```

### 17.2 一键启动

如果已经确认基础环境没问题，可以直接：

```shell
cd /opt/spzx-deploy

# 拉取最新镜像
docker compose pull

# 启动所有服务
docker compose up -d

# 查看状态
docker compose ps
```

### 17.3 验证清单

| 验证项 | 命令/操作 | 预期结果 |
|--------|----------|---------|
| Harbor | `http://192.168.67.128:85/` | 登录页面，能看到 7 个镜像 |
| Nacos | `http://192.168.67.128:8848/nacos` | 服务列表显示 7 个服务 |
| 网关直连 | `curl http://192.168.67.128:8500/api/product/index` | 返回商品 JSON 数据 |
| 后台管理 | `curl http://192.168.67.128:8501/admin/system/index/login` | 返回后台登录 JSON |
| 前端页面 | `http://192.168.67.128/` | 首页正常显示 |

### 17.4 Nacos 服务列表检查

```shell
curl "http://192.168.67.128:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=10"
```

**预期能看到的服务名**：

```text
spzx-manager
spzx-server-gateway
service-product
service-user
service-cart
service-order
service-pay
```

---

## 18. 服务访问地址汇总

| 服务 | 访问地址 | 说明 |
|------|---------|------|
| 前端 H5 | `http://192.168.67.128/` | Nginx 托管静态文件 |
| 前台 API | `http://192.168.67.128:8500/api/xxx` | 前端直接访问网关 |
| 后台管理 | `http://192.168.67.128:8501/admin/xxx` | 直接访问 manager |
| Nacos | `http://192.168.67.128:8848/nacos` | 服务注册与配置中心 |
| MinIO 控制台 | `http://192.168.67.128:9091` | MinIO 管理界面 |
| MinIO API | `http://192.168.67.128:9001` | 文件上传下载接口 |
| Harbor | `http://192.168.67.128:85` | 镜像仓库 |

---

## 19. 常见问题

### Q1: 容器启动后马上退出，`docker logs` 显示 "no main manifest attribute"

**原因**：jar 包缺少 `spring-boot-maven-plugin`，没有主类清单。

**解决**：
1. 按本文档第 6 节在 7 个子模块 pom.xml 中添加插件
2. 重新执行 `mvn clean package -DskipTests`
3. 重新构建并推送镜像
4. 服务器上重新拉取启动

### Q2: 启动时报 "volume not found"

**原因**：`docker-compose.yml` 中的 volumes 使用了 `external: true`，但没有提前创建。

**解决**：按本文档 11.2 节提前创建 7 个外部卷。

### Q3: `redis_only` 启动失败，日志显示 "Can't open the redis config file"

**原因**：`redis-config` 外部卷中没有 `redis.conf` 文件。

**解决**：按本文档 11.3 节生成并复制 `redis.conf` 到 `redis-config` 卷中。

### Q4: `nginx-spzx` 启动后访问 502/404

**原因**：`nginx_conf` 外部卷中没有 `conf.d/default.conf` 配置文件。

**解决**：按本文档 12.1 节创建并复制 Nginx 配置文件。

### Q5: 服务注册到 Nacos 失败，日志显示 "Client not connected, current status:STARTING"

**原因**：Nacos 2.x 客户端通过 gRPC 连接，9848 端口未暴露或被防火墙阻止。

**解决**：
1. 确认 `nacos` 服务暴露了 8848 和 9848
2. 确认服务器防火墙开放了 8848 和 9848
3. 确认服务配置中的 `server-addr` 是 `192.168.67.128:8848`

### Q6: 服务报 "Connection refused" 连不上 MySQL/Redis/Nacos

**原因**：
1. 中间件容器未启动
2. 防火墙未开放对应端口
3. 配置文件中地址错误

**解决**：
- 确认 MySQL/Redis/Nacos 容器已启动：`docker compose ps`
- 开放防火墙端口：
  ```shell
  sudo firewall-cmd --add-port=3306/tcp --permanent
  sudo firewall-cmd --add-port=6379/tcp --permanent
  sudo firewall-cmd --add-port=8848/tcp --permanent
  sudo firewall-cmd --add-port=9848/tcp --permanent
  sudo firewall-cmd --reload
  ```
- 确认配置文件中地址为 `192.168.67.128`

### Q7: 前端页面能打开但数据加载不出来

**排查步骤**：
1. 浏览器 F12 → Network，看请求 URL 是否为 `http://192.168.67.128:8500/api/xxx`
2. 如果是 timeout：检查网络、防火墙、网关是否启动
3. 如果是 502/503：对应业务服务未注册到 Nacos
4. 如果是 CORS：检查 gateway 的 `globalcors` 配置是否正确

### Q8: Nacos 重启后配置丢失

**原因**：Nacos 没有配置外部 MySQL 持久化。

**解决**：
1. 每次修改配置后在 Nacos 控制台导出备份
2. 或配置 Nacos 外部 MySQL 持久化（见下方扩展）

### Q9: 如何更新后端代码并重新部署？

```shell
# 1. 开发机上修改代码，重新打包
mvn clean package -DskipTests

# 2. 重新构建并推送镜像
./build-and-push.sh

# 3. 服务器上拉取新镜像并重启
cd /opt/spzx-deploy
docker compose pull service-user
docker compose up -d service-user

# 或者重启所有服务
docker compose pull
docker compose up -d
```

---

## 附录 A：Nacos 外部 MySQL 持久化（可选）

如果需要 Nacos 配置持久化，可以在 `docker-compose.yml` 的 `nacos` 服务中增加环境变量：

```yaml
  nacos:
    container_name: nacos
    image: nacos/nacos-server:v2.2.2
    ports:
      - "8848:8848"
      - "9848:9848"
    environment:
      - MODE=standalone
      - SPRING_DATASOURCE_PLATFORM=mysql
      - MYSQL_SERVICE_HOST=192.168.67.128
      - MYSQL_SERVICE_DB_NAME=nacos
      - MYSQL_SERVICE_PORT=3306
      - MYSQL_SERVICE_USER=root
      - MYSQL_SERVICE_PASSWORD=1234
    restart: unless-stopped
```

同时需要在 MySQL 中提前导入 Nacos 的初始化 SQL：

```shell
# 下载 Nacos 初始化 SQL
wget https://raw.githubusercontent.com/alibaba/nacos/develop/distribution/conf/mysql-schema.sql -O /tmp/nacos-mysql-schema.sql

# 创建 nacos 数据库并导入
docker run --rm -v /tmp/nacos-mysql-schema.sql:/tmp/nacos-mysql-schema.sql --network host mysql:8.0.30 \
  sh -c "mysql -h192.168.67.128 -uroot -p1234 -e 'CREATE DATABASE IF NOT EXISTS nacos;' && mysql -h192.168.67.128 -uroot -p1234 nacos < /tmp/nacos-mysql-schema.sql"
```

---

## 附录 B：常用运维命令速查

```shell
# 查看所有容器状态
docker compose ps

# 查看实时日志
docker compose logs -f spzx-gateway

# 重启单个服务
docker compose restart service-user

# 停止所有服务（保留数据）
docker compose stop

# 启动所有服务
docker compose start

# 停止并删除容器（保留外部卷数据）
docker compose down

# 停止并删除容器 + 清空所有数据（危险！）
docker compose down -v

# 进入容器内部排查
docker compose exec service-user sh

# 查看 Nacos 注册的服务
curl "http://192.168.67.128:8848/nacos/v1/ns/service/list?pageNo=1&pageSize=10"
```
