package org.agent.aigccore.exception;

/**
 * 用户相关异常类
 */
public class UserException extends RuntimeException {
    
    private String errorCode;
    
    public UserException(String message) {
        super(message);
    }
    
    public UserException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public UserException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public UserException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
    
    public String getErrorCode() {
        return errorCode;
    }
}
