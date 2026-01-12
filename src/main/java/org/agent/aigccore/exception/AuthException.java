package org.agent.aigccore.exception;

/**
 * 认证异常类
 */
public class AuthException extends RuntimeException {
    
    private String errorCode;
    
    public AuthException(String message) {
        super(message);
    }
    
    public AuthException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public AuthException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AuthException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
