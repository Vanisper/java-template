package dev.omni.commons.security.jwt;

import dev.omni.commons.security.core.SecurityUser;
import dev.omni.commons.security.core.TokenBlacklist;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * <h1>JWT 令牌服务</h1>
 * 提供令牌创建、解析和校验
 */
public class JwtService {

    private static final Logger log = LoggerFactory.getLogger(JwtService.class);

    private final JwtProperties jwtProperties;

    @Autowired(required = false)
    private TokenBlacklist tokenBlacklist;

    public JwtService(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * 创建 JWT Token
     */
    public String createToken(SecurityUser user) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtProperties.getExpiration());

        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());
        claims.put("username", user.getUsername());
        claims.put("roles", user.getRoles() != null ? new ArrayList<>(user.getRoles()) : Collections.emptyList());
        claims.put("permissions", user.getPermissions() != null ? new ArrayList<>(user.getPermissions()) : Collections.emptyList());

        return Jwts.builder()
                .subject(user.getId().toString())
                .claims(claims)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析 JWT Token
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证 Token 是否有效（检查签名 + 过期 + 可选黑名单）
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            if (tokenBlacklist != null && tokenBlacklist.isBlacklisted(token)) {
                log.warn("Token 在黑名单中");
                return false;
            }
            return true;
        } catch (JwtException e) {
            log.warn("Token 验证失败: {}", e.getMessage());
            return false;
        } catch (Exception e) {
            log.error("Token 验证异常", e);
            return false;
        }
    }

    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
