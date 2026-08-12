package dev.omni.commons.security.config;

import dev.omni.commons.security.aop.AuthorizationAspect;
import dev.omni.commons.security.jwt.JwtAuthenticationFilter;
import dev.omni.commons.security.jwt.JwtProperties;
import dev.omni.commons.security.jwt.JwtService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * <h1>安全自动配置</h1>
 * 注册 JWT 相关 Bean；SecurityFilterChain 由应用自行配置
 */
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

    @Bean
    @ConditionalOnMissingBean
    public AuthorizationAspect authorizationAspect() {
        return new AuthorizationAspect();
    }
}
