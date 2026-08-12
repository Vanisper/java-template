package dev.omni.commons.tenant.core;

/**
 * <h1>租户隔离策略接口</h1>
 * 定义多租户隔离行为，业务模块按需实现具体隔离逻辑（如切换数据源、追加 {@code tenant_id} 条件等）
 * <p>
 * 默认空实现不做任何隔离，适用于租户无关或单租户场景
 */
public interface TenantStrategy {

    /**
     * <h1>空隔离策略</h1>
     * 默认实现，不执行任何隔离操作
     */
    class None implements TenantStrategy {
    }
}
