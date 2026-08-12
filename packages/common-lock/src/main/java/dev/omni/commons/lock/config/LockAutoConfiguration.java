package dev.omni.commons.lock.config;

import dev.omni.commons.lock.aop.LockAspect;
import dev.omni.commons.lock.core.DistributedLock;
import dev.omni.commons.lock.local.LocalLockService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * <h1>分布式锁自动配置</h1>
 * 注册默认 LocalLockService 和 LockAspect 切面，业务模块可覆盖 DistributedLock 实现替换为 Redis、ZooKeeper 等分布式方案
 */
@AutoConfiguration
public class LockAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LocalLockService localLockService() {
        return new LocalLockService();
    }

    @Bean
    @ConditionalOnMissingBean
    public LockAspect lockAspect(DistributedLock distributedLock, LocalLockService localLockService) {
        return new LockAspect(distributedLock, localLockService);
    }
}
