# common-lock 模块规格

## 目标
创建 `packages/common-lock` 基础库，提供分布式锁和幂等性能力，默认基于 ReentrantLock 本地实现，通过接口支持 Redis/ZK 扩展。

## 包结构
```
dev.omni.commons.lock
├── annotation/Locked.java            # @Locked(key="spel表达式")
├── annotation/Idempotent.java        # @Idempotent(key="spel表达式")
├── core/DistributedLock.java         # 分布式锁接口
├── local/LocalLockService.java       # 默认 ReentrantLock 实现
├── aop/LockAspect.java               # 切面处理
└── config/LockAutoConfiguration.java # 自动配置
```

## 依赖
- api → common-web, spring-boot-starter-aop（aspectj）
- 不引入 Redis、ZooKeeper

## DistributedLock 接口
```java
public interface DistributedLock {
    boolean tryLock(String key, long waitMs, long holdMs);
    void unlock(String key);
}
```

## @Locked 注解
- key: SpEL 表达式，锁的键
- waitMs: 等待时间毫秒，默认 3000
- holdMs: 持有时间毫秒，默认 10000

## @Idempotent 注解
- key: SpEL 表达式，幂等键
- ttl: 结果缓存秒数，默认 60

## 默认 LocalLockService
- ConcurrentHashMap + ReentrantLock
- 单机场景够用，分布式部署需替换

## LockAutoConfiguration
- @AutoConfiguration
- 注册 LocalLockService 默认 Bean（@ConditionalOnMissingBean）
- 注册 LockAspect 切面
