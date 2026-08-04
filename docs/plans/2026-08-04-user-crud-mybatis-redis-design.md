# User CRUD + MyBatis-Plus + Redis + Vue Design

**Date:** 2026-08-04  
**Status:** Approved  
**Approach:** B (JWT + interceptor + route guards + pagination)

## Goal

Replace in-memory `UserMapper` / `RedisUtil` with MySQL (MyBatis-Plus) and Redis; expose user CRUD APIs; ship a Vue 3 app with login and user management.

## Architecture

```
vue/ (Vue3 + Vite + Element Plus + Pinia + Vue Router)
  ├── /login  → POST /login → JWT
  └── /users  → CRUD /api/users/* (Bearer token)

template-pattern (Spring Boot 4.1 / Java 21)
  ├── Login template method (kept) → MP UserMapper + real RedisUtil
  ├── JWT issue on login success; JwtInterceptor for /api/**
  ├── UserController: page / detail / create / update / delete
  └── Redis: login counters + user detail cache

MySQL 8 ← MyBatis-Plus (mybatis-plus-spring-boot4-starter 3.5.17)
Redis   ← Spring Data Redis (StringRedisTemplate)
```

## Config

| File | Role |
|------|------|
| `application.yaml` | port, app name, MyBatis-Plus, JWT property keys, profile-agnostic |
| `application-local.yaml` | local MySQL/Redis/JWT |
| `application-prod.yaml` | prod MySQL/Redis/JWT |

Activate with `--spring.profiles.active=local` or `prod`.

Local defaults:

- MySQL: `localhost:3306` / `design_pattern` / `root` / `root`
- Redis: `localhost:6379` / no password
- Server port: `9999`

## Table `t_user`

| Column | Type | Notes |
|--------|------|-------|
| id | BIGINT PK AI | primary key |
| user_id | VARCHAR(64) UK | login account |
| password | VARCHAR(128) | demo-level |
| nickname | VARCHAR(64) | |
| sex | VARCHAR(8) | |
| phone | VARCHAR(20) | |
| count | INT | login-related counter field |
| create_user | VARCHAR(64) | |
| create_time | DATETIME | |
| update_user | VARCHAR(64) | |
| update_time | DATETIME | |
| del_flag | TINYINT | 0 normal / 1 deleted (logic delete) |

SQL script under `sql/init.sql` (create DB, table, seed users from former in-memory list).

## APIs

| Method | Path | Auth |
|--------|------|------|
| POST | `/login` | no |
| GET | `/api/users` | yes (page/size + nickname/phone) |
| GET | `/api/users/{id}` | yes (Redis cache) |
| POST | `/api/users` | yes |
| PUT | `/api/users/{id}` | yes |
| DELETE | `/api/users/{id}` | yes (logic delete + cache evict) |

Response: existing `Result`. Pagination: MyBatis-Plus `Page`.

Redis keys:

- `user:detail:{id}` TTL 30 min
- `count:{userId}` login failure counter (existing semantics)

JWT: replace fake `genToken` in `LoginAbstract` with real JWT; Authorization `Bearer <token>`.

## Frontend (`vue/`)

- Login page, user management page (table, search, pagination, create/edit dialog, delete)
- Route guard + Axios interceptor
- Dev proxy to `http://localhost:9999`

## Out of scope

- Registration, RBAC, complex password hashing framework
- Separate backend module

## Decisions log

1. MySQL 8
2. Frontend folder name: `vue`
3. Redis for login + user detail cache
4. Vue3 + Vite + Element Plus + login page
5. Approach B: JWT + guards + pagination
6. Audit fields: create_user, create_time, update_user, update_time, del_flag
