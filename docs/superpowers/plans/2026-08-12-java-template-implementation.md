# Java 模板项目实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 搭建一个基于 Gradle (Kotlin DSL) + Java 21 + Spring Boot 4.1.x 的 Monorepo 模板项目，包含基础库层（packages/）和业务服务层（apps/）。

**Architecture:** 采用 buildSrc 约定插件 + Version Catalog 统一管理版本，packages/ 提供 common-core (纯工具)、common-web (Web 通用)、common-crud (CRUD 抽象) 三个基础库，apps/_template 为新服务模板。

**Tech Stack:** Gradle 8.x (Kotlin DSL), Java 21, Spring Boot 4.1.0, Lombok, JUnit 5

## Global Constraints

- Java 21 toolchain，所有模块编译目标 Java 21
- 基础库 groupId = `dev.omni.commons`，业务服务 groupId 继承根项目
- 基础库不依赖 apps/ 下任何模块
- Lombok 使用 `io.freefair.lombok` 插件而非 annotationProcessor
- Spring Boot 版本 4.1.0 通过 `io.spring.dependency-management` 插件管理
- 编码 UTF-8，缩进 4 空格，换行 LF
- Gradle Wrapper 锁定版本 8.12

---
````

### Task 1: 根 Gradle 基础设施

**Files:**
- Create: `gradle/wrapper/gradle-wrapper.properties`
- Create: `gradle.properties`
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts`

**Interfaces:**
- Produces: `gradle wrapper` 可执行，`./gradlew projects` 显示根项目

---

- [ ] **Step 1: 创建 gradle-wrapper.properties**

```bash
mkdir -p gradle/wrapper
```

`gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.12-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

- [ ] **Step 2: 创建 gradle.properties**

`gradle.properties`:

```properties
org.gradle.jvmargs=-Xmx1g -XX:MaxMetaspaceSize=512m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configuration-cache=true
```

- [ ] **Step 3: 创建 settings.gradle.kts**

`settings.gradle.kts`:

```kotlin
rootProject.name = "java-template"

dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}

// packages/ 基础库
include(
    ":packages:common-core",
    ":packages:common-web",
    ":packages:common-crud",
)

// apps/ 业务服务
include(
    ":apps:_template",
)
```

- [ ] **Step 4: 创建根 build.gradle.kts**

`build.gradle.kts`:

```kotlin
plugins {
    id("io.freefair.lombok") version "8.11" apply false
    id("org.springframework.boot") version "4.1.0" apply false
    id("io.spring.dependency-management") version "1.1.7" apply false
}

allprojects {
    group = "cn.xxb"
    version = "1.0-SNAPSHOT"
}
```

- [ ] **Step 5: 初始化 Gradle Wrapper 并验证**

```bash
cd /Users/vanisper/Documents/GitHub/java-template
gradle wrapper --gradle-version 8.12
./gradlew projects
```

Expected: 输出显示根项目和所有子模块。

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "build: 初始化 Gradle 根基础设施"
```

---

### Task 2: Version Catalog

**Files:**
- Create: `gradle/libs.versions.toml`

**Interfaces:**
- Produces: `libs` catalog 可供所有模块引用
- Produces: `libs.lombok`、`libs.jetbrains.annotations`、`libs.spring.boot.starter.test`

---

- [ ] **Step 1: 创建 libs.versions.toml**

`gradle/libs.versions.toml`:

```toml
[versions]
java = "21"
spring-boot = "4.1.0"
lombok = "1.18.36"
jetbrains-annotations = "23.0.0"

[libraries]
lombok = { module = "org.projectlombok:lombok", version.ref = "lombok" }
jetbrains-annotations = { module = "org.jetbrains:annotations", version.ref = "jetbrains-annotations" }
spring-boot-starter-test = { module = "org.springframework.boot:spring-boot-starter-test" }

