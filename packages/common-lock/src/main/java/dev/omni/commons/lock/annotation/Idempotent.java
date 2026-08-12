package dev.omni.commons.lock.annotation;

import java.lang.annotation.*;

/**
 * <h1>幂等注解</h1>
 * 标注在方法上，AOP 切面根据幂等键缓存方法返回值，ttl 期间内相同键的调用直接返回缓存结果
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {

    /**
     * SpEL 表达式，指定幂等键
     */
    String key();

    /**
     * 结果缓存秒数，默认 60
     */
    long ttl() default 60;
}
