package dev.omni.commons.security.annotation;

import java.lang.annotation.*;

/**
 * 权限检查注解，用于方法级别的权限控制。
 * 结合 Spring Security 的 @PreAuthorize 使用。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePermission {

    /**
     * 需要的权限值
     */
    String[] value();
}
