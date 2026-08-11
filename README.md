# Java Template

基于 Gradle (Kotlin DSL) + Java 21 + Spring Boot 4.1.x 的 Monorepo 项目模板。

## 项目结构

- `packages/` - 基础库（命名空间 `dev.omni.commons`），可随时签出独立项目
  - `common-core` - 纯工具：异常体系、基础VO、工具类
  - `common-web` - Web 通用：统一响应体、全局异常处理
  - `common-crud` - CRUD 抽象层：BaseEntity/BaseService/BaseController
- `apps/` - 业务服务
  - `_template` - 新服务模板，从这里复制启动新服务

## 快速开始

```bash
# 启动模板服务
./gradlew :apps:_template:bootRun

# 运行所有测试
./gradlew test

# 构建项目
./gradlew build
```

## 创建新服务

```bash
cp -r apps/_template apps/your-service
# 在 settings.gradle.kts 中添加 include(":apps:your-service")
```

## 技术栈

- Java 21
- Gradle 8.x (Kotlin DSL)
- Spring Boot 4.1.x
- JPA / Hibernate（可选切换 MyBatis-Plus）
- Lombok
