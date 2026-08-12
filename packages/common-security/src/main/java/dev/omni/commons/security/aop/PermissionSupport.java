package dev.omni.commons.security.aop;

import dev.omni.commons.security.core.SecurityContext;
import dev.omni.commons.security.exception.ForbiddenException;
import dev.omni.commons.security.exception.UnauthorizedException;

/**
 * <h1>权限校验支持</h1>
 * 供 AOP 切面调用，基于 {@link SecurityContext} 判断当前用户权限
 */
public final class PermissionSupport {

    private PermissionSupport() {
    }

    public static void assertPermission(String[] permissions) {
        if (!SecurityContext.isAuthenticated()) {
            throw new UnauthorizedException("未登录或令牌已过期");
        }
        if (!SecurityContext.hasAnyPermission(permissions)) {
            throw new ForbiddenException("权限不足");
        }
    }

    public static void assertRole(String[] roles) {
        if (!SecurityContext.isAuthenticated()) {
            throw new UnauthorizedException("未登录或令牌已过期");
        }
        if (!SecurityContext.hasAnyRole(roles)) {
            throw new ForbiddenException("权限不足");
        }
    }
}
