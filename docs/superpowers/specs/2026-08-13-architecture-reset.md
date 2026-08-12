# 架构重置：分层边界与业务 DX

## 背景

当前模板已经具备 10 个 `common-*` 与 `admin-server`，但边界和业务主路径不成立：

- 应用策略写进了基础库（`common-security` 硬编码 `/h2-console`、`frameOptions`、`anyRequest().permitAll()`；`common-web` 全局 CORS `*`）
- `common-scope` 带表、带领域名词，语义上不是 commons
- CRUD 基类存在，但 `@CrudApi` 未生效、分页不按实体过滤、权限注解无实现
- 写一个业务模块仍要手写搜索、接口裁剪、安全策略

本规格锁定分层与「空 Controller」主路径。实现按文末三阶段落地。

## 目标

新业务默认只写 Entity + 空 Service + 空 Controller，即可获得 CRUD、按字段搜索、接口裁剪、方法级权限。

基础库只提供能力与扩展点。带领域名词的可复用套件进 `biz-*`。应用自己决定安全白名单、CORS、H2。

## 非目标

- 不把 user / role / menu / dict 抽成 biz（仍留在 `admin-server`）
- 不接入 Redis / MinIO / 外部 MQ
- 不采用 AirPower 全接口 POST
- 不在本轮实现 `@Meta` 出参白名单、`@Desensitize`、`@NullEnable`
- 不实现租户隔离策略（独立库 / Schema / `tenant_id`）；`common-tenant` 保持 Context + Filter + Strategy SPI

## 已锁定决策

| 决策 | 选择 |
|------|------|
| 业务 DX | Entity + 空 Service + 空 Controller；差异用注解和钩子 |
| 数据模型 | Entity 即 API 模型；登录 / 报表 / 开放接口允许独立类型 |
| 第一刀 biz | 仅 `common-scope` → `biz-scope` |
| HTTP | REST 动词；列表/分页因 filter 是实体而走 POST body |
| 更新语义 | 省略（null）= 不改；本轮不支持「显式清空字段」 |

---

## 1. 三层结构

```
packages/common-*     能力，无业务名词。groupId: dev.omni.commons
packages/biz-*        可复用业务套件，可带实体和表。groupId: dev.omni.biz
apps/*                可运行服务：策略、应用基类、本服务独有模块
```

依赖方向：`apps` → `biz` → `common`。`common` 不依赖 `biz`，`biz` 不依赖 `apps`。

### 1.1 模块归属

| 模块 | 归属 | 说明 |
|------|------|------|
| core / web / crud | common | 异常、`R`、CRUD 基类 |
| security / log / cache / lock / mq / file | common | 基础设施 + SPI；策略不进库 |
| tenant | common | 仅 `TenantContext` / `TenantProvider` / `TenantStrategy` / `TenantFilter` |
| scope | **biz-scope** | `Scope` / `ScopeType` 实体、表、仓库 |
| user / role / menu / dict | admin-server | 本轮不抽 biz |
| H2 Console、CORS、`SecurityFilterChain` | 使用方 app | 应用策略 |

### 1.2 构建约定

新增 `buildSrc/.../biz-conventions.gradle.kts`：

- 应用 `library-conventions`
- `group = "dev.omni.biz"`

`library-conventions` 继续把 common 模块的 group 固定为 `dev.omni.commons`。

`settings.gradle.kts`：删除 `:packages:common-scope`，增加 `:packages:biz-scope`。

### 1.3 包名

- `biz-scope`：`dev.omni.biz.scope.*`（entity / repository / config）
- 通用树：`dev.omni.commons.core.tree.ITree`、`TreeUtil`

`admin-server` 的 `@EntityScan` / `@EnableJpaRepositories` 将 `dev.omni.commons.scope` 改为 `dev.omni.biz.scope`。

---

## 2. 通用树（从 Scope 拆出）

`common-core` 提供：

```java
public interface ITree<T extends ITree<T>> {
    Long getId();
    Long getParentId();
    Integer getSort();
    List<T> getChildren();
    void setChildren(List<T> children);
}

public final class TreeUtil {
    private TreeUtil() {}
    public static <T extends ITree<T>> List<T> buildTree(List<T> flatList) { /* ... */ }
}
```

`TreeUtil.buildTree` 必须把子节点写入 `setChildren`（当前 `ScopeTreeBuilder` 只排序、未挂到父节点，迁移时一并修正）。子节点按 `sort` 升序，`sort == null` 靠后。根节点：`parentId == null`。

