package dev.omni.commons.security.core;

/**
 * <h1>Token 黑名单接口</h1>
 * 业务模块可选实现（如通过 Redis 存储已登出的 token）
 *
 * <p>未实现时，黑名单检查自动跳过
 */
public interface TokenBlacklist {

    /**
     * 将 token 加入黑名单
     *
     * @param token             令牌
     * @param expirationSeconds 过期秒数
     */
    void add(String token, long expirationSeconds);

    /**
     * 检查 token 是否在黑名单中
     *
     * @param token 令牌
     * @return true 表示已列入黑名单
     */
    boolean isBlacklisted(String token);
}
