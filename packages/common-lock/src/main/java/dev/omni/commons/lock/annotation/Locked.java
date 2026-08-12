package dev.omni.commons.lock.annotation;

import java.lang.annotation.*;

/**
 * <h1>分布式锁注解</h1>
 * 标注在方法上，AOP 切面自动获取分布式锁，方法执行完成后释放锁
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Locked {

    /**
     * SpEL 表达式，指定锁的键
     */
    String key();

    /**
     * 等待获取锁的最大毫秒数，默认 3000
     */
    long waitMs() default 3000;

    /**
     * 持有锁的最大毫秒数，默认 10000
     */
    long holdMs() default 10000;
}
