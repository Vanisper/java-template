package dev.omni.commons.cache.annotation;

import java.lang.annotation.*;

/**
 * <h1>缓存清除注解</h1>
 * 标注在方法上，方法执行后自动清除指定缓存
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CacheEvict {

    /**
     * 缓存名称
     */
    String value();

    /**
     * SpEL 表达式，指定要清除的缓存键，与 allEntries 互斥
     */
    String key() default "";

    /**
     * 是否清空该名称下的所有缓存，与 key 互斥
     */
    boolean allEntries() default false;
}
