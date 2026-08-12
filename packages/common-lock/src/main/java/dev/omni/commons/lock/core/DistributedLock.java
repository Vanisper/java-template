package dev.omni.commons.lock.core;

/**
 * <h1>分布式锁接口</h1>
 * 定义分布式锁的获取与释放操作，默认基于本地 ReentrantLock 实现，可通过自定义 Bean 扩展为 Redis、ZooKeeper 等分布式实现
 */
public interface DistributedLock {

    /**
     * 尝试获取锁
     * @param key     锁键
     * @param waitMs  最大等待毫秒数
     * @param holdMs  最大持有毫秒数
     * @return 获取成功返回 true，超时返回 false
     */
    boolean tryLock(String key, long waitMs, long holdMs);

    /**
     * 释放锁
     * @param key 锁键
     */
    void unlock(String key);
}
