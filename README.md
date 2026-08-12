# Java Template

基于 Gradle (Kotlin DSL) + Java 21 + Spring Boot 4.1 的 Monorepo 项目模板。

## 项目结构

- `packages/common-*` 基础能力（`dev.omni.commons`）
- `packages/biz-*` 可复用业务套件（`dev.omni.biz`），当前仅 `biz-scope`
- `apps/_template` 新服务模板
- `apps/admin-server` 后台示例（H2 / JWT 策略在应用内）

## 写一个业务模块

Entity 继承 BaseEntity，字段用 `@Search` / `@ReadOnly` / 校验组。
Repository 继承 BaseRepository。
Service 继承 BaseService（可空）。
Controller 继承 BaseController，用 `@CrudApi` 裁剪接口。

列表：`POST /list`；分页：`POST /page`；body 为 `{ "filter": { ... }, "sortField": "id", "sortDirection": "DESC" }`。

## 快速开始

```bash
# 启动后台示例
./gradlew :apps:admin-server:bootRun

# 运行所有测试
./gradlew test

# 构建项目
./gradlew build
```

## 创建新服务

从 `_template` 复制并注册模块：

```bash
cp -r apps/_template apps/your-service
# 在 settings.gradle.kts 中添加 include(":apps:your-service")
```

## 技术栈

- Java 21
- Gradle 8.x (Kotlin DSL)
- Spring Boot 4.1
- JPA / Hibernate（可选切换 MyBatis-Plus）
- Lombok
