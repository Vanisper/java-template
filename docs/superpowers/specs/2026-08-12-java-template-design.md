# Java 模板项目设计规格

## 项目定位

一个基于 Gradle (Kotlin DSL) + Java 21 的 Monorepo 模板项目，同时支撑：
- **基础库**：纯净、可独立签出的通用库（独立命名空间 `dev.omni.commons`）
- **后端服务**：Spring Boot 4.1.x 业务服务（命名空间跟随业务项目）

## 技术栈

| 维度 | 选择 | 理由 |
|------|------|------|
| 构建工具 | Gradle (Kotlin DSL) | 现代、简洁、多模块性能好 |
| Java 版本 | 21 LTS | 2026年生态已成熟，Spring Boot 4.x 全面支持 |
| Spring Boot | 4.1.x | 最新稳定版（2026年6月），Spring Framework 7.0.x，Jakarta EE 11 |
| 版本管理 | Gradle Version Catalog | 官方推荐，集中管理共享依赖版本 |
| 构建约定 | buildSrc 约定插件 | 子模块 build.gradle.kts 极简 |
| 包结构 | packages/ + apps/ | 基础库与服务物理隔离 |

## 目录结构

```
java-template/
├── build.gradle.kts                  # 根构建脚本
├── settings.gradle.kts               # 模块注册 + 仓库配置
├── gradle.properties                 # JVM 参数、编码
├── gradle/
│   ├── wrapper/                      # Gradle Wrapper（锁定版本）
│   └── libs.versions.toml            # Version Catalog（共享底层依赖版本）
├── buildSrc/
│   ├── build.gradle.kts
│   └── src/main/kotlin/
│       ├── java-conventions.gradle.kts      # 所有 Java 模块共享
│       ├── library-conventions.gradle.kts   # 基础库共享
│       └── spring-app-conventions.gradle.kts # Spring Boot 服务共享
├── packages/                         # 基础库（独立命名空间，不依赖 apps/）
│   ├── common-core/                  # 纯工具层：异常体系、常量、基础VO、工具类
│   ├── common-web/                   # Web 通用层：R 响应体、全局异常处理、TraceId
│   └── common-crud/                  # CRUD 抽象层：模板方法框架（BaseEntity/Service/Controller）
├── apps/                             # 业务服务
│   └── _template/                    # 新服务模板（复制即用）
├── docs/
├── .editorconfig
├── .gitignore
└── README.md
```

## 命名空间策略

| 层级 | groupId | 说明 |
|------|---------|------|
| 基础库 (packages/) | `dev.omni.commons` | 独立命名空间，无业务色彩，可随时签出独立项目 |
| 业务服务 (apps/) | 继承根项目 groupId（如 `cn.xxb`） | 跟随具体业务项目 |

## 版本管理策略（libs.versions.toml）

只管理「共享底层」依赖版本，保持瘦身：

```toml
[versions]
java = "21"
spring-boot = "4.1.0"
lombok = "1.18.36"

[libraries]
lombok = { module = "org.projectlombok:lombok", version.ref = "lombok" }
spring-boot-starter-test = { module = "org.springframework.boot:spring-boot-starter-test" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "spring-boot" }
spring-dependency-management = { id = "io.spring.dependency-management", version = "1.1.7" }
```

**原则**：
- 共享底层依赖版本 → `libs.versions.toml`
- 基础库自己的依赖 → 各自 `build.gradle.kts`（方便签出独立项目）
- 业务服务特有依赖（MyBatis-Plus、PostgreSQL、Redis 等）→ 各自 `build.gradle.kts`（互不干扰）

## 约定插件分层

### Layer 1: java-conventions（所有 Java 模块）
- Java 21 toolchain
- Lombok
- Maven Central
- JetBrains Annotations (compileOnly)
- JUnit 5 + Spring Boot Test
- 编码 UTF-8

### Layer 2: library-conventions（packages/ 基础库）
- 继承 java-conventions
- `java-library` 插件
- 独立 groupId: `dev.omni.commons`

### Layer 3: spring-app-conventions（apps/ 服务）
- 继承 java-conventions
- Spring Boot + Dependency Management 插件

## 基础库设计

### common-core（零框架依赖）

纯 Java，只依赖 Lombok 和 JetBrains Annotations（compileOnly）。

**内容**：
- 异常体系：`BaseException`、`BizException`、`SysException`
- 常量/枚举接口：`IResultCode`、`BaseEnum`
- 基础 VO：`PageQuery`、`PageResult<T>`
- 工具类：字符串、集合、日期

**包结构**：`dev.omni.commons.core.exception|constant|model|util`

### common-web（基于 Spring Boot Web）

**内容**：
- 统一响应体：`R<T>`（code + message + data）
- 全局异常处理：`@RestControllerAdvice` → 异常自动转 `R`
- 请求/响应包装：`ResponseBodyAdvice` 自动包装
- 基础配置：Jackson、CORS、TraceId

**包结构**：`dev.omni.commons.web.adv|config|model`

### common-crud（CRUD 抽象层，模板方法框架）

借鉴 AirPower 模式，提供三基类：

#### BaseEntity（实体基类）
```java
public abstract class BaseEntity {
    private Long id;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    public interface Create {}
    public interface Update {}
}
```
提供 `JpaBaseEntity`（JPA 注解）和 `MpBaseEntity`（MyBatis-Plus 注解）子类。

#### BaseService（通用服务模板）
框架方法（final）：`get()`、`list()`、`page()`、`create()`、`update()`、`delete()`
钩子方法（protected，空实现）：`beforeCreate()`、`afterCreate()`、`beforeUpdate()`、`afterUpdate()`、`beforeDelete()`、`afterDelete()`、`enhanceQuery()`、`afterGet()`、`afterList()`

#### BaseController（通用控制器模板）
内置 REST 端点：add、update、delete、get、list、page
钩子方法：`beforeAdd()`、`afterAdd()` 等
`@CrudApi(exclude = {...})` 控制每个 Controller 暴露哪些接口

## 服务模板（apps/_template/）

新服务起点，最小可运行：

```
apps/_template/
├── build.gradle.kts
├── src/main/java/cn/xxb/template/
│   ├── TemplateApplication.java
│   └── entity/_ExampleEntity.java
├── src/main/resources/
│   ├── application.yml
│   └── application-dev.yml
└── src/test/java/cn/xxb/template/
    └── TemplateApplicationTest.java
```

## 开发规范

- `.editorconfig`：统一缩进（4空格）、UTF-8、LF 换行
- `.gitignore`：排除 Gradle 构建产物、IDE 配置、敏感本地文件
- Gradle Wrapper：锁定版本，无需预装 Gradle
- 基础库纯净性：不依赖 `apps/` 下任何模块，compileOnly 优先用于可选依赖