`Scope` 实现 `ITree<Scope>`。删除 `ScopeTreeBuilder`，调用方改用 `TreeUtil.buildTree`。

`SysMenu` / `SysDict` 若同样是 `parentId` 树，本轮可先不实现 `ITree`；需要时再改，不阻塞。

---

## 3. 业务主路径（CRUD）

### 3.1 开发者最少代码

```java
@Entity
public class Material extends BaseEntity {
    @Search
    @NotBlank(groups = Create.class)
    private String name;

    @ReadOnly
    private String code;
}

public interface MaterialRepository extends BaseRepository<Material> {}

@Service
public class MaterialService extends BaseService<Material> {}

@RestController
@RequestMapping("/api/material")
@CrudApi
public class MaterialController extends BaseController<Material, MaterialService> {}
```

特殊接口（登录、报表、开放 API）可以不用 Entity 当入参/出参，使用独立类型。这是明确逃逸，不是例外口头禅。

### 3.2 `BaseRepository`

```java
public interface BaseRepository<E extends BaseEntity>
        extends JpaRepository<E, Long>, JpaSpecificationExecutor<E> {}
```

`BaseService` 只注入 `BaseRepository<E>`，不再拆成 `JpaRepository` + 可选的 `JpaSpecificationExecutor`。业务 Repository 必须继承 `BaseRepository`。

### 3.3 注解（本轮必做）

**`@Search`**（字段或 getter）

- 标了：字符串左模糊（`value%`）；`fullLike = true` 时 `%value%`
- 没标：非空则等值
- `null` 与空字符串不参与条件
- 关联对象：取其 `id` 等值（filter 里嵌套 `{ "customer": { "id": 1 } }`）
- 忽略 `@Transient`、集合、`children` 一类非持久化图字段

**`@ReadOnly`**（字段）

- `create` / `update` 在写库前把这些字段从入参清掉
- `BaseEntity.createTime`、`updateTime` 标记 `@ReadOnly`
- 时间仍由 `@PrePersist` / `@PreUpdate` 填写；update 时创建时间从数据库已有行恢复

**校验组**

- `BaseEntity.Create`、`BaseEntity.Update` 保持
- `create` 使用 `@Validated(Create.class)`
- `update` 使用 `@Validated(Update.class)`
- 特殊接口自建组（如登录）

**Jackson**

- 密码等：`@JsonProperty(access = WRITE_ONLY)`
- 仅出参的组装字段：`READ_ONLY` 或 `@JsonIgnore`（按字段语义）

**`@Transient`**

- 只走 API、不入库（验证码、旧密码、仅查询用的 `departmentId`）

本轮不做：`@Meta`、`@Desensitize`、`@NullEnable`、`@ExposeAll`。

### 3.4 `@CrudApi` 必须生效

```java
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface CrudApi {
    Type[] include() default {};
    Type[] exclude() default {};
    enum Type { CREATE, UPDATE, DELETE, GET, LIST, PAGE }
}
```

规则：

- 未标注 `@CrudApi`：继承 `BaseController` 时仍暴露全部内置接口（与现在一致，避免无注解即封死）
- `include` 非空：只开放列出的接口
- 否则：开放全部减去 `exclude`
- 调用未开放接口：抛 `BizException(405, "接口未开放")`。与现有业务异常一致：HTTP 仍为 200，`R.code` 为 405

实现：拦截器或 AOP，按 Handler 方法映射到 `Type`，读取控制器类上的 `@CrudApi`。不要靠「不注册 Mapping」这种易碎方式。

### 3.5 HTTP

| 动作 | 方法 | 路径 | 入参 |
|------|------|------|------|
| 创建 | POST | `/` | Entity，`Create` 组 |
| 修改 | PUT | `/{id}` | Entity，`Update` 组；id 以路径为准 |
| 删除 | DELETE | `/{id}` | — |
| 详情 | GET | `/{id}` | — |
| 列表 | POST | `/list` | `QueryRequest<E>` |
| 分页 | POST | `/page` | `PageQuery<E>` |

删除现有的 `GET /`（无过滤 list）和 `GET /page`（只有 pageNum/pageSize）。这是模板内破坏性变更，`admin-server` 一并改。

查询体：

```java
public class QueryRequest<E> {
    private E filter;
    private String sortField = "id";
    private String sortDirection = "DESC"; // ASC | DESC
}

public class PageQuery<E> extends QueryRequest<E> {
    private int pageNum = 1;
    private int pageSize = 20;
}
```

