package dev.omni.commons.cache.config;

import dev.omni.commons.cache.aop.CacheAspect;
import dev.omni.commons.cache.caffeine.CaffeineCacheService;
import dev.omni.commons.cache.core.CacheService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * <h1>缓存自动配置</h1>
 * 注册默认 Caffeine 缓存服务和切面，业务模块可覆盖 CacheService 实现
 */
@AutoConfiguration
public class CacheAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public CacheService cacheService() {
        return new CaffeineCacheService();
    }

    @Bean
    @ConditionalOnMissingBean
    public CacheAspect cacheAspect(CacheService cacheService) {
        return new CacheAspect(cacheService);
    }
}
