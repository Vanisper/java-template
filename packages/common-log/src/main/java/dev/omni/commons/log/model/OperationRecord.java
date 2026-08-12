package dev.omni.commons.log.model;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * <h1>操作记录</h1>
 * 封装一次操作的全部信息，由切面填充后交给存储层持久化
 */
@Data
public class OperationRecord {

    /** 操作人 */
    private String operator;

    /** 操作描述 */
    private String action;

    /** 目标类 */
    private String targetClass;

    /** 目标方法 */
    private String targetMethod;

    /** 方法参数（JSON） */
    private String params;

    /** 执行结果或异常信息 */
    private String result;

    /** 是否成功 */
    private boolean success;

    /** 耗时（毫秒） */
    private long costMs;

    /** 时间戳 */
    private LocalDateTime timestamp;
}
