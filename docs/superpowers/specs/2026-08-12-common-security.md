# common-security 模块规格

## 目标
创建 `packages/common-security` 基础库，提供 JWT 认证 + RBAC 授权能力，通过接口与具体用户实体解耦。

## 技术选型
- Spring Security 6.x（Spring Boot 4.1.0 自带）
- JJWT 0.12.6
- 纯无状态 JWT，TokenBlacklist 接口预留扩展
- 不引入 Redis

## 包结构
```
dev.omni.commons.security
├── core/SecurityUser.java           # 用户信息接口
├── core/SecurityContext.java        # ThreadLocal 当前用户
├── core/TokenBlacklist.java         # 黑名单接口（可选实现）
├── jwt/JwtService.java              # 令牌管理
├── jwt/JwtProperties.java           # 配置属性（jwt.*）
├── jwt/JwtAuthenticationFilter.java # Bearer Token 过滤器
├── annotation/RequireRole.java      # @RequireRole
├── annotation/RequirePermission.java # @RequirePermission
├── config/SecurityAutoConfiguration.java
├── config/SecurityExceptionHandler.java
├── exception/UnauthorizedException.java
└── exception/ForbiddenException.java
```

## 依赖
- api → common-web, spring-boot-starter-security, jjwt-api:0.12.6
- runtimeOnly → jjwt-impl:0.12.6, jjwt-jackson:0.12.6
- compileOnly → spring-boot-autoconfigure

## 核心接口与类

### SecurityUser
```java
public interface SecurityUser {
    Long getId();
    String getUsername();
    Collection<String> getRoles();
    Collection<String> getPermissions();
}
```

### SecurityContext
```java
// ThreadLocal 持有当前 SecurityUser，Filter 中设置，请求结束清理
// 提供静态方法: getCurrentUser(), getCurrentUserId(), hasRole(String), hasPermission(String)
```

### TokenBlacklist
```java
// 可选接口，不引入 Redis
// void add(String token, long expirationSeconds)
// boolean isBlacklisted(String token)
```

### JwtService
```java
// createToken(SecurityUser) → String (将 roles/permissions 写入 claims)
// parseToken(String) → Claims
// validateToken(String) → boolean (检查签名+过期+可选黑名单)
// @Autowired(required=false) TokenBlacklist，有则调用
```

### JwtAuthenticationFilter
```java
// extends OncePerRequestFilter
// 从 Authorization: Bearer <token> 提取 token
// validate → 注入 SecurityContext
// 配置中可设置白名单路径（如 /login, /public/**）
```

> FilterChain / 路径放行已收回应用，见 `2026-08-13-architecture-reset.md` §4。

### SecurityAutoConfiguration
```java
// @AutoConfiguration
// 注册 JwtAuthenticationFilter
// SecurityFilterChain: 禁用 CSRF, SessionCreationPolicy.STATELESS
// @EnableMethodSecurity 开启注解支持
```

### SecurityExceptionHandler
```java
// @RestControllerAdvice
// 捕获 AuthenticationException → R.fail(401, "未登录或令牌已过期")
// 捕获 AccessDeniedException → R.fail(403, "权限不足")
```

### 注解
```java
@RequireRole("ADMIN")        // 方法级，hasRole 检查
@RequirePermission("user:delete")  // 方法级，hasAuthority 检查
```

## 自动配置发现
META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports 内容：
```
dev.omni.commons.security.config.SecurityAutoConfiguration
```

## 业务模块接入
1. 依赖 common-security
2. 实现 SecurityUser（通常结合 UserDetailsService）
3. 配置 jwt.secret, jwt.expiration
4. 可选：实现 TokenBlacklist（需要 Redis 时）
