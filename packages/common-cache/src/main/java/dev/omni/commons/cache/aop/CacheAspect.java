package dev.omni.commons.cache.aop;

import dev.omni.commons.cache.annotation.CacheEvict;
import dev.omni.commons.cache.annotation.Cacheable;
import dev.omni.commons.cache.caffeine.CaffeineCacheService;
import dev.omni.commons.cache.core.CacheService;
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
import java.util.concurrent.ThreadLocalRandom;

/**
 * <h1>缓存切面</h1>
 * 拦截标注 {@link Cacheable} 和 {@link CacheEvict} 的方法，自动处理缓存读写与清除
 */
@Aspect
public class CacheAspect {

    private static final Logger log = LoggerFactory.getLogger(CacheAspect.class);
    private static final ExpressionParser PARSER = new SpelExpressionParser();

    private final CacheService cacheService;

    public CacheAspect(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @Around("@annotation(cacheable)")
    public Object aroundCacheable(ProceedingJoinPoint joinPoint, Cacheable cacheable) throws Throwable {
        String cacheKey = buildKey(cacheable.value(), cacheable.key(), joinPoint);
        long ttl = cacheable.ttl() + ThreadLocalRandom.current().nextLong(cacheable.randomTtl() + 1);

        Object cached = cacheService.get(cacheKey, Object.class);
        if (cached != null) {
            log.debug("缓存命中: {}", cacheKey);
            return cached;
        }

        Object result = joinPoint.proceed();
        if (result != null) {
            cacheService.put(cacheKey, result, ttl);
            log.debug("缓存写入: {}, ttl={}s", cacheKey, ttl);
        }
        return result;
    }

    @Around("@annotation(cacheEvict)")
    public Object aroundCacheEvict(ProceedingJoinPoint joinPoint, CacheEvict cacheEvict) throws Throwable {
        Object result = joinPoint.proceed();

        if (cacheEvict.allEntries()) {
            if (cacheService instanceof CaffeineCacheService caffeineService) {
                caffeineService.evictAll(cacheEvict.value());
            }
            log.debug("批量清除缓存: {}", cacheEvict.value());
        } else {
            String cacheKey = buildKey(cacheEvict.value(), cacheEvict.key(), joinPoint);
            cacheService.evict(cacheKey);
            log.debug("清除缓存: {}", cacheKey);
        }
        return result;
    }

    /**
     * 构造缓存键：{cacheName}:{resolvedKey}
     */
    private String buildKey(String cacheName, String keyExpression, ProceedingJoinPoint joinPoint) {
        String resolvedKey = resolveKey(keyExpression, joinPoint);
        return cacheName + ":" + resolvedKey;
    }

    /**
     * 解析缓存键表达式，为空时基于类名、方法名和参数自动生成
     */
    private String resolveKey(String keyExpression, ProceedingJoinPoint joinPoint) {
        if (keyExpression != null && !keyExpression.isEmpty()) {
            return evaluateSpel(keyExpression, joinPoint);
        }
        // 默认：类名#方法名:参数哈希
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String base = signature.getDeclaringTypeName() + "#" + signature.getName();
        if (joinPoint.getArgs() != null && joinPoint.getArgs().length > 0) {
            int argsHash = java.util.Arrays.deepHashCode(joinPoint.getArgs());
            return base + ":" + argsHash;
        }
        return base;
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
