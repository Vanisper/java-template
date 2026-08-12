package dev.omni.commons.security.annotation;

import java.lang.annotation.*;

/**
 * <h1>角色检查注解</h1>
 * 用于方法级别的角色控制，结合 Spring Security 的 {@code @PreAuthorize} 使用
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /**
     * 需要的角色值（不带 ROLE_ 前缀）
     */
    String[] value();
}
