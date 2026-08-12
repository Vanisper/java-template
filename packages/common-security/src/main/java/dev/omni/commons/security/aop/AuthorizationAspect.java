package dev.omni.commons.security.aop;

import dev.omni.commons.security.annotation.RequirePermission;
import dev.omni.commons.security.annotation.RequireRole;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;

import java.lang.reflect.Method;

/**
 * <h1>权限注解切面</h1>
 * 拦截 {@link RequirePermission} 与 {@link RequireRole}，方法级注解优先于类级
 */
@Aspect
public class AuthorizationAspect {

    @Around("@annotation(dev.omni.commons.security.annotation.RequirePermission) || "
            + "@within(dev.omni.commons.security.annotation.RequirePermission)")
    public Object checkPermission(ProceedingJoinPoint pjp) throws Throwable {
        RequirePermission annotation = resolveAnnotation(
                pjp, RequirePermission.class, RequirePermission.class);
        if (annotation != null) {
            PermissionSupport.assertPermission(annotation.value());
        }
        return pjp.proceed();
    }

    @Around("@annotation(dev.omni.commons.security.annotation.RequireRole) || "
            + "@within(dev.omni.commons.security.annotation.RequireRole)")
    public Object checkRole(ProceedingJoinPoint pjp) throws Throwable {
        RequireRole annotation = resolveAnnotation(
                pjp, RequireRole.class, RequireRole.class);
        if (annotation != null) {
            PermissionSupport.assertRole(annotation.value());
        }
        return pjp.proceed();
    }

    private static <A extends java.lang.annotation.Annotation> A resolveAnnotation(
            ProceedingJoinPoint pjp, Class<A> annotationType, Class<A> methodAnnotationType) {
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        Method method = signature.getMethod();
        A methodAnnotation = AnnotationUtils.findAnnotation(method, methodAnnotationType);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return AnnotationUtils.findAnnotation(pjp.getTarget().getClass(), annotationType);
    }
}
