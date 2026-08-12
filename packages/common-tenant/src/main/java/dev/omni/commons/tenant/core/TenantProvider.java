package dev.omni.commons.tenant.core;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * <h1>租户解析接口</h1>
 * 从 HTTP 请求中解析租户 ID，默认从 {@code X-Tenant-Id} header 提取
 */
public interface TenantProvider {

    /**
     * 从请求中解析租户 ID
     *
     * @param request HTTP 请求
     * @return 租户 ID，解析失败返回 {@code null}
     */
    String resolveTenantId(HttpServletRequest request);

    /**
     * <h1>默认租户解析器</h1>
     * 从 {@code X-Tenant-Id} header 解析租户 ID
     */
    class Default implements TenantProvider {

        public static final String TENANT_HEADER = "X-Tenant-Id";

        @Override
        public String resolveTenantId(HttpServletRequest request) {
            String tenantId = request.getHeader(TENANT_HEADER);
            return StringUtils.hasText(tenantId) ? tenantId : null;
        }
    }
}
