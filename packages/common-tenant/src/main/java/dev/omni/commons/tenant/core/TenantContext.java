package dev.omni.commons.tenant.core;

/**
 * <h1>租户上下文</h1>
 * 基于 ThreadLocal 存储当前请求的租户 ID，由 {@link dev.omni.commons.tenant.filter.TenantFilter} 设置并在请求结束时清理
 */
public final class TenantContext {

    private static final ThreadLocal<String> CONTEXT = new InheritableThreadLocal<>();

    private TenantContext() {
    }

    /**
     * 获取当前租户 ID，未设置时返回 {@code null}
     */
    public static String getCurrentTenant() {
        return CONTEXT.get();
    }

    /**
     * 设置当前租户 ID
     */
    public static void setCurrentTenant(String tenantId) {
        CONTEXT.set(tenantId);
    }

    /**
     * 清理当前租户 ID
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
