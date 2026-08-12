package dev.omni.commons.security.exception;

/**
 * <h1>权限不足异常</h1>
 * 通常对应 HTTP 403
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}