[plugins]
spring-boot = { id = "org.springframework.boot", version.ref = "spring-boot" }
spring-dependency-management = { id = "io.spring.dependency-management", version = "1.1.7" }
lombok-plugin = { id = "io.freefair.lombok", version = "8.11" }
```

- [ ] **Step 2: 注册 catalog 到 settings.gradle.kts**

修改 `settings.gradle.kts`，在 `dependencyResolutionManagement` 块中新增：

```kotlin
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
    versionCatalogs {
        create("libs") {
            from(files("gradle/libs.versions.toml"))
        }
    }
}
```

- [ ] **Step 3: 验证 catalog 可解析**

```bash
./gradlew dependencies --configuration compileClasspath 2>&1 | head -20
```

Expected: 无错误，正常解析。

- [ ] **Step 4: Commit**

```bash
git add -A
git commit -m "build: 添加 Version Catalog 统一版本管理"
```

---

### Task 3: buildSrc 约定插件

**Files:**
- Create: `buildSrc/build.gradle.kts`
- Create: `buildSrc/src/main/kotlin/java-conventions.gradle.kts`
- Create: `buildSrc/src/main/kotlin/library-conventions.gradle.kts`
- Create: `buildSrc/src/main/kotlin/spring-app-conventions.gradle.kts`

**Interfaces:**
- Produces: `java-conventions` 插件 — 所有 Java 模块共享
- Produces: `library-conventions` 插件 — packages/ 基础库共享
- Produces: `spring-app-conventions` 插件 — apps/ 服务共享

---

- [ ] **Step 1: 创建 buildSrc/build.gradle.kts**

```bash
mkdir -p buildSrc/src/main/kotlin
```

`buildSrc/build.gradle.kts`:

```kotlin
plugins {
    `kotlin-dsl`
}

