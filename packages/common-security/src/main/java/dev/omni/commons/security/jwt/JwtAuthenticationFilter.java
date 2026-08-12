package dev.omni.commons.security.jwt;

import dev.omni.commons.security.core.SecurityContext;
import dev.omni.commons.security.core.SecurityUser;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * <h1>JWT 认证过滤器</h1>
 * 从 Authorization header 提取 Bearer token 并验证
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String AUTHORIZATION_HEADER = "Authorization";

    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public JwtAuthenticationFilter(JwtService jwtService, JwtProperties jwtProperties) {
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        for (String excludePath : jwtProperties.getExcludePaths()) {
            if (pathMatcher.match(excludePath, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        if (token != null && jwtService.validateToken(token)) {
            try {
                Claims claims = jwtService.parseToken(token);
                SecurityUser user = buildSecurityUser(claims);
                SecurityContext.set(user);
                setupSpringSecurityContext(claims);
                log.debug("认证成功: userId={}", user.getId());
            } catch (Exception e) {
                log.warn("Token 解析失败", e);
            }
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContext.clear();
        }
    }

    /**
     * 从 Authorization header 提取 Bearer token
     */
    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(header) && header.startsWith(BEARER_PREFIX)) {
            return header.substring(BEARER_PREFIX.length());
        }
        return null;
    }

    /**
     * 从 JWT Claims 构建 SecurityUser
     */
    @SuppressWarnings("unchecked")
    private SecurityUser buildSecurityUser(Claims claims) {
        Long id = claims.get("id", Long.class);
        String username = claims.get("username", String.class);
        List<String> roles = claims.get("roles", List.class);
        List<String> permissions = claims.get("permissions", List.class);

        return new SecurityUser() {
            @Override
            public Long getId() {
                return id;
            }

            @Override
            public String getUsername() {
                return username;
            }

            @Override
            public Collection<String> getRoles() {
                return roles != null ? roles : Collections.emptyList();
            }

            @Override
            public Collection<String> getPermissions() {
                return permissions != null ? permissions : Collections.emptyList();
            }
        };
    }

    /**
     * 设置 Spring Security 上下文
     */
    private void setupSpringSecurityContext(Claims claims) {
        List<String> roles = claims.get("roles", List.class);
        List<String> permissions = claims.get("permissions", List.class);

        List<SimpleGrantedAuthority> authorities = Stream.concat(
                (roles != null ? roles.stream() : Stream.<String>empty())
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r)),
                (permissions != null ? permissions.stream() : Stream.<String>empty())
                        .map(SimpleGrantedAuthority::new)
        ).collect(Collectors.toList());

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        claims.getSubject(),
                        null,
                        authorities
                );
        authentication.setDetails(claims);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
