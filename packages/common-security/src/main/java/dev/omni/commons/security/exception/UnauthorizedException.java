package dev.omni.commons.security.exception;

/**
 * <h1>未认证异常</h1>
 * 通常对应 HTTP 401
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}
