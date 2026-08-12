package dev.omni.commons.security.core;

import java.util.Collection;

/**
 * <h1>安全上下文</h1>
 * 基于 ThreadLocal，在过滤器链中设置，请求结束后清理
 */
public final class SecurityContext {

    private static final ThreadLocal<SecurityUser> CONTEXT = new ThreadLocal<>();

    private SecurityContext() {
    }

    /**
     * 设置当前请求的用户信息
     */
    public static void set(SecurityUser user) {
        CONTEXT.set(user);
    }

    /**
     * 清理当前请求的用户信息
     */
    public static void clear() {
        CONTEXT.remove();
    }

    /**
     * 获取当前用户
     */
    public static SecurityUser getCurrentUser() {
        return CONTEXT.get();
    }

    /**
     * 获取当前用户 ID
     */
    public static Long getCurrentUserId() {
        SecurityUser user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * 判断当前用户是否拥有指定角色
     */
    public static boolean hasRole(String role) {
        SecurityUser user = getCurrentUser();
        if (user == null) {
            return false;
        }
        Collection<String> roles = user.getRoles();
        return roles != null && roles.contains(role);
    }

    /**
     * 判断当前用户是否拥有指定权限
     */
    public static boolean hasPermission(String permission) {
        SecurityUser user = getCurrentUser();
        if (user == null) {
            return false;
        }
        Collection<String> permissions = user.getPermissions();
        return permissions != null && permissions.contains(permission);
    }

    /**
     * 判断当前用户是否拥有任一指定角色
     */
    public static boolean hasAnyRole(String... roles) {
        if (roles == null) {
            return false;
        }
        for (String r : roles) {
            if (hasRole(r)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前用户是否拥有任一指定权限
     */
    public static boolean hasAnyPermission(String... permissions) {
        if (permissions == null) {
            return false;
        }
        for (String p : permissions) {
            if (hasPermission(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断当前用户是否已认证
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }
}
