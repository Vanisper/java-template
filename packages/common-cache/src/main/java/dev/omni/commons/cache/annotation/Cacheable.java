package dev.omni.commons.cache.annotation;

import java.lang.annotation.*;
import java.util.concurrent.TimeUnit;

/**
 * <h1>缓存读取注解</h1>
 * 标注在方法上，AOP 切面自动检查缓存，命中则直接返回缓存结果，未命中则执行方法并缓存返回值
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Cacheable {

    /**
     * 缓存名称，作为缓存键前缀
     */
    String value();

    /**
     * SpEL 表达式，指定缓存键，默认从方法参数自动生成
     */
    String key() default "";

    /**
     * 过期秒数，默认 600 秒
     */
    long ttl() default 600;

    /**
     * 随机增量秒数，实际 TTL 为 ttl + random(0, randomTtl)，用于防止缓存雪崩
     */
    long randomTtl() default 0;
}
