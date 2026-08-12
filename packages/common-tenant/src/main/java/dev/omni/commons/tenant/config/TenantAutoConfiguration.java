package dev.omni.commons.tenant.config;

import dev.omni.commons.tenant.core.TenantProvider;
import dev.omni.commons.tenant.core.TenantStrategy;
import dev.omni.commons.tenant.filter.TenantFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

/**
 * <h1>租户自动配置</h1>
 * 注册默认的租户解析器、隔离策略和过滤器，业务模块可通过声明自己的 Bean 覆盖默认行为
 */
@AutoConfiguration
public class TenantAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TenantProvider tenantProvider() {
        return new TenantProvider.Default();
    }

    @Bean
    @ConditionalOnMissingBean
    public TenantStrategy tenantStrategy() {
        return new TenantStrategy.None();
    }

    @Bean
    public TenantFilter tenantFilter(TenantProvider tenantProvider) {
        return new TenantFilter(tenantProvider);
    }
}
