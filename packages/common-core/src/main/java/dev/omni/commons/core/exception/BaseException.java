package dev.omni.commons.core.exception;

import lombok.Getter;

/**
 * 项目异常基类，所有业务异常和系统异常均继承此类
 */
@Getter
public abstract class BaseException extends RuntimeException {

    private final int code;
    private final String message;

    protected BaseException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    protected BaseException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
