package dev.omni.commons.lock.aop;

import dev.omni.commons.lock.annotation.Idempotent;
import dev.omni.commons.lock.annotation.Locked;
import dev.omni.commons.lock.core.DistributedLock;
import dev.omni.commons.lock.local.LocalLockService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

/**
 * <h1>锁切面</h1>
 * 拦截标注 {@link Locked} 和 {@link Idempotent} 的方法，自动处理分布式锁获取与幂等结果缓存
 */
@Aspect
public class LockAspect {

    private static final Logger log = LoggerFactory.getLogger(LockAspect.class);
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    private final DistributedLock distributedLock;
    private final LocalLockService localLockService;

    public LockAspect(DistributedLock distributedLock, LocalLockService localLockService) {
        this.distributedLock = distributedLock;
        this.localLockService = localLockService;
    }

    @Around("@annotation(locked)")
    public Object aroundLocked(ProceedingJoinPoint joinPoint, Locked locked) throws Throwable {
        String lockKey = evaluateSpel(locked.key(), joinPoint);

        boolean acquired = distributedLock.tryLock(lockKey, locked.waitMs(), locked.holdMs());
        if (!acquired) {
            log.warn("获取锁失败: {}", lockKey);
            throw new RuntimeException("获取分布式锁失败: " + lockKey);
        }

        try {
            log.debug("获取锁成功: {}", lockKey);
            return joinPoint.proceed();
        } finally {
            distributedLock.unlock(lockKey);
            log.debug("释放锁: {}", lockKey);
        }
    }

    @Around("@annotation(idempotent)")
    public Object aroundIdempotent(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String idempotentKey = evaluateSpel(idempotent.key(), joinPoint);

        Object cached = localLockService.getResult(idempotentKey, Object.class);
        if (cached != null) {
            log.debug("幂等缓存命中: {}", idempotentKey);
            return cached;
        }

        Object result = joinPoint.proceed();
        if (result != null) {
            localLockService.putResult(idempotentKey, result, idempotent.ttl());
            log.debug("幂等缓存写入: {}, ttl={}s", idempotentKey, idempotent.ttl());
        }
        return result;
    }

    /**
     * 使用 SpEL 解析表达式，方法参数名作为变量注入上下文
     */
    private String evaluateSpel(String expression, ProceedingJoinPoint joinPoint) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            Object[] args = joinPoint.getArgs();
            Parameter[] parameters = method.getParameters();

            EvaluationContext context = new StandardEvaluationContext();
            for (int i = 0; i < parameters.length; i++) {
                context.setVariable(parameters[i].getName(), args[i]);
            }

            Expression expr = PARSER.parseExpression(expression);
            Object value = expr.getValue(context);
            return value != null ? value.toString() : "";
        } catch (Exception e) {
            log.warn("SpEL 表达式解析失败: {}", expression, e);
            return expression;
        }
    }
}
