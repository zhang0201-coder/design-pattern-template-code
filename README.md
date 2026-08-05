# design-pattern-template-code

模板方法登录示例 + MyBatis-Plus / Redis / JWT 用户 CRUD + Vue 管理端。

## 环境准备

1. MySQL 8、Redis
2. JDK 21、Maven 3.9+
3. Node.js 18+

## 初始化数据库

执行：

```bash
mysql -u root -p < sql/init.sql
```

## 后端

配置文件：

- `template-pattern/src/main/resources/application.yaml`（公共）
- `application-local.yaml`（本地，默认激活）
- `application-prod.yaml`（生产）

本地默认：

- MySQL: `localhost:3306` / `design_pattern` / `root` / `root`
- Redis: `localhost:6379`
- 端口: `9999`

启动：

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

## 前端

```bash
cd vue
npm install
npm run dev
```

访问：http://localhost:3000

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
