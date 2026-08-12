package cn.xxb.admin.security;

import dev.omni.commons.log.core.OperatorProvider;
import dev.omni.commons.security.core.SecurityContext;
import org.springframework.stereotype.Component;

/**
 * <h1>安全操作人提供者</h1>
 * 从安全上下文获取当前登录用户作为操作人
 */
@Component
public class SecurityOperatorProvider implements OperatorProvider {

    @Override
    public String getCurrentOperator() {
        var user = SecurityContext.getCurrentUser();
        if (user != null) {
            return user.getUsername();
        }
        return OperatorProvider.super.getCurrentOperator();
    }
}
