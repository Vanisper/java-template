package dev.omni.commons.tenant.filter;

import dev.omni.commons.tenant.core.TenantContext;
import dev.omni.commons.tenant.core.TenantProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * <h1>租户过滤器</h1>
 * 在每个请求中通过 {@link TenantProvider} 解析租户 ID 并设置到 {@link TenantContext}，请求结束时自动清理
 */
public class TenantFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TenantFilter.class);

    private final TenantProvider tenantProvider;

    public TenantFilter(TenantProvider tenantProvider) {
        this.tenantProvider = tenantProvider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String tenantId = tenantProvider.resolveTenantId(request);
        if (tenantId != null) {
            TenantContext.setCurrentTenant(tenantId);
            log.debug("租户上下文已设置: tenantId={}", tenantId);
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
