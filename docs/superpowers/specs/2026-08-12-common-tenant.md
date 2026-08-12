# common-tenant 模块规格

## 目标
创建 `packages/common-tenant`，提供多租户抽象能力，通过租户上下文 + 隔离策略接口支持独立库 / Schema / 字段三种隔离级别。

## 包结构
```
dev.omni.commons.tenant
├── core/TenantContext.java           # ThreadLocal 当前租户
├── core/TenantProvider.java          # 租户解析接口（默认 header）
├── core/TenantStrategy.java          # 隔离策略接口
├── filter/TenantFilter.java          # 请求拦截器
└── config/TenantAutoConfiguration.java
```

## 依赖
- api → common-web、spring-boot-starter-web
- 不依赖具体 ORM、不依赖多数据源框架

## TenantProvider 接口
```java
public interface TenantProvider {
    String resolveTenantId(HttpServletRequest request);
}
```
默认实现从 header `X-Tenant-Id` 解析。

## TenantContext
- ThreadLocal<String>，Filter 设置、请求结束清理
- getCurrentTenant() / setCurrentTenant()

## TenantStrategy 接口
```java
public interface TenantStrategy {
    // 留给业务模块实现具体隔离逻辑（切换数据源、追加 tenant_id 条件等）
}
```
默认空实现，业务模块按需提供。

## TenantFilter
- 实现 Filter，从 TenantProvider 解析租户 → 设置 TenantContext

## TenantAutoConfiguration
- @AutoConfiguration
- 注册默认 TenantProvider（header 解析）
- 注册 TenantFilter