将现有非泛型 `dev.omni.commons.core.model.PageQuery` 替换为上述泛型版本（模板内无外部调用方）。`PageResult<T>` 保持。

非法 `sortField`（不是实体上的持久化字段）时忽略，回退 `id DESC`，避免注入任意属性排序。

### 3.6 写入流程

**create**

1. `excludeReadOnly(entity)`
2. `beforeCreate(entity)`
3. `repository.save(entity)`
4. `afterCreate(saved)`
5. 返回 id

**update（省略 = 不改）**

1. 按 id 加载 `exist`，没有则 404
2. `excludeReadOnly(incoming)`
3. 将 incoming 中非 null 字段拷到 `exist`（跳过 id、`@ReadOnly`、`@Transient`）
4. `beforeUpdate(incoming, exist)`
5. `repository.save(exist)`（托管实体，未拷贝的列保持原值）
6. `afterUpdate(exist)`

空字符串是有效值，会写库。`null` 表示该字段未传。本轮没有「传 null 清空列」。

**delete / get** 保持现有钩子。`list` / `page` 用 `QueryHelper` 把 `filter` 编成 `Specification`，再 `afterList`。

`QueryHelper` 放在 `common-crud`，不放进 core（依赖 JPA Criteria）。

### 3.7 钩子

`BaseService` 保持：

- `beforeCreate` / `afterCreate`
- `beforeUpdate` / `afterUpdate`
- `beforeDelete` / `afterDelete`
- `afterGet` / `afterList`

新增可选：`enhanceSpecification(Specification<E> spec, E filter)`，默认原样返回，供应用追加数据权限等条件。

应用级约定（例如「已发布不可改」）不要写进 `common-crud`。需要时在 `admin-server` 增加 `cn.xxb.admin.base.BaseService` / `BaseController` 再继承 commons。本轮**不强制**引入应用 Base；admin 现有模块可继续直接继承 commons，直到出现全站约定再抽。

---

## 4. 安全与 Web 边界

### 4.1 `common-security` 只保留能力

保留：

- `JwtService`、`JwtProperties`（`secret` / `expiration` / `exclude-paths`）
- `JwtAuthenticationFilter`（`exclude-paths` 跳过解析；有 token 则填 `SecurityContext` + Spring Security Context）
- `SecurityContext` / `SecurityUser`
- `@RequirePermission` / `@RequireRole` 的**可运行**实现
- 401 / 403 异常与处理

删除：

- `SecurityFilterChain` Bean
- 任何 `/h2-console`、`/actuator/health`、`frameOptions` 硬编码
- `anyRequest().permitAll()`

Filter 用 `@ConditionalOnMissingBean` 注册，应用可替换。

### 4.2 权限注解必须可用

`@RequirePermission` / `@RequireRole` 目前只是空注解，本轮补 Aspect（或等价拦截）：

- 未登录：`UnauthorizedException` → 401
- 已登录但角色/权限不匹配：`ForbiddenException` → 403
- `value` 为数组时：**任一匹配即通过**（OR）
- 支持打在方法或类上；方法覆盖类
- 不依赖调用方再手写 `@PreAuthorize`

`SecurityContext` 增加 `hasAnyRole` / `hasAnyPermission`。

内置 CRUD 方法默认不加权限注解。需要鉴权时：

- 在子类覆盖对应方法并标注，或
- 在应用 `BaseController` 上统一标注

不在 commons 里猜测「create 对应 `xxx:create`」这种权限命名。

### 4.3 `admin-server` 声明策略

新建 `cn.xxb.admin.config.SecurityConfig`：

- 禁用 CSRF
- 无状态 Session
- `jwt.exclude-paths` 与 H2 所需的 `frameOptions.disable()` 只出现在这里
- `requestMatchers(excludePaths).permitAll()`
- `anyRequest().authenticated()`
- 在 `UsernamePasswordAuthenticationFilter` 之前加入库提供的 `JwtAuthenticationFilter`

白名单只配一处：`application.yml` 的 `jwt.exclude-paths`。FilterChain 读 `JwtProperties`，不要再硬编码一份路径。

`H2ConsoleConfig` 留在 admin，且仅 `dev` profile（当前未限 profile 的，本轮补上 `@Profile("dev")`）。`webAllowOthers` 仅 dev 可接受；生产不得启用 H2 Console。

`_template` 不依赖 `common-security`，无需 FilterChain。

### 4.4 CORS

删除 `common-web` 里对 `/**` + `allowedOriginPatterns("*")` + `allowCredentials(true)` 的配置。

