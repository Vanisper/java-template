package dev.omni.commons.cache.core;

/**
 * <h1>缓存服务接口</h1>
 * 定义缓存读写操作，默认基于 Caffeine 本地缓存实现，可通过自定义 Bean 扩展为 Redis 等分布式缓存
 */
public interface CacheService {

    /**
     * 从缓存中获取指定类型的数据
     * @param key  缓存键
     * @param type 目标类型
     * @param <T>  泛型参数
     * @return 缓存值，不存在时返回 null
     */
    <T> T get(String key, Class<T> type);

    /**
     * 将数据写入缓存并设置过期时间
     * @param key        缓存键
     * @param value      缓存值
     * @param ttlSeconds 过期秒数
     */
    void put(String key, Object value, long ttlSeconds);

    /**
     * 删除指定缓存
     * @param key 缓存键
     */
    void evict(String key);

    /**
     * 检查缓存是否存在
     * @param key 缓存键
     * @return 存在返回 true
     */
    boolean exists(String key);
}
