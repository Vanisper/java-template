# 架构重置 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 把 commons 里的应用策略拆走、把 `common-scope` 迁成 `biz-scope`，并让 Entity + 空 Service + 空 Controller 真正具备搜索、接口裁剪和方法级权限。

**Architecture:** 三层：`packages/common-*`（能力）→ `packages/biz-*`（带实体的业务套件）→ `apps/*`（策略与本服务模块）。CRUD 以 Entity 为 API 模型；`SecurityFilterChain` / CORS / H2 只存在于应用。实现按规格分三阶段，每阶段 `./gradlew test` 必须通过。

**Tech Stack:** Java 21, Gradle Kotlin DSL, Spring Boot 4.1.0, JPA, JUnit 5, Spring Security, AspectJ

## Global Constraints

- Java 21 toolchain；Spring Boot 4.1.0
- common 模块 groupId = `dev.omni.commons`；biz 模块 groupId = `dev.omni.biz`
- `common` 不依赖 `biz` 或 `apps`
- Entity 即 API；登录等特殊接口允许独立类型
- HTTP：REST 动词；列表/分页为 `POST /list`、`POST /page`
- 更新：入参 null = 不改；空字符串会写库；本轮不做清空字段
- 不实现 `@Meta` / `@Desensitize` / `@NullEnable`；不接 Redis / MinIO
- 业务异常 `BizException`：HTTP 200，错误在 `R.code`（未开放接口为 405）
- 提交信息：Conventional Commits，英文 type，中文 subject，header ≤ 72
- 规格原文：`docs/superpowers/specs/2026-08-13-architecture-reset.md`

---

## File map

**阶段 1 — 边界**

- Create: `packages/common-core/src/main/java/dev/omni/commons/core/tree/ITree.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/tree/TreeUtil.java`
- Create: `packages/common-core/src/test/java/dev/omni/commons/core/tree/TreeUtilTest.java`
- Create: `buildSrc/src/main/kotlin/biz-conventions.gradle.kts`
- Create: `packages/biz-scope/**`（从 common-scope 迁包）
- Delete: `packages/common-scope/**`
- Modify: `settings.gradle.kts`、`apps/admin-server/build.gradle.kts`、`AdminApplication.java`、scope 相关 Controller / DataInitializer
- Modify: `packages/common-security/.../SecurityAutoConfiguration.java`（删除 FilterChain）
- Create: `apps/admin-server/src/main/java/cn/xxb/admin/config/SecurityConfig.java`
- Modify: `H2ConsoleConfig.java`（`@Profile("dev")`）
- Delete: `packages/common-web/.../WebMvcConfig.java`；从 AutoConfiguration.imports 移除

**阶段 2 — CRUD DX**

- Modify: `packages/common-core/.../PageQuery.java` → 泛型，并新增 `QueryRequest.java`
- Create: `packages/common-crud/.../BaseRepository.java`
- Create: `packages/common-crud/.../Search.java`、`ReadOnly.java`、`QueryHelper.java`、`EntityWriteSupport.java`、`CrudApiSupport.java`、`CrudApiInterceptor.java`、`CrudAutoConfiguration.java`
- Modify: `BaseEntity.java`、`BaseService.java`、`BaseController.java`、`CrudApi.java`
- Create: 对应 `src/test/java` 单测
- Create: `packages/common-security/.../aop/AuthorizationAspect.java`、`PermissionSupport.java`
- Modify: `SecurityContext.java`、`SecurityExceptionHandler.java`、`SecurityAutoConfiguration.java`、security `build.gradle.kts`

**阶段 3 — 应用对齐**

- Modify: admin 各 `*Repository`（CRUD 实体改 `BaseRepository`）、实体 `@Search` / 校验组、`UserService.beforeUpdate`
- Create: `apps/admin-server/src/test/java/cn/xxb/admin/SecurityAccessTest.java`
- Modify: `README.md`、旧规格文首说明

关联表 `SysUserRoleRepository` / `SysRoleMenuRepository` **不要**改成 `BaseRepository`（主键不是 `Long` + `BaseEntity`）。

---

### Task 1: ITree + TreeUtil

**Files:**
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/tree/ITree.java`
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/tree/TreeUtil.java`
- Test: `packages/common-core/src/test/java/dev/omni/commons/core/tree/TreeUtilTest.java`

**Interfaces:**
- Consumes: 无
- Produces: `ITree<T>`（`getId` / `getParentId` / `getSort` / `getChildren` / `setChildren`）；`TreeUtil.buildTree(List<T>)` → 根列表，且必须 `setChildren`

- [ ] **Step 1: 写失败测试**

```java
package dev.omni.commons.core.tree;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TreeUtilTest {

    static class Node implements ITree<Node> {
        private Long id;
        private Long parentId;
        private Integer sort;
        private List<Node> children;

        Node(Long id, Long parentId, Integer sort) {
            this.id = id;
            this.parentId = parentId;
            this.sort = sort;
        }

        @Override public Long getId() { return id; }
        @Override public Long getParentId() { return parentId; }
        @Override public Integer getSort() { return sort; }
        @Override public List<Node> getChildren() { return children; }
        @Override public void setChildren(List<Node> children) { this.children = children; }
    }

    @Test
    void emptyListReturnsEmpty() {
        assertTrue(TreeUtil.buildTree(List.<Node>of()).isEmpty());
        assertTrue(TreeUtil.buildTree(null).isEmpty());
    }

    @Test
    void singleRootHasEmptyChildren() {
        Node root = new Node(1L, null, 1);
        List<Node> tree = TreeUtil.buildTree(List.of(root));
        assertEquals(1, tree.size());
        assertEquals(1L, tree.get(0).getId());
        assertNotNull(tree.get(0).getChildren());
        assertTrue(tree.get(0).getChildren().isEmpty());
    }

    @Test
    void nestedChildrenAreAttachedAndSorted() {
        Node root = new Node(1L, null, 1);
        Node c2 = new Node(3L, 1L, 2);
        Node c1 = new Node(2L, 1L, 1);
        Node gc = new Node(4L, 2L, null);
        List<Node> tree = TreeUtil.buildTree(List.of(c2, gc, root, c1));
        assertEquals(1, tree.size());
        assertEquals(List.of(2L, 3L), tree.get(0).getChildren().stream().map(Node::getId).toList());
        assertEquals(4L, tree.get(0).getChildren().get(0).getChildren().get(0).getId());
    }

    @Test
    void multipleRootsSortedBySortNullsLast() {
        Node a = new Node(1L, null, 2);
        Node b = new Node(2L, null, 1);
        Node c = new Node(3L, null, null);
        List<Node> tree = TreeUtil.buildTree(new ArrayList<>(List.of(a, c, b)));
        assertEquals(List.of(2L, 1L, 3L), tree.stream().map(Node::getId).toList());
    }
}
```

