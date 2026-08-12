package dev.omni.commons.lock.local;

import dev.omni.commons.lock.core.DistributedLock;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * <h1>本地锁服务</h1>
 * 基于 ConcurrentHashMap + ReentrantLock 的默认分布式锁实现，单机场景够用，分布式部署需替换为 Redis、ZooKeeper 等实现
 */
public class LocalLockService implements DistributedLock {

    /**
     * 结果缓存条目，携带过期时间
     */
    private static class CacheEntry {
        final Object value;
        final long expireAtNanos;

        CacheEntry(Object value, long ttlSeconds) {
            this.value = value;
            this.expireAtNanos = System.nanoTime() + TimeUnit.SECONDS.toNanos(ttlSeconds);
        }

        boolean isExpired() {
            return System.nanoTime() > expireAtNanos;
        }
    }

    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CacheEntry> results = new ConcurrentHashMap<>();

    @Override
    public boolean tryLock(String key, long waitMs, long holdMs) {
        ReentrantLock lock = locks.computeIfAbsent(key, k -> new ReentrantLock());
        try {
            return lock.tryLock(waitMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @Override
    public void unlock(String key) {
        ReentrantLock lock = locks.get(key);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }

    /**
     * 获取幂等缓存结果
     * @param key  幂等键
     * @param type 目标类型
     * @param <T>  泛型参数
     * @return 缓存值，不存在或已过期时返回 null
     */
    @SuppressWarnings("unchecked")
    public <T> T getResult(String key, Class<T> type) {
        CacheEntry entry = results.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            results.remove(key);
            return null;
        }
        return (T) entry.value;
    }

    /**
     * 缓存幂等结果
     * @param key        幂等键
     * @param result     方法返回值
     * @param ttlSeconds 过期秒数
     */
    public void putResult(String key, Object result, long ttlSeconds) {
        results.put(key, new CacheEntry(result, ttlSeconds));
    }
}
