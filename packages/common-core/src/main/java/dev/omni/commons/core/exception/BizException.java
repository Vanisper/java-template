package dev.omni.commons.core.exception;

/**
 * <h1>业务异常</h1>
 * 用于表示可预期的业务逻辑错误
 */
public class BizException extends BaseException {

    public BizException(int code, String message) {
        super(code, message);
    }

    public BizException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    /**
     * 快捷创建业务异常
     */
    public static BizException of(int code, String message) {
        return new BizException(code, message);
    }
}
