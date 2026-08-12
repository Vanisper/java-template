package dev.omni.commons.cache.caffeine;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import dev.omni.commons.cache.core.CacheService;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * <h1>Caffeine 缓存服务</h1>
 * 基于 Caffeine 的默认缓存实现，支持最大容量限制和逐出监听，业务模块可提供自定义 CacheService Bean 覆盖
 */
public class CaffeineCacheService implements CacheService {

    private static final int DEFAULT_MAX_SIZE = 1000;

    /**
     * 缓存键条目，携带创建时间便于基于 TTL 判断有效期
     */
    private static class CacheEntry {
        final Object value;
        final long ttlSeconds;
        final long createTimeNanos;

        CacheEntry(Object value, long ttlSeconds) {
            this.value = value;
            this.ttlSeconds = ttlSeconds;
            this.createTimeNanos = System.nanoTime();
        }

        boolean isExpired() {
            return System.nanoTime() - createTimeNanos > TimeUnit.SECONDS.toNanos(ttlSeconds);
        }
    }

    private final Cache<String, CacheEntry> cache;
    private final ConcurrentHashMap<String, Set<String>> nameIndex;

    public CaffeineCacheService() {
        this.cache = Caffeine.newBuilder()
                .maximumSize(DEFAULT_MAX_SIZE)
                .build();
        this.nameIndex = new ConcurrentHashMap<>();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        CacheEntry entry = cache.getIfPresent(key);
        if (entry == null) {
            return null;
        }
        if (entry.isExpired()) {
            cache.invalidate(key);
            return null;
        }
        return (T) entry.value;
    }

    @Override
    public void put(String key, Object value, long ttlSeconds) {
        CacheEntry entry = new CacheEntry(value, ttlSeconds);
        cache.put(key, entry);
        // 按缓存名前缀索引，便于批量清除
        String prefix = extractPrefix(key);
        nameIndex.computeIfAbsent(prefix, k -> ConcurrentHashMap.newKeySet()).add(key);
    }

    @Override
    public void evict(String key) {
        cache.invalidate(key);
        String prefix = extractPrefix(key);
        Set<String> keys = nameIndex.get(prefix);
        if (keys != null) {
            keys.remove(key);
        }
    }

    @Override
    public boolean exists(String key) {
        CacheEntry entry = cache.getIfPresent(key);
        return entry != null && !entry.isExpired();
    }

    /**
     * 清除指定缓存名称下的所有条目
     * @param cacheName 缓存名称
     */
    public void evictAll(String cacheName) {
        Set<String> keys = nameIndex.remove(cacheName);
        if (keys != null) {
            cache.invalidateAll(keys);
        }
    }

    /**
     * 清理所有过期条目
     */
    public void cleanUp() {
        cache.cleanUp();
    }

    /**
     * 从缓存键中提取名称前缀（":" 之前的部分）
     */
    private String extractPrefix(String key) {
        int idx = key.indexOf(':');
        return idx > 0 ? key.substring(0, idx) : key;
    }
}
