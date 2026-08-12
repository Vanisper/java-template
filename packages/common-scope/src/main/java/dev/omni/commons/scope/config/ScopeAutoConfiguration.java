package dev.omni.commons.scope.config;

import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * <h1>范围模块自动配置</h1>
 * 注册 JPA 实体扫描，确保 {@link dev.omni.commons.scope.entity.ScopeType}
 * 和 {@link dev.omni.commons.scope.entity.Scope} 被 Spring Data JPA 识别
 */
@AutoConfiguration
public class ScopeAutoConfiguration {
}
