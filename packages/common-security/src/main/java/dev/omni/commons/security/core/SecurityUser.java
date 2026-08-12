package dev.omni.commons.security.core;

import java.util.Collection;

/**
 * <h1>安全用户接口</h1>
 * 业务模块实现此接口以提供用户信息
 */
public interface SecurityUser {

    /**
     * 用户唯一标识
     */
    Long getId();

    /**
     * 用户名
     */
    String getUsername();

    /**
     * 用户角色集合
     */
    Collection<String> getRoles();

    /**
     * 用户权限集合
     */
    Collection<String> getPermissions();
}
