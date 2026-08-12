package dev.omni.commons.crud;

import dev.omni.commons.core.exception.BizException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class CrudApiInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        Object bean = handlerMethod.getBean();
        if (!(bean instanceof BaseController<?, ?>)) {
            return true;
        }
        CrudApi.Type type = mapMethodName(handlerMethod.getMethod().getName());
        if (type == null) {
            return true;
        }
        if (!CrudApiSupport.isAllowed(handlerMethod.getBeanType(), type)) {
            throw BizException.of(405, "接口未开放");
        }
        return true;
    }

    private static CrudApi.Type mapMethodName(String methodName) {
        return switch (methodName) {
            case "create" -> CrudApi.Type.CREATE;
            case "update" -> CrudApi.Type.UPDATE;
            case "delete" -> CrudApi.Type.DELETE;
            case "get" -> CrudApi.Type.GET;
            case "list" -> CrudApi.Type.LIST;
            case "page" -> CrudApi.Type.PAGE;
            default -> null;
        };
    }
}