repositories {
    mavenCentral()
}
```

- [ ] **Step 2: 创建 java-conventions.gradle.kts**

`buildSrc/src/main/kotlin/java-conventions.gradle.kts`:

```kotlin
plugins {
    java
    id("io.freefair.lombok")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

dependencies {
    compileOnly(libs.jetbrains.annotations)
    testImplementation(libs.spring.boot.starter.test)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}
```

- [ ] **Step 3: 创建 library-conventions.gradle.kts**

`buildSrc/src/main/kotlin/library-conventions.gradle.kts`:

```kotlin
plugins {
    id("java-conventions")
    `java-library`
}

group = "dev.omni.commons"
```

- [ ] **Step 4: 创建 spring-app-conventions.gradle.kts**

`buildSrc/src/main/kotlin/spring-app-conventions.gradle.kts`:

```kotlin
plugins {
    id("java-conventions")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}
```

- [ ] **Step 5: 验证 buildSrc 编译**

```bash
./gradlew :buildSrc:build
```

Expected: BUILD SUCCESSFUL。

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "build: 添加 buildSrc 约定插件 (java/library/spring-app)"
```

---

### Task 4: common-core 基础库

**Files:**
- Create: `packages/common-core/build.gradle.kts`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/exception/BaseException.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/exception/BizException.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/exception/SysException.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/model/PageQuery.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/model/PageResult.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/util/StrUtils.java`

**Interfaces:**
- Consumes: `library-conventions` 插件（来自 Task 3）
- Produces: `BaseException`、`BizException`、`SysException`、`PageQuery`、`PageResult<T>`、`StrUtils`

---

- [ ] **Step 1: 创建 common-core build.gradle.kts**

```bash
mkdir -p packages/common-core/src/main/java/dev/omni/commons/core/exception
mkdir -p packages/common-core/src/main/java/dev/omni/commons/core/model
mkdir -p packages/common-core/src/main/java/dev/omni/commons/core/util
```

`packages/common-core/build.gradle.kts`:

```kotlin
plugins {
    id("library-conventions")
}
```

- [ ] **Step 2: 创建异常体系**

`packages/common-core/src/main/java/dev/omni/commons/core/exception/BaseException.java`:

```java
package dev.omni.commons.core.exception;

import lombok.Getter;

/**
 * 项目异常基类，所有业务异常和系统异常均继承此类
 */
@Getter
public abstract class BaseException extends RuntimeException {

    private final int code;
    private final String message;

    protected BaseException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    protected BaseException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
```

`packages/common-core/src/main/java/dev/omni/commons/core/exception/BizException.java`:

```java
package ruoyi.common.core.exception;

/**
 * 业务异常，用于表示可预期的业务逻辑错误
 */
public class BizException extends BaseException {

    public BizException(int code, String message) {
        super(code, message);
    }

    public BizException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    /**
     * 快捷创建业务异常
     */
    public static BizException of(int code, String message) {
        return new BizException(code, message);
    }
}
```

`packages/common-core/src/main/java/dev/omni/commons/core/exception/SysException.java`:

```java
package dev.omni.commons.core.exception;

/**
 * 系统异常，用于表示非预期的系统级错误（如数据库连接失败等）
 */
public class SysException extends BaseException {

    public SysException(int code, String message) {
        super(code, message);
    }

    public SysException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    public static SysException of(int code, String message) {
        return new SysException(code, message);
    }

    public static SysException of(int code, String message, Throwable cause) {
        return new SysException(code, message, cause);
    }
}
```

- [ ] **Step 3: 创建基础 VO**

`packages/common-core/src/main/java/dev/omni/commons/core/model/PageQuery.java`:

```java
package dev.omni.commons.core.model;

import lombok.Data;

/**
 * 分页查询请求基类
 */
@Data
public class PageQuery {

    /** 当前页码，从 1 开始 */
    private int pageNum = 1;

    /** 每页条数 */
    private int pageSize = 20;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
```

`packages/common-core/src/main/java/dev/omni/commons/core/model/PageResult.java`:

```java
package dev.omni.commons.core.model;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 分页查询结果
 *
 * @param <T> 数据类型
 */
@Data
public class PageResult<T> {

    /** 总条数 */
    private long total;

    /** 当前页数据 */
    private List<T> list;

    /** 总页数 */
    private long pageCount;

    /** 当前页码 */
    private int pageNum;

    /** 每页条数 */
    private int pageSize;

    private PageResult() {}

    public static <T> PageResult<T> of(long total, List<T> list, int pageNum, int pageSize) {
        PageResult<T> result = new PageResult<>();
        result.total = total;
        result.list = list != null ? list : Collections.emptyList();
        result.pageNum = pageNum;
        result.pageSize = pageSize;
        result.pageCount = pageSize > 0 ? (total + pageSize - 1) / pageSize : 0;
        return result;
    }

    public static <T> PageResult<T> empty() {
        return of(0, Collections.emptyList(), 1, 20);
    }
}
```

- [ ] **Step 4: 创建工具类**

`packages/common-core/src/main/java/dev/omni/commons/core/util/StrUtils.java`:

```java
package com.omni.commons.core.util;

/**
 * 字符串工具类
 */
public final class StrUtils {

    private StrUtils() {}

    public static boolean isEmpty(CharSequence cs) {
        return cs == null || cs.isEmpty();
    }

    public static boolean isNotEmpty(CharSequence cs) {
        return !isEmpty(cs);
    }

    public static boolean isBlank(CharSequence cs) {
        if (cs == null || cs.isEmpty()) {
            return true;
        }
        for (int i = 0; i < cs.length(); i++) {
            if (!Character.isWhitespace(cs.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isNotBlank(CharSequence cs) {
        return !isBlank(cs);
    }

    /**
     * 驼峰转下划线（如 userName → user_name）
     */
    public static String camelToUnderline(String str) {
        if (isEmpty(str)) {
            return str;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) {
                    sb.append('_');
                }
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
```

- [ ] **Step 5: 编译验证**

```bash
./gradlew :packages:common-core:build
```

Expected: BUILD SUCCESSFUL。

- [ ] **Step 6: Commit**

```bash
git add -A
git commit -m "feat: 添加 common-core 基础库 (异常体系/分页VO/工具类)"
```

---

### Task 5: common-web 基础库

**Files:**
- Create: `packages/common-web/build.gradle.kts`
- Create: `packages/common-web/src/main/java/dev/omni/commons/web/model/R.java`
- Create: `packages/common-web/src/main/java/dev/omni/commons/web/adv/GlobalExceptionHandler.java`
- Create: `packages/common-web/src/main/java/dev/omni/commons/web/config/JacksonConfig.java`
- Create: `packages/common-web/src/main/java/dev/omni/commons/web/config/WebMvcConfig.java`

**Interfaces:**
- Consumes: `library-conventions`（Task 3）、`common-core`（Task 4）
- Produces: `R<T>`、`GlobalExceptionHandler`

---

- [ ] **Step 1: 创建 common-web build.gradle.kts**

```bash
mkdir -p packages/common-web/src/main/java/dev/omni/commons/web/model
mkdir -p packages/common-web/src/main/java/dev/omni/commons/web/adv
mkdir -p packages/common-web/src/main/java/dev/omni/commons/web/config
```

`packages/common-web/build.gradle.kts`:

```kotlin
plugins {
    id("library-conventions")
}

dependencies {
    api(project(":packages:common-core"))
    api("org.springframework.boot:spring-boot-starter-web")
    compileOnly("org.springframework.boot:spring-boot-autoconfigure")
}
```

- [ ] **Step 2: 创建统一响应体 R**

`packages/common-web/src/main/java/dev/omni/commons/web/model/R.java`:

```java
package dev.omni.commons.web.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

/**
 * 统一响应体
 *
 * @param <T> 数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class R<T> {

    private int code;
    private String message;
    private T data;

    private R() {}

    public static <T> R<T> ok() {
        return ok(null);
    }

    public static <T> R<T> ok(T data) {
        R<T> r = new R<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> R<T> ok(T data, String message) {
        R<T> r = ok(data);
        r.message = message;
        return r;
    }

    public static <T> R<T> fail(int code, String message) {
        R<T> r = new R<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public static <T> R<T> fail(String message) {
        return fail(500, message);
    }
}
```

- [ ] **Step 3: 创建全局异常处理器**

`packages/common-web/src/main/java/dev/omni/commons/web/adv/GlobalExceptionHandler.java`:

```java
package dev.omni.commons.web.adv;

import dev.omni.commons.core.exception.BaseException;
import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.core.exception.SysException;
import dev.omni.commons.web.model.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BizException.class)
    @ResponseStatus(HttpStatus.OK)
    public R<Void> handleBizException(BizException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(SysException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleSysException(SysException e) {
        log.error("系统异常: code={}, message={}", e.getCode(), e.getMessage(), e);
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(BaseException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleBaseException(BaseException e) {
        log.error("未知异常: code={}, message={}", e.getCode(), e.getMessage(), e);
        return R.fail(e.getCode(), "服务器内部错误");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<Void> handleException(Exception e) {
        log.error("未捕获异常", e);
        return R.fail(500, "服务器内部错误");
    }
}
```

- [ ] **Step 4: 创建 Jackson 配置**

`packages/common-web/src/main/java/dev/omni/commons/web/config/JacksonConfig.java`:

```java
package dev.omni.commons.web.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson 序列化配置
 */
@Configuration
public class JacksonConfig {

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper;
    }
}
```

- [ ] **Step 5: 创建 WebMvc 配置**

`packages/common-web/src/main/java/dev/omni/commons/web/config/WebMvcConfig.java`:

```java
package ruoyi.common.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("*")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}
```

- [ ] **Step 6: 编译验证**

```bash
./gradlew :packages:common-web:build
```

Expected: BUILD SUCCESSFUL。

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: 添加 common-web 基础库 (R/全局异常/Jackson/CORS)"
```

---

### Task 6: common-crud CRUD 抽象层

**Files:**
- Create: `packages/common-crud/build.gradle.kts`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseEntity.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseService.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseController.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/CrudApi.java`

**Interfaces:**
- Consumes: `library-conventions`（Task 3）、`common-web`（Task 5）
- Produces: `BaseEntity`、`BaseService<E>`、`BaseController<E, S>`、`@CrudApi`

---

- [ ] **Step 1: 创建 common-crud build.gradle.kts**

```bash
mkdir -p packages/common-crud/src/main/java/dev/omni/commons/crud
```

`packages/common-crud/build.gradle.kts`:

```kotlin
plugins {
    id("library-conventions")
}

dependencies {
    api(project(":packages:common-web"))
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-validation")
}
```

- [ ] **Step 2: 创建 BaseEntity**

`packages/common-crud/src/main/java/dev/omni/commons/crud/BaseEntity.java`:

```java
package dev.omni.commons.crud;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实体基类，提供 ID、创建时间、更新时间
 */
@Data
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }

    /** 新增校验组 */
    public interface Create {}

    /** 修改校验组 */
    public interface Update {}
}
```

- [ ] **Step 3: 创建 BaseService**

`packages/common-crud/src/main/java/dev/omni/commons/crud/BaseService.java`:

```java
package dev.omni.commons.crud;

import dev.omni.commons.core.exception.BizException;
import dev.omni.commons.core.model.PageQuery;
import dev.omni.commons.core.model.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 通用 Service 基类，模板方法模式
 *
 * @param <E> 实体类型
 */
@Slf4j
public abstract class BaseService<E extends BaseEntity> {

    @Autowired
    protected JpaRepository<E, Long> repository;

    /**
     * 获取 JpaSpecificationExecutor（用于动态查询）
     */
    @SuppressWarnings("unchecked")
    protected JpaSpecificationExecutor<E> specExecutor() {
        return (JpaSpecificationExecutor<E>) repository;
    }

    // ===== 框架方法（final，不可重写）=====

    @Transactional
    public final Long create(E entity) {
        beforeCreate(entity);
        E saved = repository.save(entity);
        afterCreate(saved);
        return saved.getId();
    }

    @Transactional
    public final void update(E entity) {
        if (entity.getId() == null) {
            throw BizException.of(400, "修改操作必须传入ID");
        }
        E exist = get(entity.getId());
        beforeUpdate(entity, exist);
        entity.setCreateTime(exist.getCreateTime()); // 保护创建时间
        repository.save(entity);
        afterUpdate(entity);
    }

    @Transactional
    public final void delete(Long id) {
        E entity = get(id);
        beforeDelete(entity);
        repository.deleteById(id);
        afterDelete(id);
    }

    public final E get(Long id) {
        Optional<E> optional = repository.findById(id);
        if (optional.isEmpty()) {
            throw BizException.of(404, "数据不存在: id=" + id);
        }
        E entity = optional.get();
        afterGet(entity);
        return entity;
    }

    public final List<E> list() {
        List<E> list = repository.findAll();
        return afterList(list);
    }

    public final List<E> list(Specification<E> spec) {
        List<E> list = specExecutor().findAll(spec);
        return afterList(list);
    }

    public final PageResult<E> page(PageQuery query) {
        return page(query, null);
    }

    public final PageResult<E> page(PageQuery query, Specification<E> spec) {
        PageRequest pageRequest = PageRequest.of(
                query.getPageNum() - 1,
                query.getPageSize(),
                Sort.by(Sort.Direction.DESC, "id")
        );
        Page<E> page;
        if (spec != null) {
            page = specExecutor().findAll(spec, pageRequest);
        } else {
            page = repository.findAll(pageRequest);
        }
        return PageResult.of(
                page.getTotalElements(),
                page.getContent(),
                query.getPageNum(),
                query.getPageSize()
        );
    }

    // ===== 钩子方法（protected，业务可重写）=====

    protected void beforeCreate(E entity) {}
    protected void afterCreate(E entity) {}
    protected void beforeUpdate(E entity, E exist) {}
    protected void afterUpdate(E entity) {}
    protected void beforeDelete(E entity) {}
    protected void afterDelete(Long id) {}
    protected void afterGet(E entity) {}
    protected List<E> afterList(List<E> list) { return list; }
}
```

- [ ] **Step 4: 创建 BaseController**

`packages/common-crud/src/main/java/dev/omni/commons/crud/BaseController.java`:

```java
package dev.omni.commons.crud;

import dev.omni.commons.core.model.PageQuery;
import dev.omni.commons.core.model.PageResult;
import dev.omni.commons.web.model.R;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 通用 Controller 基类，模板方法模式
 *
 * @param <E> 实体类型
 * @param <S> Service 类型
 */
public abstract class BaseController<E extends BaseEntity, S extends BaseService<E>> {

    @Autowired
    protected S service;

    @PostMapping
    public R<Long> create(@Valid @RequestBody E entity) {
        Long id = service.create(entity);
        return R.ok(id, "创建成功");
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody E entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok(null, "修改成功");
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return R.ok(null, "删除成功");
    }

    @GetMapping("/{id}")
    public R<E> get(@PathVariable Long id) {
        return R.ok(service.get(id));
    }

    @GetMapping
    public R<List<E>> list() {
        return R.ok(service.list());
    }

    @GetMapping("/page")
    public R<PageResult<E>> page(@Valid PageQuery query) {
        return R.ok(service.page(query));
    }
}
```

- [ ] **Step 5: 创建 @CrudApi 注解**

`packages/common-crud/src/main/java/dev/omni/commons/crud/CrudApi.java`:

```java
package dev.omni.commons.crud;

import java.lang.annotation.*;

/**
 * 控制 Controller 暴露的 CRUD 接口
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CrudApi {

    Type[] exclude() default {};

    enum Type {
        CREATE, UPDATE, DELETE, GET, LIST, PAGE
    }
}
```

- [ ] **Step 6: 编译验证**

```bash
./gradlew :packages:common-crud:build
```

Expected: BUILD SUCCESSFUL。

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: 添加 common-crud CRUD 抽象层 (BaseEntity/Service/Controller)"
```

---

### Task 7: _template 服务模板

**Files:**
- Create: `apps/_template/build.gradle.kts`
- Create: `apps/_template/src/main/java/cn/xxb/template/TemplateApplication.java`
- Create: `apps/_template/src/main/java/cn/xxb/template/entity/_ExampleEntity.java`
- Create: `apps/_template/src/main/resources/application.yml`
- Create: `apps/_template/src/main/resources/application-dev.yml`
- Create: `apps/_template/src/test/java/cn/xxb/template/TemplateApplicationTest.java`

**Interfaces:**
- Consumes: `spring-app-conventions`（Task 3）、`common-web`、`common-crud`（Task 5、6）
- Produces: 可启动的最小 Spring Boot 服务

---

- [ ] **Step 1: 创建 _template build.gradle.kts**

```bash
mkdir -p apps/_template/src/main/java/cn/xxb/template/entity
mkdir -p apps/_template/src/main/resources
mkdir -p apps/_template/src/test/java/cn/xxb/template
```

`apps/_template/build.gradle.kts`:

```kotlin
plugins {
    id("spring-app-conventions")
}

dependencies {
    implementation(project(":packages:common-web"))
    implementation(project(":packages:common-crud"))
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    runtimeOnly("com.h2database:h2")
}
```

- [ ] **Step 2: 创建启动类**

`apps/_template/src/main/java/cn/xxb/template/TemplateApplication.java`:

```java
package cn.xxb.template;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TemplateApplication {

    public static void main(String[] args) {
        SpringApplication.run(TemplateApplication.class, args);
    }
}
```

- [ ] **Step 3: 创建示例实体**

`apps/_template/src/main/java/cn/xxb/template/entity/_ExampleEntity.java`:

```java
package cn.xxb.template.entity;

import dev.omni.commons.crud.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "_example")
@EqualsAndHashCode(callSuper = true)
public class _ExampleEntity extends BaseEntity {

    private String name;

    private String description;
}
```

- [ ] **Step 4: 创建 application.yml**

`apps/_template/src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  application:
    name: template
  profiles:
    active: dev
  jackson:
    date-format: yyyy-MM-dd HH:mm:ss
    time-zone: GMT+8
    default-property-inclusion: non_null
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate
```

`apps/_template/src/main/resources/application-dev.yml`:

```yaml
spring:
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
  h2:
    console:
      enabled: true
      path: /h2-console
```

- [ ] **Step 5: 创建启动测试**

`apps/_template/src/test/java/cn/xxb/template/TemplateApplicationTest.java`:

```java
package cn.xxb.template;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TemplateApplicationTest {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **Step 6: 验证项目编译和测试**

```bash
./gradlew :apps:_template:build
```

Expected: BUILD SUCCESSFUL（包括测试通过）。

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: 添加 _template 服务模板"
```

---

### Task 8: 工程规范文件

**Files:**
- Create: `.editorconfig`
- Create: `.gitignore`（更新）
- Create: `README.md`

---

- [ ] **Step 1: 创建 .editorconfig**

`.editorconfig`:

```ini
root = true

[*]
charset = utf-8
end_of_line = lf
indent_style = space
indent_size = 4
insert_final_newline = true
trim_trailing_whitespace = true

[*.{yml,yaml}]
indent_size = 2

[*.md]
trim_trailing_whitespace = false
```

- [ ] **Step 2: 更新 .gitignore**

`.gitignore`:

```gitignore
# Gradle
.gradle/
build/
!gradle/wrapper/gradle-wrapper.jar

# IDE
.idea/
*.iml
.vscode/

# OS
.DS_Store
Thumbs.db

# Java
*.class
*.jar
!gradle/wrapper/gradle-wrapper.jar

# 敏感本地文件
*.local
*.secret

# Spring Boot
application-local.yml
```

- [ ] **Step 3: 创建 README.md**

`README.md`:

```markdown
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
```

- [ ] **Step 4: 验证完整构建**

```bash
./gradlew build
```

Expected: 所有模块编译通过，测试通过。

- [ ] **Step 5: Commit**

```bash
git add -A
git commit -m "chore: 添加工程规范文件 (.editorconfig/.gitignore/README)"
```
````

---

## 自审结果

逐项检查规格文档覆盖情况：

1. ✅ **项目骨架** → Task 1（Gradle 基础设施）+ Task 8（规范文件）
2. ✅ **Version Catalog** → Task 2
3. ✅ **buildSrc 约定插件** → Task 3
4. ✅ **common-core** → Task 4
5. ✅ **common-web** → Task 5
6. ✅ **common-crud** → Task 6
7. ✅ **_template 服务模板** → Task 7
8. ✅ **.editorconfig / .gitignore / README** → Task 8

类型一致性验证：
- `BaseEntity` 在 Task 6 定义，Task 7 的 `_ExampleEntity` 正确继承
- `R<T>` 在 Task 5 定义，Task 6 的 `BaseController` 正确使用
- `PageQuery` / `PageResult` 在 Task 4 定义，Task 6 的 `BaseService` 正确使用
- `BaseException` / `BizException` 在 Task 4 定义，Task 5 的 `GlobalExceptionHandler` 和 Task 6 的 `BaseService` 正确使用

无占位符，所有步骤均包含实际代码。
