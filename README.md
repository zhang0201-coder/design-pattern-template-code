# design-pattern-template-code

模板方法登录示例 + XXL-Job 定时任务示例 + MyBatis-Plus / Redis / JWT 用户 CRUD + Vue 管理端。

## 项目结构

| 目录 | 说明 |
|------|------|
| `template-pattern/` | Spring Boot 后端（登录模板、用户 CRUD、XXL-Job 执行器） |
| `vue/` | Vue 3 管理端 |
| `sql/` | 数据库初始化脚本 |
| `deploy/` | Nginx 反向代理配置 |
| `Jenkinsfile` | CI/CD 流水线（编译、Docker 部署、前端发布） |

## 环境准备

1. MySQL 8、Redis
2. JDK 21、Maven 3.9+
3. Node.js 18+（本地开发前端）
4. Docker（部署 XXL-Job Admin 与后端容器时可选）
5. **XXL-Job Admin**（调度中心，需单独部署，见下文）

## 初始化数据库

执行业务库脚本：

```bash
mysql -u root -p < sql/init.sql
```

若使用 Docker 部署 XXL-Job Admin，还需初始化调度库（见 [XXL-Job Admin 部署](#xxl-job-admin-部署)）。

## 后端

### 配置文件

- `template-pattern/src/main/resources/application.yaml`（公共，含 XXL-Job 执行器配置）
- `application-local.yaml`（本地，默认激活）
- `application-prod.yaml`（生产）

本地默认：

- MySQL: `localhost:3306` / `design_pattern` / `root` / `root`
- Redis: `localhost:6379`
- 端口: `9999`
- XXL-Job 执行器端口: `9998`

### 启动

```bash
mvn -pl template-pattern -am spring-boot:run
# 或指定环境
mvn -pl template-pattern -am spring-boot:run -Dspring-boot.run.profiles=prod
```

演示账号（非黑名单）：`234567` / `123456`  
黑名单账号：`123456`（登录会被拦截）

手机号登录（loginType=2）：

- 演示手机号：`13800138001`（对应账号 `234567`）
- 点击「获取验证码」后，本地环境会在提示中显示 6 位验证码（`sms.expose-code=true`）
- 验证码 5 分钟内有效，60 秒内不可重复发送

## 定时任务（XXL-Job）

本项目通过 [XXL-Job](https://github.com/xuxueli/xxl-job) 演示分布式定时任务。**调度中心（xxl-job-admin）与业务应用分离**：Admin 负责 Cron 配置与触发，本应用作为**执行器（Executor）**注册到 Admin 并执行 JobHandler。

### 代码说明

| 文件 | 作用 |
|------|------|
| `com.zhang.config.XxlJobConfig` | 注册 `XxlJobSpringExecutor`，连接 Admin |
| `com.zhang.xxl_job.TestJobHandler` | 示例 Job，`@XxlJob("demoJobHandler")` |

示例 Handler 会循环打印 10 条日志，便于在 Admin 控制台或 `logs/xxl-job` 中确认执行成功。

### 执行器配置（application.yaml）

```yaml
xxl:
  job:
    admin:
      addresses: http://127.0.0.1:8080/xxl-job-admin   # 改为你的 Admin 地址
    executor:
      appname: spring-boot-executor                     # 执行器 AppName，与 Admin 中一致
      port: 9998                                        # 执行器 Netty 端口，勿与 9999 冲突
      logpath: logs/xxl-job
    accessToken: default_token                          # 与 Admin 中 accessToken 保持一致
```

本地开发时请将 `admin.addresses` 改为本机或可访问的 Admin 地址；生产环境在 `application-prod.yaml` 中覆盖亦可。

### 在 Admin 中配置任务

1. 启动 **xxl-job-admin** 与本项目后端（执行器会自动注册）。
2. 登录 Admin 控制台（默认账号 `admin` / `123456`）。
3. **执行器管理**：确认存在 AppName 为 `spring-boot-executor` 的执行器（自动注册或手动新增）。
4. **任务管理** → 新增：
   - 执行器：`spring-boot-executor`
   - JobHandler：`demoJobHandler`（与 `@XxlJob` 注解值一致）
   - Cron：如 `0/30 * * * * ?`（每 30 秒一次，仅用于测试）
5. 启动任务，在「调度日志」或应用日志中查看 `定时任务正在执行` 输出。

> **注意**：Docker 部署后端时须映射执行器端口 `9998`，否则 Admin 无法回调执行器。参见 [Docker 部署后端](#docker-部署后端) 与 `Jenkinsfile`。

## XXL-Job Admin 部署

Admin **不包含在本仓库**，需自行下载/拉取官方镜像并单独部署。

### 1. 下载与版本

- 源码与 Release：<https://github.com/xuxueli/xxl-job/releases>
- 本仓库 `xxl-job-core` 版本：**2.4.0**，建议 Admin 使用 **2.4.0** 保持一致。
- 调度库表脚本：Release 包内 `doc/db/tables_xxl_job.sql`，或仓库 `doc/db/tables_xxl_job.sql`。

### 2. 初始化 MySQL（调度库）

```bash
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS xxl_job DEFAULT CHARACTER SET utf8mb4;"
mysql -u root -p xxl_job < tables_xxl_job.sql
```

`tables_xxl_job.sql` 来自上述 Release 包或 GitHub 仓库。

### 3. Docker 安装 Admin（推荐）

将 `MYSQL_HOST` 改为宿主机 IP 或 `host.docker.internal`（Windows/Mac Docker Desktop），数据库账号密码按实际修改：

```bash
docker run -d \
  --name xxl-job-admin \
  -p 8080:8080 \
  -e PARAMS="--spring.datasource.url=jdbc:mysql://MYSQL_HOST:3306/xxl_job?useUnicode=true&characterEncoding=UTF-8&autoReconnect=true&serverTimezone=Asia/Shanghai \
--spring.datasource.username=root \
--spring.datasource.password=YOUR_PASSWORD \
--xxl.job.accessToken=default_token" \
  --restart unless-stopped \
  xuxueli/xxl-job-admin:2.4.0
```

访问：<http://localhost:8080/xxl-job-admin>（默认 `admin` / `123456`）。

若 MySQL 也在 Docker 且与 Admin 同一网络，可将 `MYSQL_HOST` 写为 MySQL 容器名，例如 `mysql`。

### 4. 本地 Jar 方式（可选）

1. 下载 `xxl-job-2.4.0.zip`，解压后进入 `xxl-job-admin` 模块。
2. 修改 `src/main/resources/application.properties` 中数据源与 `xxl.job.accessToken`。
3. 打包运行：

```bash
mvn clean package -DskipTests
java -jar target/xxl-job-admin-2.4.0.jar
```

### 5. 与业务应用联调检查清单

- [ ] Admin 与执行器 **accessToken** 一致（默认 `default_token`）
- [ ] `application.yaml` 中 `xxl.job.admin.addresses` 指向 Admin 根路径（含 `/xxl-job-admin`）
- [ ] 执行器端口 **9998** 未被占用；容器部署时已 `-p 9998:9998`
- [ ] Admin 能访问执行器 IP:9998（同机开发一般无问题；跨机器需防火墙放行）

## 前端

```bash
cd vue
npm install
npm run dev
```

访问：<http://localhost:3000>

## 主要接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/login` | 登录，返回 JWT（无需 token，loginType=1 账号 / 2 手机号） |
| POST | `/api/login/sms/send` | 发送手机登录验证码（无需 token） |
| GET | `/api/users` | 分页查询（需 Bearer token） |
| GET | `/api/users/{id}` | 详情（Redis 缓存） |
| POST | `/api/users` | 新增 |
| PUT | `/api/users/{id}` | 修改 |
| DELETE | `/api/users/{id}` | 逻辑删除 |

## 部署

### 架构概览

```
浏览器 → Nginx (80) → 静态资源 (vue/dist)
                    → /api/* → Spring Boot (9999)
XXL-Job Admin (8080) ←→ 执行器回调 (9998) ← Spring Boot 执行器
```

### 手动部署

**后端**

```bash
mvn clean package -DskipTests
java -jar template-pattern/target/template-pattern.jar --spring.profiles.active=prod
```

**前端**

```bash
cd vue
npm install
npm run build
# 将 dist/ 拷贝到 Nginx html 目录
```

**Nginx**

参考 `deploy/nginx.conf`：静态站点 + `/api/` 反向代理到后端 `9999`。  
注意 `proxy_pass` 不要带末尾 `/`，否则会去掉 `/api` 前缀导致 404。

### Docker 部署后端

镜像定义见 `template-pattern/Dockerfile`（基于 JDK 21）。构建与运行示例：

```bash
mvn clean package -DskipTests

docker build -t template-pattern-app:base -f template-pattern/Dockerfile template-pattern

docker run -d \
  --name template-pattern-app \
  -p 9999:9999 \
  -p 9998:9998 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e TZ=Asia/Shanghai \
  -v /data/application/design-pattern-template-code/template-pattern.jar:/app/app.jar \
  -v /data/application/design-pattern-template-code/logs:/app/logs \
  --restart always \
  template-pattern-app:base
```

生产环境请将 Jar 挂载路径、`application-prod.yaml` 中的 MySQL/Redis 地址改为实际值；并确保 Admin 能访问宿主机的 **9998** 端口。

### Jenkins 流水线

仓库根目录 `Jenkinsfile` 已配置：

1. Maven 打包后端
2. Node 容器内构建前端并复制 `dist`
3. 前端发布到宿主机 Nginx 目录
4. 构建 Docker 镜像并启动容器（映射 **9999** 与 **9998**）

按需修改 `environment` 中的 `HOST_WORK`、`NGINX_HTML`、服务器 IP 等变量后，在 Jenkins 中创建 Pipeline 任务并指向该文件。

### 生产配置要点

| 项 | 说明 |
|----|------|
| `SPRING_PROFILES_ACTIVE=prod` | 使用 `application-prod.yaml` |
| 端口 | 应用 9999，XXL 执行器 9998 |
| 日志 | 默认 `./logs`，容器内挂载到宿主机 |
| JWT / Redis / MySQL | 在 `application-prod.yaml` 中配置，勿提交真实密码到公开仓库 |

## 常见问题

**执行器在 Admin 中显示离线**  
检查 Admin 地址、accessToken、9998 端口映射及网络/firewall。

**定时任务一直失败**  
确认 JobHandler 名称与 `@XxlJob("demoJobHandler")` 完全一致（区分大小写）。

**Nginx 登录 404**  
检查 `location ^~/api/` 的 `proxy_pass` 是否误写为 `http://host:9999/`（末尾多 `/` 会剥前缀）。
