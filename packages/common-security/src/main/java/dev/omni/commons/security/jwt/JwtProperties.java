package dev.omni.commons.security.jwt;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * <h1>JWT 配置属性</h1>
 * 前缀 {@code jwt}，包含密钥、过期时间和白名单路径
 */
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /**
     * JWT 签名密钥（HMAC-SHA256）
     */
    private String secret = "change-me-to-a-secure-random-secret";

    /**
     * Token 过期时间（毫秒），默认 24 小时
     */
    private long expiration = 86400000L;

    /**
     * 白名单路径，不需要 Token 验证
     */
    private String[] excludePaths = {};

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getExpiration() {
        return expiration;
    }

    public void setExpiration(long expiration) {
        this.expiration = expiration;
    }

    public String[] getExcludePaths() {
        return excludePaths;
    }

    public void setExcludePaths(String[] excludePaths) {
        this.excludePaths = excludePaths;
    }
}
