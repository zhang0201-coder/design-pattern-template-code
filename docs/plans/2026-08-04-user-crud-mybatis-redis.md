# User CRUD + MyBatis-Plus + Redis + Vue Implementation Plan

> **For Claude:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Replace in-memory User/Redis with MySQL + Redis, add JWT-secured user CRUD APIs, and ship a Vue 3 admin UI with login + user management.

**Architecture:** Keep login template-method pattern; swap `UserMapper`/`RedisUtil` to real backends; add JWT interceptor for `/api/**`; Vue app proxies to port 9999.

**Tech Stack:** Spring Boot 4.1, Java 21, MyBatis-Plus `mybatis-plus-spring-boot4-starter` 3.5.17, MySQL 8, Spring Data Redis, JJWT, Vue 3 + Vite + Element Plus + Pinia + Vue Router + Axios.

**Design doc:** `docs/plans/2026-08-04-user-crud-mybatis-redis-design.md`

---

### Task 1: SQL init script

**Files:**
- Create: `sql/init.sql`

**Step 1:** Create database `design_pattern`, table `t_user` with all fields including audit + `del_flag`, unique on `user_id`, seed 5 users matching old in-memory data (`123456` blacklisted conceptually via app check).

**Step 2:** Commit (if user requests commits).

---

### Task 2: Maven dependencies

**Files:**
- Modify: `pom.xml` (parent versions if needed)
- Modify: `common/pom.xml` — redis utils may need spring-data-redis + jackson
- Modify: `template-pattern/pom.xml` — mybatis-plus-spring-boot4-starter 3.5.17, mysql connector, spring-boot-starter-data-redis, jjwt, spring-boot-starter-validation

**Step 1:** Add dependencies; keep Boot BOM for redis/mysql where possible.

**Step 2:** `mvn -q -DskipTests dependency:resolve` to verify resolution.

---

### Task 3: Application configs (local / prod)

**Files:**
- Modify: `template-pattern/src/main/resources/application.yaml`
- Create: `template-pattern/src/main/resources/application-local.yaml`
- Create: `template-pattern/src/main/resources/application-prod.yaml`

**Step 1:** Common: server.port 9999, mybatis-plus logic-delete, mapper-scan hint, jwt expire keys.
**Step 2:** local/prod: datasource URL/username/password, redis host/port/password, jwt.secret.
**Step 3:** Default profile hint: `spring.profiles.active: local` in common or document CLI flag.

---

### Task 4: Entity + MyBatis-Plus mapper

**Files:**
- Modify: `template-pattern/src/main/java/com/zhang/common/User.java` → entity with `@TableName("t_user")`, `@TableId`, `@TableLogic` on delFlag, LocalDateTime fields
- Replace: `template-pattern/src/main/java/com/zhang/common/UserMapper.java` → `extends BaseMapper<User>` + custom methods `selectByUserId`, `selectByPhone`, `isBlack` (userId equals `123456` or optional field later)
- Create: MyBatis config / `@MapperScan("com.zhang.common")` on Application or config class
- Create: MetaObjectHandler for create/update time & user fill (optional; can set in service)

**Step 1:** Adapt all call sites that used old `UserMapper` methods.

---

### Task 5: Real RedisUtil

**Files:**
- Modify: `common/src/main/java/com/zhang/common/RedisUtil.java` — inject `StringRedisTemplate`, serialize objects as JSON (Jackson) or string for integers
- Ensure `common` has redis dependency OR move RedisUtil into `template-pattern` if common should stay lightweight

**Preferred:** Move RedisUtil to `template-pattern` package `com.zhang.common` or `com.zhang.config` if common cannot easily take spring-data-redis; update imports. Keep bean name/API: `get`, `put`, `delKey`.

**Step 1:** Implement TTL overload `put(key, value, ttlSeconds)` for user cache.
**Step 2:** Fix login failure count integer parsing from Redis strings.

---

### Task 6: JWT + interceptor + CORS

**Files:**
- Create: `JwtProperties`, `JwtUtil`, `JwtInterceptor`, `WebMvcConfig`
- Modify: `LoginAbstract.genToken` → real JWT; login response `data` = token string (or `{token, user}` — prefer `{token, user}` and adjust frontend; keep Result.success shape)
- Create: Unauthorized response code 401 in Result if needed
- CORS for Vue dev server (5173)

**Step 1:** Interceptor excludes `/login`.
**Step 2:** Put username into request attribute for create_user/update_user.

**Login response shape (recommended):**
```json
{ "code": 200, "msg": "账号登录成功", "data": { "token": "...", "user": { ... } } }
```
Update `LoginAbstract` accordingly (currently returns user as data and token in msg — fix this).

---

### Task 7: User CRUD service + controller

**Files:**
- Create: `UserManageService` / impl
- Create: `UserController` under `/api/users`
- Create: DTOs for create/update/query page
- Cache: getById → redis; update/delete → evict

**Endpoints:** GET page, GET id, POST, PUT id, DELETE id (logic delete via MP).

---

### Task 8: Wire login path to MP

**Files:**
- Modify: `PasswordLoginService`, `SMSLoginService`, handlers using UserMapper/RedisUtil
- Ensure blacklist still works for user_id `123456`

**Step 1:** Start app with local profile against running MySQL/Redis (or document if not available).

---

### Task 9: Vue scaffold

**Files:**
- Create: `vue/` via `npm create vite@latest vue -- --template vue`
- Add: element-plus, vue-router, pinia, axios
- Configure: `vite.config.js` proxy `/login` and `/api` → `http://localhost:9999`

---

### Task 10: Vue login + users pages

**Files:**
- `vue/src/views/Login.vue`, `Users.vue`
- `vue/src/router/index.js` with guard
- `vue/src/stores/user.js` token in localStorage
- `vue/src/api/user.js`, `vue/src/utils/request.js`

**Step 1:** Login with loginType=1.
**Step 2:** Users CRUD UI.
**Step 3:** `npm install && npm run dev` smoke check.

---

### Task 11: README snippet

**Files:**
- Create or update short `README.md` section: run SQL, start Redis/MySQL, `mvn spring-boot:run -pl template-pattern -Dspring-boot.run.profiles=local`, `cd vue && npm i && npm run dev`.

---

## Verification checklist

1. Import `sql/init.sql`
2. Backend starts on 9999 with local profile
3. POST `/login` with `{"username":"234567","content":"123456","loginType":1}` returns JWT
4. CRUD with Bearer token works; detail cached in Redis
5. Vue login → users page CRUD works
