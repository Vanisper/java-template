# common-cache 模块规格

## 目标
创建 `packages/common-cache` 基础库，提供注解驱动的缓存能力，默认 Caffeine 本地缓存，通过 CacheService 接口支持扩展。

## 包结构
```
dev.omni.commons.cache
├── annotation/Cacheable.java          # 缓存读取
├── annotation/CacheEvict.java         # 缓存清除
├── core/CacheService.java             # 缓存服务接口
├── caffeine/CaffeineCacheService.java # 默认 Caffeine 实现
├── aop/CacheAspect.java               # 切面处理
└── config/CacheAutoConfiguration.java # 自动配置
```

## 依赖
- api → common-web, spring-boot-starter-aop（aspectj）, caffeine
- 不依赖 Redis

## CacheService 接口
```java
public interface CacheService {
    <T> T get(String key, Class<T> type);
    void put(String key, Object value, long ttlSeconds);
    void evict(String key);
    boolean exists(String key);
}
```

## @Cacheable 注解
- value: 缓存名称（前缀）
- key: SpEL 表达式，默认自动从方法参数生成
- ttl: 过期秒数，默认 600
- randomTtl: 随机增量秒数，防缓存雪崩

## @CacheEvict 注解
- value: 缓存名称
- key: SpEL 表达式
- allEntries: 是否清空该名称下所有缓存

## 默认 CaffeineCacheService
- 基于 Caffeine Cache，最大 1000 条，TTL 后自动过期
- 业务模块可提供自定义 CacheService Bean 覆盖（如 Redis）

## CacheAutoConfiguration
- @AutoConfiguration
- 注册 CaffeineCacheService 默认 Bean
- 注册 CacheAspect 切面