- [ ] **Step 2: 跑测试确认失败**

Run: `./gradlew :packages:common-core:test --tests dev.omni.commons.core.tree.TreeUtilTest`

Expected: FAIL（`ITree` / `TreeUtil` 不存在）

- [ ] **Step 3: 实现**

`ITree.java`:

```java
package dev.omni.commons.core.tree;

import java.util.List;

public interface ITree<T extends ITree<T>> {
    Long getId();
    Long getParentId();
    Integer getSort();
    List<T> getChildren();
    void setChildren(List<T> children);
}
```

`TreeUtil.java`:

```java
package dev.omni.commons.core.tree;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public final class TreeUtil {

    private TreeUtil() {}

    public static <T extends ITree<T>> List<T> buildTree(List<T> flatList) {
        if (flatList == null || flatList.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<T>> byParent = flatList.stream()
                .filter(n -> n.getParentId() != null)
                .collect(Collectors.groupingBy(ITree::getParentId));
        List<T> roots = flatList.stream()
                .filter(n -> n.getParentId() == null)
                .sorted(sortOrder())
                .collect(Collectors.toCollection(ArrayList::new));
        for (T root : roots) {
            fill(root, byParent);
        }
        return roots;
    }

    private static <T extends ITree<T>> void fill(T parent, Map<Long, List<T>> byParent) {
        List<T> children = byParent.getOrDefault(parent.getId(), new ArrayList<>());
        children.sort(sortOrder());
        parent.setChildren(children);
        for (T child : children) {
            fill(child, byParent);
        }
    }

    private static <T extends ITree<T>> Comparator<T> sortOrder() {
        return Comparator.comparing(ITree::getSort, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(n -> Objects.requireNonNullElse(n.getId(), 0L));
    }
}
```

- [ ] **Step 4: 跑测试确认通过**

Run: `./gradlew :packages:common-core:test --tests dev.omni.commons.core.tree.TreeUtilTest`

Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add packages/common-core/src/main/java/dev/omni/commons/core/tree packages/common-core/src/test/java/dev/omni/commons/core/tree
git commit -m "$(cat <<'EOF'
feat(core): 新增 ITree 与 TreeUtil 通用树构建

