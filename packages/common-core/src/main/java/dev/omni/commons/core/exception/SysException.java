package dev.omni.commons.core.exception;

/**
 * <h1>系统异常</h1>
 * 用于表示非预期的系统级错误（如数据库连接失败等）
 */
public class SysException extends BaseException {

    public SysException(int code, String message) {
        super(code, message);
    }

    public SysException(int code, String message, Throwable cause) {
        super(code, message, cause);
    }

    public static SysException of(int code, String message) {
        return new SysException(code, message);
    }

    public static SysException of(int code, String message, Throwable cause) {
        return new SysException(code, message, cause);
    }
}
