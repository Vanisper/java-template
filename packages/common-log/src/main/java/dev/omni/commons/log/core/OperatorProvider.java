package dev.omni.commons.log.core;

/**
 * <h1>操作人提供者</h1>
 * 定义获取当前操作人的接口，业务模块可实现此接口从安全上下文获取用户信息
 */
public interface OperatorProvider {

    /**
     * 获取当前操作人
     * @return 操作人标识，默认返回 "anonymous"
     */
    default String getCurrentOperator() {
        return "anonymous";
    }
}