EOF
)"
```

---

### Task 2: common-scope → biz-scope

**Files:**
- Create: `buildSrc/src/main/kotlin/biz-conventions.gradle.kts`
- Create: `packages/biz-scope/build.gradle.kts` 及 `src/main/java/dev/omni/biz/scope/**`
- Create: `packages/biz-scope/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
- Delete: `packages/common-scope/**`
- Modify: `settings.gradle.kts`

**Interfaces:**
- Consumes: `ITree`、`TreeUtil`、`BaseEntity`
- Produces: `dev.omni.biz.scope.entity.Scope`（实现 `ITree<Scope>`）、`ScopeType`、`ScopeRepository`、`ScopeTypeRepository`；groupId `dev.omni.biz`

- [ ] **Step 1: 加 biz-conventions 并改 settings**

`buildSrc/src/main/kotlin/biz-conventions.gradle.kts`:

```kotlin
plugins {
    id("library-conventions")
}

group = "dev.omni.biz"
```

`settings.gradle.kts` 的 packages include 中，把 `":packages:common-scope"` 换成 `":packages:biz-scope"`。

- [ ] **Step 2: 写 biz-scope 模块（不要保留 ScopeTreeBuilder）**

`packages/biz-scope/build.gradle.kts`:

```kotlin
plugins {
    id("biz-conventions")
    id("io.spring.dependency-management")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.boot:spring-boot-dependencies:4.1.0")
    }
}

dependencies {
    api(project(":packages:common-crud"))
    api("org.springframework.boot:spring-boot-starter-data-jpa")
}
```

`Scope.java`：包名 `dev.omni.biz.scope.entity`；`implements ITree<Scope>`；字段与现 `common-scope` 的 Scope 相同（parentId / typeId / code / name / sort / children）。

`ScopeType.java`：包名 `dev.omni.biz.scope.entity`；内容与现文件相同，只改 package。

`ScopeRepository.java` / `ScopeTypeRepository.java`：包名 `dev.omni.biz.scope.repository`；仍 `extends JpaRepository<..., Long>`（`BaseRepository` 在 Task 6 才出现）。方法签名保持 `findByTypeId` / `findByParentId` / `findByTypeIdAndParentId` / `findByCode`。

`ScopeAutoConfiguration.java`：包名 `dev.omni.biz.scope.config`；空 `@AutoConfiguration` 类。

`AutoConfiguration.imports` 一行：

```
dev.omni.biz.scope.config.ScopeAutoConfiguration
```

- [ ] **Step 3: 删除旧模块**

```bash
git rm -r packages/common-scope
```

- [ ] **Step 4: 编译 biz-scope**

Run: `./gradlew :packages:biz-scope:compileJava`

Expected: SUCCESS。此时 admin-server 会编不过，下一任务立刻改引用。

- [ ] **Step 5: Commit**

```bash
git add buildSrc/src/main/kotlin/biz-conventions.gradle.kts settings.gradle.kts packages/biz-scope
git commit -m "$(cat <<'EOF'
refactor(scope): 将 common-scope 迁为 biz-scope

EOF
)"
```

---

### Task 3: admin-server 改接到 biz-scope

**Files:**
- Modify: `apps/admin-server/build.gradle.kts`
- Modify: `apps/admin-server/src/main/java/cn/xxb/admin/AdminApplication.java`
- Modify: `apps/admin-server/src/main/java/cn/xxb/admin/config/DataInitializer.java`
- Modify: `apps/admin-server/src/main/java/cn/xxb/admin/module/scope/ScopeController.java`
- Modify: `apps/admin-server/src/main/java/cn/xxb/admin/module/scope/ScopeTypeController.java`
- Modify: `docs/superpowers/specs/2026-08-12-common-scope.md`（文首加取代说明）

**Interfaces:**
- Consumes: `dev.omni.biz.scope.*`、`TreeUtil.buildTree`
- Produces: admin 编译通过；`GET /api/scope/tree/{typeId}` 使用 `TreeUtil`

- [ ] **Step 1: 改依赖与扫描包**

`build.gradle.kts`：`common-scope` → `project(":packages:biz-scope")`。

`AdminApplication.java`：

```java
@EntityScan(basePackages = {"cn.xxb.admin", "dev.omni.biz.scope"})
@EnableJpaRepositories(basePackages = {"cn.xxb.admin", "dev.omni.biz.scope"})
```

- [ ] **Step 2: 改 import**

所有 `dev.omni.commons.scope` 改为 `dev.omni.biz.scope`。

`ScopeController.tree`：

```java
import dev.omni.commons.core.tree.TreeUtil;
import dev.omni.biz.scope.entity.Scope;
import dev.omni.biz.scope.repository.ScopeRepository;

@GetMapping("/tree/{typeId}")
public R<List<Scope>> tree(@PathVariable Long typeId) {
    List<Scope> list = scopeRepository.findByTypeId(typeId);
    return R.ok(TreeUtil.buildTree(list));
}
```

注释里的「common-scope」改成「biz-scope」。

- [ ] **Step 3: 旧规格文首加一句**

`docs/superpowers/specs/2026-08-12-common-scope.md` 标题下增加：

```markdown
> 已被 `packages/biz-scope` 取代，见 `2026-08-13-architecture-reset.md`。
```

- [ ] **Step 4: 编译 admin**

Run: `./gradlew :apps:admin-server:compileJava :apps:admin-server:test`

Expected: SUCCESS（现有 `contextLoads` 通过）

- [ ] **Step 5: Commit**

```bash
git add apps/admin-server docs/superpowers/specs/2026-08-12-common-scope.md
git commit -m "$(cat <<'EOF'
refactor(admin): 范围模块改依赖 biz-scope

EOF
)"
```

---

### Task 4: 安全策略收回 admin-server

**Files:**
- Modify: `packages/common-security/src/main/java/dev/omni/commons/security/config/SecurityAutoConfiguration.java`
- Modify: `packages/common-security/src/main/java/dev/omni/commons/security/config/SecurityExceptionHandler.java`
- Create: `apps/admin-server/src/main/java/cn/xxb/admin/config/SecurityConfig.java`
- Modify: `apps/admin-server/src/main/java/cn/xxb/admin/config/H2ConsoleConfig.java`
- Modify: `docs/superpowers/specs/2026-08-12-common-security.md`（FilterChain 段落加作废说明）

**Interfaces:**
- Consumes: `JwtService`、`JwtAuthenticationFilter`、`JwtProperties.getExcludePaths()`
- Produces: commons **不**注册 `SecurityFilterChain`；Filter Bean 带 `@ConditionalOnMissingBean`；admin 提供 FilterChain（白名单只读 yml）；H2 Console 仅 `dev`

- [ ] **Step 1: 改 commons 自动配置**

`SecurityAutoConfiguration` 去掉 `@EnableWebSecurity`、`@EnableMethodSecurity`、整个 `securityFilterChain` 方法及相关 import。保留：

```java
@AutoConfiguration
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtService jwtService(JwtProperties jwtProperties) {
        return new JwtService(jwtProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtService jwtService, JwtProperties jwtProperties) {
        return new JwtAuthenticationFilter(jwtService, jwtProperties);
    }
}
```

`SecurityExceptionHandler` 增加（文案与现有 401/403 一致）：

```java
@ExceptionHandler(UnauthorizedException.class)
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public R<Void> handleUnauthorized(UnauthorizedException e) {
    log.warn("认证失败: {}", e.getMessage());
    return R.fail(401, "未登录或令牌已过期");
}

@ExceptionHandler(ForbiddenException.class)
@ResponseStatus(HttpStatus.FORBIDDEN)
public R<Void> handleForbidden(ForbiddenException e) {
    log.warn("权限不足: {}", e.getMessage());
    return R.fail(403, "权限不足");
}
```

- [ ] **Step 2: admin SecurityConfig**

```java
package cn.xxb.admin.config;

import dev.omni.commons.security.jwt.JwtAuthenticationFilter;
import dev.omni.commons.security.jwt.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationFilter jwtAuthenticationFilter,
                                                   JwtProperties jwtProperties) throws Exception {
        String[] excludes = jwtProperties.getExcludePaths();
        http
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    if (excludes != null && excludes.length > 0) {
                        auth.requestMatchers(excludes).permitAll();
                    }
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

确认 `apps/admin-server/src/main/resources/application.yml` 的 `jwt.exclude-paths` 已包含 `/api/auth/login`、`/api/auth/refresh`、`/h2-console/**`、`/actuator/health`、`/error`。不要在 Java 里再写一份路径。

`H2ConsoleConfig` 类上加 `@Profile("dev")`。

- [ ] **Step 3: 旧规格作废说明**

在 `docs/superpowers/specs/2026-08-12-common-security.md` 的 `SecurityAutoConfiguration` 小节上方加：

```markdown
> FilterChain / 路径放行已收回应用，见 `2026-08-13-architecture-reset.md` §4。
```

- [ ] **Step 4: 测试**

Run: `./gradlew :packages:common-security:compileJava :apps:admin-server:test`

Expected: PASS。`contextLoads` 在 `dev` profile 下应能起来（yml 默认 `spring.profiles.active: dev`）。

- [ ] **Step 5: Commit**

```bash
git add packages/common-security apps/admin-server/src/main/java/cn/xxb/admin/config docs/superpowers/specs/2026-08-12-common-security.md
git commit -m "$(cat <<'EOF'
refactor(security): FilterChain 从 commons 下放到应用

EOF
)"
```

---

### Task 5: 删除 commons 全局 CORS

**Files:**
- Delete: `packages/common-web/src/main/java/dev/omni/commons/web/config/WebMvcConfig.java`
- Modify: `packages/common-web/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

**Interfaces:**
- Consumes: 无
- Produces: commons 不再注册 CORS；`JacksonConfig` / `GlobalExceptionHandler` 保留

- [ ] **Step 1: 删除 WebMvcConfig，并从 imports 去掉对应行**

imports 仅保留：

```
dev.omni.commons.web.adv.GlobalExceptionHandler
dev.omni.commons.web.config.JacksonConfig
```

- [ ] **Step 2: 阶段 1 回归**

Run: `./gradlew test`

Expected: PASS

- [ ] **Step 3: Commit**

```bash
git add packages/common-web
git commit -m "$(cat <<'EOF'
refactor(web): 移除 commons 中的全局 CORS

EOF
)"
```

---

### Task 6: QueryRequest、泛型 PageQuery、BaseRepository

**Files:**
- Create: `packages/common-core/src/main/java/dev/omni/commons/core/model/QueryRequest.java`
- Modify: `packages/common-core/src/main/java/dev/omni/commons/core/model/PageQuery.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseRepository.java`
- Modify: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseService.java`（先改类型，使项目能编译：`page(PageQuery<E>)`；`list()` 暂留，Task 9 再换成 `QueryRequest`）
- Modify: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseController.java`（`page` 参数改为 `PageQuery<E>`，仍可暂时 GET，Task 9 改 POST）

**Interfaces:**
- Consumes: 现有 `PageResult`
- Produces: `QueryRequest<E>`（`filter` / `sortField` 默认 `"id"` / `sortDirection` 默认 `"DESC"`）；`PageQuery<E> extends QueryRequest<E>`（`pageNum=1`、`pageSize=20`）；`BaseRepository<E extends BaseEntity> extends JpaRepository<E,Long>, JpaSpecificationExecutor<E>`

- [ ] **Step 1: 实现模型与仓库接口**

`QueryRequest.java`:

```java
package dev.omni.commons.core.model;

import lombok.Data;

@Data
public class QueryRequest<E> {
    private E filter;
    private String sortField = "id";
    private String sortDirection = "DESC";
}
```

`PageQuery.java` 整文件替换为：

```java
package dev.omni.commons.core.model;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PageQuery<E> extends QueryRequest<E> {
    private int pageNum = 1;
    private int pageSize = 20;

    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
```

`BaseRepository.java`:

```java
package dev.omni.commons.crud;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

@NoRepositoryBean
public interface BaseRepository<E extends BaseEntity>
        extends JpaRepository<E, Long>, JpaSpecificationExecutor<E> {
}
```

- [ ] **Step 2: 让 BaseService / BaseController 能编译**

`BaseService`：`page(PageQuery query)` 改为 `page(PageQuery<E> query)`；`page(..., Specification)` 同样加上 `<E>`。暂时仍用 `Sort.by(DESC, "id")`（Task 7 再接 QueryHelper 排序）。

`BaseController.page`：`PageQuery query` → `PageQuery<E> query`。

- [ ] **Step 3: 编译**

Run: `./gradlew :packages:common-core:compileJava :packages:common-crud:compileJava :apps:admin-server:compileJava`

Expected: SUCCESS

- [ ] **Step 4: Commit**

```bash
git add packages/common-core/src/main/java/dev/omni/commons/core/model packages/common-crud/src/main/java/dev/omni/commons/crud
git commit -m "$(cat <<'EOF'
feat(crud): 引入 QueryRequest 与 BaseRepository

EOF
)"
```

---

### Task 7: @Search + QueryHelper

**Files:**
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/Search.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/QueryHelper.java`
- Test: `packages/common-crud/src/test/java/dev/omni/commons/crud/QueryHelperTest.java`

**Interfaces:**
- Consumes: 实体字段、`@Search`、`jakarta.persistence.Transient`
- Produces: `QueryHelper.describe(Object)` → `List<Criterion>`；`toSpecification(E filter)`；`resolveSort(Class<?>, String, String)`（非法字段回退 `id DESC`）

`Criterion` 放在 `QueryHelper` 内：`record Criterion(String path, Mode mode, Object value)`，`Mode { EQUAL, LIKE_PREFIX, LIKE_CONTAINS }`。

规则（必须写进测试）：

- 未标 `@Search` 的非空字符串 / 数字 / 布尔 → `EQUAL`
- `@Search` 字符串 → `LIKE_PREFIX`；`fullLike=true` → `LIKE_CONTAINS`
- `null`、空字符串不产出条件
- `@Transient`、`Collection` 忽略
- 其它对象：若有 `getId()` 且 id 非 null，产出 `field.id` 的 `EQUAL`

- [ ] **Step 1: 写失败测试**

```java
package dev.omni.commons.crud;

import jakarta.persistence.Transient;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class QueryHelperTest {

    static class Rel {
        Long id;
        String name;
        Long getId() { return id; }
    }

    static class Sample {
        String code;
        @Search String name;
        @Search(fullLike = true) String remark;
        String blank;
        @Transient String token;
        Rel parent;
        List<String> tags;
        Long id;
    }

    @Test
    void describeMatchesSpecRules() {
        Sample f = new Sample();
        f.code = "A";
        f.name = "n";
        f.remark = "r";
        f.blank = "";
        f.token = "secret";
        f.parent = new Rel();
        f.parent.id = 9L;
        f.parent.name = "x";
        f.tags = List.of("a");

        List<QueryHelper.Criterion> cs = QueryHelper.describe(f);
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("code") && c.mode() == QueryHelper.Mode.EQUAL && c.value().equals("A")));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("name") && c.mode() == QueryHelper.Mode.LIKE_PREFIX));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("remark") && c.mode() == QueryHelper.Mode.LIKE_CONTAINS));
        assertTrue(cs.stream().noneMatch(c -> c.path().equals("blank") || c.path().equals("token") || c.path().equals("tags")));
        assertTrue(cs.stream().anyMatch(c -> c.path().equals("parent.id") && c.value().equals(9L)));
    }

    @Test
    void invalidSortFallsBackToIdDesc() {
        Sort sort = QueryHelper.resolveSort(Sample.class, "notAField", "ASC");
        assertEquals("id: DESC", sort.toString());
    }

    @Test
    void validSortFieldAccepted() {
        Sort sort = QueryHelper.resolveSort(Sample.class, "name", "ASC");
        assertEquals("name: ASC", sort.toString());
    }
}
```

- [ ] **Step 2: 跑测试确认失败**

Run: `./gradlew :packages:common-crud:test --tests dev.omni.commons.crud.QueryHelperTest`

Expected: FAIL

- [ ] **Step 3: 实现 `@Search` 与 `QueryHelper`**

`Search.java`：`@Target({FIELD, METHOD})` `@Retention(RUNTIME)`，`boolean fullLike() default false`。

`QueryHelper`：用反射扫字段（含父类）；`setAccessible(true)`。`toSpecification` 按 `Criterion` 组 `cb.and`：EQUAL → `cb.equal`；LIKE_PREFIX → `cb.like(path, value+"%")`；LIKE_CONTAINS → `cb.like(path, "%"+value+"%")`。嵌套 path 用 `root.get("parent").get("id")`。`filter==null` 时 Specification 为 `cb.conjunction()`。

`resolveSort`：方向仅 `ASC`/`DESC`（忽略大小写），其它当 DESC。字段必须是实体层级上非 static、非 transient 的持久化字段名。

- [ ] **Step 4: 跑测试确认通过**

Run: `./gradlew :packages:common-crud:test --tests dev.omni.commons.crud.QueryHelperTest`

Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add packages/common-crud/src/main/java/dev/omni/commons/crud/Search.java packages/common-crud/src/main/java/dev/omni/commons/crud/QueryHelper.java packages/common-crud/src/test/java/dev/omni/commons/crud/QueryHelperTest.java
git commit -m "$(cat <<'EOF'
feat(crud): 按实体字段生成查询条件

EOF
)"
```

---

### Task 8: @ReadOnly + 写入语义（省略不覆盖）

**Files:**
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/ReadOnly.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/EntityWriteSupport.java`
- Modify: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseEntity.java`（`createTime`/`updateTime` 加 `@ReadOnly`）
- Modify: `packages/common-crud/src/main/java/dev/omni/commons/crud/BaseService.java`（create/update 流程）
- Test: `packages/common-crud/src/test/java/dev/omni/commons/crud/EntityWriteSupportTest.java`

**Interfaces:**
- Consumes: 反射字段、`@ReadOnly`、`@Transient`
- Produces: `EntityWriteSupport.excludeReadOnly(Object)`；`copyNonNull(Object source, Object target)`（跳过 `id`、`@ReadOnly`、`@Transient`、static）；`BaseService.create` 先 exclude 再 `beforeCreate`；`update` 加载 exist → exclude incoming → copyNonNull → `beforeUpdate(incoming, exist)` → `save(exist)`

**钩子约定：** `beforeUpdate` 之后保存的是 `exist`。应用若改密码，必须写 `exist`（Task 11 改 `UserService`）。

- [ ] **Step 1: 写失败测试**

```java
package dev.omni.commons.crud;

import jakarta.persistence.Transient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityWriteSupportTest {

    static class Sample extends BaseEntity {
        String name;
        @ReadOnly String code;
        @Transient String token;
        String getName() { return name; }
        void setName(String name) { this.name = name; }
        String getCode() { return code; }
        void setCode(String code) { this.code = code; }
        String getToken() { return token; }
        void setToken(String token) { this.token = token; }
    }

    @Test
    void excludeReadOnlyClearsAnnotatedAndAuditFields() {
        Sample s = new Sample();
        s.setName("n");
        s.setCode("hack");
        s.setCreateTime(java.time.LocalDateTime.now());
        EntityWriteSupport.excludeReadOnly(s);
        assertEquals("n", s.getName());
        assertNull(s.getCode());
        assertNull(s.getCreateTime());
    }

    @Test
    void copyNonNullSkipsNullReadOnlyTransientAndId() {
        Sample dest = new Sample();
        dest.setId(1L);
        dest.setName("old");
        dest.setCode("keep");
        dest.setToken("t0");
        Sample src = new Sample();
        src.setId(99L);
        src.setName("new");
        src.setCode("ignored");
        src.setToken("t1");
        EntityWriteSupport.copyNonNull(src, dest);
        assertEquals(1L, dest.getId());
        assertEquals("new", dest.getName());
        assertEquals("keep", dest.getCode());
        assertEquals("t0", dest.getToken());
    }

    @Test
    void copyDoesNotOverwriteWithNull() {
        Sample dest = new Sample();
        dest.setName("old");
        Sample src = new Sample();
        src.setName(null);
        EntityWriteSupport.copyNonNull(src, dest);
        assertEquals("old", dest.getName());
    }
}
```

- [ ] **Step 2: 跑测试确认失败**

Run: `./gradlew :packages:common-crud:test --tests dev.omni.commons.crud.EntityWriteSupportTest`

Expected: FAIL

- [ ] **Step 3: 实现并改 BaseService**

`ReadOnly`：`@Target(FIELD)` `@Retention(RUNTIME)`。

`EntityWriteSupport`：遍历类层级字段。`excludeReadOnly` 把带 `@ReadOnly` 的字段设 null。`copyNonNull` 跳过 `id` 字段名、`@ReadOnly`、`jakarta.persistence.Transient`、static。

`BaseService.create`：

```java
@Transactional
public Long create(E entity) {
    EntityWriteSupport.excludeReadOnly(entity);
    beforeCreate(entity);
    E saved = repository.save(entity);
    afterCreate(saved);
    return saved.getId();
}
```

`BaseService.update`：

```java
@Transactional
public void update(E entity) {
    if (entity.getId() == null) {
        throw BizException.of(400, "修改操作必须传入ID");
    }
    E exist = get(entity.getId());
    EntityWriteSupport.excludeReadOnly(entity);
    EntityWriteSupport.copyNonNull(entity, exist);
    beforeUpdate(entity, exist);
    repository.save(exist);
    afterUpdate(exist);
}
```

删掉 `entity.setCreateTime(exist.getCreateTime())`。

`repository` 字段先仍用 `JpaRepository`（Task 9 再换成 `BaseRepository` 并删掉 `specExecutor`）。

- [ ] **Step 4: 跑测试确认通过**

Run: `./gradlew :packages:common-crud:test --tests dev.omni.commons.crud.EntityWriteSupportTest`

Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add packages/common-crud
git commit -m "$(cat <<'EOF'
feat(crud): 只读字段清除与部分更新拷贝

EOF
)"
```

---

### Task 9: CRUD HTTP、@CrudApi 生效、查询接入

**Files:**
- Modify: `packages/common-crud/src/main/java/dev/omni/commons/crud/CrudApi.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/CrudApiSupport.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/CrudApiInterceptor.java`
- Create: `packages/common-crud/src/main/java/dev/omni/commons/crud/CrudAutoConfiguration.java`
- Create: `packages/common-crud/src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`
- Modify: `BaseController.java`、`BaseService.java`
- Test: `packages/common-crud/src/test/java/dev/omni/commons/crud/CrudApiSupportTest.java`

**Interfaces:**
- Consumes: `QueryHelper`、`QueryRequest`/`PageQuery`、`BaseRepository`
- Produces:
  - `CrudApi.include()` / `exclude()`；未标注 = 全开；include 非空只开 listed；否则 all-exclude
  - `CrudApiSupport.isAllowed(Class<?> controller, CrudApi.Type type)`
  - 拦截器：仅处理 `BaseController` 子类且方法名为 `create|update|delete|get|list|page`；未开放抛 `BizException.of(405, "接口未开放")`；自定义方法放行
  - HTTP：`POST /` create（`@Validated(Create.class)`）；`PUT /{id}` update（`@Validated(Update.class)`）；`DELETE /{id}`；`GET /{id}`；`POST /list`；`POST /page`
  - `BaseService.list(QueryRequest<E>)` / `page(PageQuery<E>)`：`spec = enhanceSpecification(QueryHelper.toSpecification(filter), filter)`，排序用 `QueryHelper.resolveSort`
  - `protected Specification<E> enhanceSpecification(Specification<E> spec, E filter) { return spec; }`
  - `BaseService` 只注入 `BaseRepository<E>`，删除 `specExecutor`

- [ ] **Step 1: 写 CrudApiSupport 失败测试**

```java
package dev.omni.commons.crud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CrudApiSupportTest {

    static class NoAnno {}

    @CrudApi
    static class AllOpen {}

    @CrudApi(exclude = CrudApi.Type.DELETE)
    static class NoDelete {}

    @CrudApi(include = {CrudApi.Type.GET, CrudApi.Type.LIST})
    static class OnlyRead {}

    @Test
    void unlabeledAllowsAll() {
        assertTrue(CrudApiSupport.isAllowed(NoAnno.class, CrudApi.Type.DELETE));
    }

    @Test
    void excludeRemovesOne() {
        assertTrue(CrudApiSupport.isAllowed(NoDelete.class, CrudApi.Type.GET));
        assertFalse(CrudApiSupport.isAllowed(NoDelete.class, CrudApi.Type.DELETE));
    }

    @Test
    void includeWinsOverDefault() {
        assertTrue(CrudApiSupport.isAllowed(OnlyRead.class, CrudApi.Type.GET));
        assertFalse(CrudApiSupport.isAllowed(OnlyRead.class, CrudApi.Type.CREATE));
    }
}
```

- [ ] **Step 2: 跑测试确认失败**

Run: `./gradlew :packages:common-crud:test --tests dev.omni.commons.crud.CrudApiSupportTest`

Expected: FAIL

- [ ] **Step 3: 实现注解、Support、Interceptor、Controller、Service、自动配置**

`CrudApi` 增加 `Type[] include() default {}`，保留 `exclude`。

`CrudApiSupport.isAllowed`：无注解 → true；`include.length>0` → include 含该 type；否则 `!exclude 含该 type`。

`CrudApiInterceptor implements HandlerInterceptor`：`preHandle` 里若 `handler` 是 `HandlerMethod`，bean 是 `BaseController` 子类，方法名映射：

```
create→CREATE, update→UPDATE, delete→DELETE, get→GET, list→LIST, page→PAGE
```

其它方法名直接 `return true`。不允许则 `throw BizException.of(405, "接口未开放")`。

`CrudAutoConfiguration`：

```java
@AutoConfiguration
public class CrudAutoConfiguration implements WebMvcConfigurer {
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new CrudApiInterceptor());
    }
}
```

imports 文件写入 `dev.omni.commons.crud.CrudAutoConfiguration`。

`BaseController` 完整方法集：

```java
@PostMapping
public R<Long> create(@Validated(BaseEntity.Create.class) @RequestBody E entity) {
    return R.ok(service.create(entity), "创建成功");
}

@PutMapping("/{id}")
public R<Void> update(@PathVariable Long id, @Validated(BaseEntity.Update.class) @RequestBody E entity) {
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

@PostMapping("/list")
public R<List<E>> list(@RequestBody(required = false) QueryRequest<E> query) {
    return R.ok(service.list(query != null ? query : new QueryRequest<>()));
}

@PostMapping("/page")
public R<PageResult<E>> page(@RequestBody(required = false) PageQuery<E> query) {
    return R.ok(service.page(query != null ? query : new PageQuery<>()));
}
```

删除原来的 `GET /` 与 `GET /page`。`@Validated` 用 `org.springframework.validation.annotation.Validated`。

`BaseService`：

```java
@Autowired
protected BaseRepository<E> repository;

public List<E> list(QueryRequest<E> query) {
    E filter = query == null ? null : query.getFilter();
    Specification<E> spec = enhanceSpecification(QueryHelper.toSpecification(filter), filter);
    Sort sort = QueryHelper.resolveSort(entityClass(),
            query == null ? "id" : query.getSortField(),
            query == null ? "DESC" : query.getSortDirection());
    return afterList(repository.findAll(spec, sort));
}

public PageResult<E> page(PageQuery<E> query) {
    PageQuery<E> q = query != null ? query : new PageQuery<>();
    E filter = q.getFilter();
    Specification<E> spec = enhanceSpecification(QueryHelper.toSpecification(filter), filter);
    Sort sort = QueryHelper.resolveSort(entityClass(), q.getSortField(), q.getSortDirection());
    PageRequest pageRequest = PageRequest.of(Math.max(q.getPageNum(), 1) - 1, q.getPageSize(), sort);
    Page<E> page = repository.findAll(spec, pageRequest);
    return PageResult.of(page.getTotalElements(), afterList(page.getContent()), q.getPageNum(), q.getPageSize());
}

protected Specification<E> enhanceSpecification(Specification<E> spec, E filter) {
    return spec;
}
```

`entityClass()`：从 `getClass()` 的泛型超类解析 `E`，解析失败则 `repository.findAll(...).` 不用 entityClass——`resolveSort` 需要 Class。实现：

```java
@SuppressWarnings("unchecked")
protected Class<E> entityClass() {
    Type t = getClass().getGenericSuperclass();
    while (t instanceof Class<?> c) {
        t = c.getGenericSuperclass();
    }
    if (t instanceof ParameterizedType p) {
        Type arg = p.getActualTypeArguments()[0];
        if (arg instanceof Class<?> c) {
            return (Class<E>) c;
        }
    }
    throw BizException.of(500, "无法解析实体类型");
}
```

内部类 `ScopeController.ScopeServiceImpl extends BaseService<Scope>` 这种，`getGenericSuperclass()` 就是 `BaseService<Scope>`，可以解析。

删除无参 `list()` 和 `list(Specification)` / `page(query, spec)` 重载，避免两套 API。

- [ ] **Step 4: 跑测试并编译应用**

Run: `./gradlew :packages:common-crud:test :apps:admin-server:compileJava :apps:_template:compileJava`

Expected: Support 测试 PASS；admin/_template 编译 SUCCESS（Controller 继承新 HTTP，自定义 `GET /tree` 仍在）

- [ ] **Step 5: Commit**

```bash
git add packages/common-crud
git commit -m "$(cat <<'EOF'
feat(crud): 生效 CrudApi 并切换列表分页接口

EOF
)"
```

---

### Task 10: 权限注解可运行

**Files:**
- Modify: `packages/common-security/build.gradle.kts`（加 `spring-boot-starter-aspectj`）
- Modify: `packages/common-security/src/main/java/dev/omni/commons/security/core/SecurityContext.java`
- Create: `packages/common-security/src/main/java/dev/omni/commons/security/aop/PermissionSupport.java`
- Create: `packages/common-security/src/main/java/dev/omni/commons/security/aop/AuthorizationAspect.java`
- Modify: `SecurityAutoConfiguration.java`（注册 Aspect Bean）
- Modify: `RequirePermission.java` / `RequireRole.java` 注释（去掉「结合 @PreAuthorize」）
- Test: `packages/common-security/src/test/java/dev/omni/commons/security/aop/PermissionSupportTest.java`

**Interfaces:**
- Consumes: `SecurityContext`、`UnauthorizedException`、`ForbiddenException`
- Produces: `hasAnyRole(String...)` / `hasAnyPermission(String...)`（任一匹配）；`PermissionSupport.assertPermission(String[])` / `assertRole(String[])`：未登录抛 Unauthorized（message `未登录或令牌已过期`），不匹配抛 Forbidden（`权限不足`）；Aspect：方法注解优先于类注解；两种注解同时存在则都要过（AND）

- [ ] **Step 1: 写失败测试**

```java
package dev.omni.commons.security.aop;

import dev.omni.commons.security.core.SecurityContext;
import dev.omni.commons.security.core.SecurityUser;
import dev.omni.commons.security.exception.ForbiddenException;
import dev.omni.commons.security.exception.UnauthorizedException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PermissionSupportTest {

    @AfterEach
    void cleanup() {
        SecurityContext.clear();
    }

    static SecurityUser user(List<String> roles, List<String> perms) {
        return new SecurityUser() {
            @Override public Long getId() { return 1L; }
            @Override public String getUsername() { return "u"; }
            @Override public Collection<String> getRoles() { return roles; }
            @Override public Collection<String> getPermissions() { return perms; }
        };
    }

    @Test
    void unauthenticatedThrows401() {
        assertThrows(UnauthorizedException.class,
                () -> PermissionSupport.assertPermission(new String[]{"a"}));
    }

    @Test
    void missingPermissionThrows403() {
        SecurityContext.set(user(List.of("r"), List.of("b")));
        assertThrows(ForbiddenException.class,
                () -> PermissionSupport.assertPermission(new String[]{"a"}));
    }

    @Test
    void anyMatchPasses() {
        SecurityContext.set(user(List.of("admin"), List.of("user:list")));
        assertDoesNotThrow(() -> PermissionSupport.assertPermission(new String[]{"user:delete", "user:list"}));
        assertDoesNotThrow(() -> PermissionSupport.assertRole(new String[]{"admin"}));
    }
}
```

- [ ] **Step 2: 跑测试确认失败**

Run: `./gradlew :packages:common-security:test --tests dev.omni.commons.security.aop.PermissionSupportTest`

Expected: FAIL

- [ ] **Step 3: 实现**

`SecurityContext`：

```java
public static boolean hasAnyRole(String... roles) {
    if (roles == null) return false;
    for (String r : roles) {
        if (hasRole(r)) return true;
    }
    return false;
}

public static boolean hasAnyPermission(String... permissions) {
    if (permissions == null) return false;
    for (String p : permissions) {
        if (hasPermission(p)) return true;
    }
    return false;
}
```

`PermissionSupport`：先 `isAuthenticated()`，再 `hasAny*`。

`AuthorizationAspect`：`@Aspect`，两个 `@Around`：

- `@annotation(RequirePermission) || @within(RequirePermission)`
- `@annotation(RequireRole) || @within(RequireRole)`

用 `MethodSignature` 取 method；`AnnotationUtils.findAnnotation(method, ...)` 非空则用方法上的；否则用 `targetClass`。然后调 `PermissionSupport`，再 `pjp.proceed()`。

`SecurityAutoConfiguration` 增加：

```java
@Bean
@ConditionalOnMissingBean
public AuthorizationAspect authorizationAspect() {
    return new AuthorizationAspect();
}
```

`build.gradle.kts` 增加 `api("org.springframework.boot:spring-boot-starter-aspectj")`。

- [ ] **Step 4: 跑测试**

Run: `./gradlew :packages:common-security:test :apps:admin-server:test`

Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add packages/common-security
git commit -m "$(cat <<'EOF'
feat(security): 实现角色与权限注解校验

EOF
)"
```

---

### Task 11: admin-server 与 _template 对齐

**Files:**
- Modify: `SysUserRepository` / `SysRoleRepository` / `SysMenuRepository` / `SysDictRepository` → `extends BaseRepository<Entity>`
- Modify: `packages/biz-scope/.../ScopeRepository.java`、`ScopeTypeRepository.java` → `BaseRepository`
- Modify: `UserService.beforeUpdate`（改 `exist` 的密码）
- Modify: `SysUser` / `SysRole` / `SysMenu` / `SysDict` / `Scope` / `ScopeType`：常用查询字段加 `@Search`，创建必填加 `@NotBlank(groups = Create.class)`
- Modify: `apps/_template/.../_ExampleEntity.java`（`name` 加 `@Search`）
- Test: `apps/admin-server/src/test/java/cn/xxb/admin/SecurityAccessTest.java`

**Interfaces:**
- Consumes: Task 6–10 的 CRUD/安全 API
- Produces: 未登录访问 `/api/system/user/page` → HTTP 401；`POST /api/auth/login` 可匿名；关联表 Repository 保持原样

`UserService.beforeUpdate` 必须改成：

```java
@Override
protected void beforeUpdate(SysUser entity, SysUser exist) {
    if (StringUtils.hasText(entity.getPassword())) {
        exist.setPassword(ENCODER.encode(entity.getPassword()));
    }
}
```

（copy 已把明文密码拷到 exist 的话，这里是二次 encode，会把已拷贝的明文再加密，正确。若 copy 时 password 为 null 则 exist 仍是库里的哈希，if 不进。）

注意：`copyNonNull` 若已把明文写入 `exist`，`entity.getPassword()` 仍是明文，`encode(entity.getPassword())` 写回 exist。不要 `encode(exist.getPassword())`（可能已经是拷贝后的明文，encode 一次即可；用 incoming 更清晰）。

实体最小注解：

- `SysUser.username`：`@Search` + `@NotBlank(groups = Create.class)`
- `SysUser.nickname`：`@Search`
- `SysRole.name` / `code`：`@Search`；`name`、`code` Create 组 `@NotBlank`
- `SysMenu.name`：`@Search` + Create `@NotBlank`
- `SysDict.dictType` / `dictKey`：`@Search`
- `Scope.name` / `code`、`ScopeType.name` / `code`：`@Search`

- [ ] **Step 1: 改 Repository / 实体 / UserService**

Join 表不要动。biz-scope 两个 Repository 改为 `BaseRepository`。

- [ ] **Step 2: SecurityAccessTest**

```java
package cn.xxb.admin;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void loginPermittedAnonymously() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"x\",\"password\":\"y\"}"))
                .andExpect(status().isUnauthorized()); // BadCredentials → 401
    }

    @Test
    void businessApiRequiresAuth() throws Exception {
        mockMvc.perform(post("/api/system/user/page")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
```

`AuthController` 登录失败抛的是 `BadCredentialsException`（`AuthenticationException`），现有 `SecurityExceptionHandler` 会 401。若实际是 403/200，按运行结果把断言改成与 handler 一致，但**未登录访问业务接口必须是 401**。

- [ ] **Step 3: 跑测试**

Run: `./gradlew :apps:admin-server:test :apps:_template:test`

Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add apps/admin-server apps/_template packages/biz-scope
git commit -m "$(cat <<'EOF'
feat(admin): 对齐新 CRUD 契约与仓库基类

EOF
)"
```

---

### Task 12: README 与全量回归

**Files:**
- Modify: `README.md`

**Interfaces:**
- Consumes: 本计划全部产物
- Produces: README 描述三层结构、`biz-scope`、如何写一个业务模块（Entity + 空 Service + Controller）、如何复制 `_template`、启动 `admin-server`

- [ ] **Step 1: 重写 README 结构节**

至少包含：

```markdown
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
```

启动命令保持 `./gradlew :apps:admin-server:bootRun`。技术栈补 Java 21 / Boot 4.1。

- [ ] **Step 2: 全量测试**

Run: `./gradlew test`

Expected: PASS

- [ ] **Step 3: Commit**

```bash
git add README.md
git commit -m "$(cat <<'EOF'
docs: 按三层架构更新 README

EOF
)"
```

---

## Self-review

**Spec coverage**

| 规格条目 | 任务 |
|----------|------|
| ITree / TreeUtil，children 必须挂上 | Task 1 |
| biz-conventions、scope 迁包、删 TreeBuilder | Task 2 |
| admin EntityScan / TreeUtil | Task 3 |
| commons 无 FilterChain；admin SecurityConfig；H2 `@Profile("dev")` | Task 4 |
| 删除全局 CORS | Task 5 |
| QueryRequest / PageQuery / BaseRepository | Task 6 |
| @Search / QueryHelper / 非法排序回退 | Task 7 |
| @ReadOnly / 省略不覆盖 / createTime ReadOnly | Task 8 |
| @CrudApi 生效、HTTP 表、enhanceSpecification | Task 9 |
| 权限 Aspect、hasAny*、401/403 | Task 10 |
| admin 仓库/实体/UserService、401 测试、_template | Task 11 |
| README、旧规格文首 | Task 3/4/12 |
| 不抽 RBAC 进 biz、不做 Meta/脱敏 | 无对应任务（刻意不做） |
| 关联表不改 BaseRepository | Task 11 写明 |

**类型一致性：** `PageQuery<E>`、`QueryRequest<E>`、`BaseRepository<E>`、`CrudApi.Type`、`QueryHelper.Mode`、`BizException.of(405, "接口未开放")` 在后续任务中名称一致。`beforeUpdate(incoming, exist)` 保存 `exist`。
