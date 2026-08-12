package dev.omni.commons.log.annotation;

import java.lang.annotation.*;

/**
 * <h1>操作日志注解</h1>
 * 标注在方法上，AOP 切面自动记录操作日志
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {

    /**
     * 操作描述，如"删除用户"
     */
    String value();
}