需要跨域的应用自己写 `WebMvcConfigurer` 或 `CorsConfigurationSource`。`admin-server` 本轮若无前端跨域需求，可以不配 CORS。

`WebMvcConfig` 若删掉 CORS 后无其它内容，则删除该类。

---

## 5. `biz-scope`

从 `packages/common-scope` 迁移：

| 原 | 新 |
|----|----|
| `packages/common-scope` | `packages/biz-scope` |
| `dev.omni.commons.scope` | `dev.omni.biz.scope` |
| `library-conventions`（group commons） | `biz-conventions`（group `dev.omni.biz`） |

内容：`Scope`、`ScopeType`、对应 Repository、`ScopeAutoConfiguration`（若仍需要）。实体实现 `ITree`。无 `ScopeTreeBuilder`。

`admin-server`：`implementation(project(":packages:biz-scope"))`，去掉 `common-scope`。

---

## 6. 错误处理

沿用 `BizException` / `SysException` → `R`。本轮新增/明确的业务码：

| 场景 | code | message |
|------|------|---------|
| 未开放的 CRUD 接口 | 405（`R.code`；HTTP 200） | 接口未开放 |
| 未登录 | 401 | 未登录或令牌已过期（已有则不改文案） |
| 权限不足 | 403 | 权限不足（已有则不改文案） |
| 数据不存在 | 404 | 保持现有 |

排序字段非法：不报错，回退默认排序。

---

## 7. 测试要求

- `TreeUtil`：空列表、单根、多根、多层、`sort` 为 null、**children 确实挂上**
- `QueryHelper`：等值、`@Search` 左模糊、空字符串忽略、嵌套 id、Transient 忽略
- `@ReadOnly`：create/update 入参中的只读字段不能写进库
- update 省略字段：库中原值保留
- `@CrudApi(exclude = DELETE)`：DELETE 返回业务 405
- `@RequirePermission`：无 token 401；有 token 无权限 403；有权限通过
- `common-security` 自动配置：**不**注册 `SecurityFilterChain`
- `admin-server` 测试：登录路径可匿名；未登录访问业务接口 401
- 迁移后 `admin-server` 与 `biz-scope` 编译通过，EntityScan 指向新包

---

## 8. 文档与兼容

- 更新根 `README.md`：三层结构、10+1 模块列表、如何写一个业务模块、如何建新服务
- `docs/superpowers/specs/2026-08-12-java-template-design.md` 目录结构过时，在 README 或本规格为准；不强制改历史规格，避免伪造「当时就设计了 10 个库」
- `docs/superpowers/specs/2026-08-12-common-scope.md` 文首加一句：已被 `biz-scope` 取代，见本规格
- `docs/superpowers/specs/2026-08-12-common-security.md` 中 FilterChain 描述作废，以本规格 4.1–4.3 为准

对模板仓库本身是破坏性变更，不提供运行时兼容层。

---

## 9. 落地顺序

### 阶段 1 — 边界

1. `ITree` + `TreeUtil` 进入 `common-core`
2. `common-scope` → `biz-scope`，改包名与 groupId，删除 `ScopeTreeBuilder`
3. `admin-server` 改依赖与 EntityScan
4. 删除 `common-security` 的 `SecurityFilterChain`；admin 新增 `SecurityConfig`
5. H2 Console 限 `dev` profile
6. 删除 commons 全局 CORS

### 阶段 2 — CRUD DX

1. `BaseRepository`、泛型 `QueryRequest` / `PageQuery`
2. `QueryHelper` + `@Search`
3. `@ReadOnly` + update 按非 null 拷贝
4. `@CrudApi` 拦截
5. `BaseController` 改为 3.5 的 HTTP 表
6. 权限 Aspect

### 阶段 3 — 应用对齐

1. `admin-server` 各 Controller 随基类改为 `POST /list`、`POST /page`；Repository 改继承 `BaseRepository`
2. 实体补 `@Search` / 校验组（至少 user.username、菜单 name 等常用查询字段）
3. `_template` 随 `BaseController` 自动换接口，确认示例实体与测试仍能启动
4. 更新 README

每阶段结束后 `./gradlew test` 必须通过。

---

## 10. 明确不抄 AirPower 的部分

- 全部接口 POST（本规格仅 list/page 用 POST）
- Entity 上堆登录/验证码等上帝字段——那些走独立类型（`LoginRequest` 已存在，保持）
- CRUD 模块依赖 Redis / Cookie
- `@Meta` 响应裁剪（列为后续增强，被列表超取或误暴露打到再做）
