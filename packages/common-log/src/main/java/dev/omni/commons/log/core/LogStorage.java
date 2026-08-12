package dev.omni.commons.log.core;

import dev.omni.commons.log.model.OperationRecord;

/**
 * <h1>日志存储接口</h1>
 * 定义操作记录持久化接口，默认实现输出到 SLF4J
 */
public interface LogStorage {

    /**
     * 保存一条操作记录
     * @param record 操作记录
     */
    void save(OperationRecord record);
}
