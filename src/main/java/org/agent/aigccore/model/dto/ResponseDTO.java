package org.agent.aigccore.model.dto;

public class ResponseDTO<T> {
    private boolean success;
    private String message;
    private T data;
    
    public ResponseDTO() {}
    
    public ResponseDTO(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }
    
    public static <T> ResponseDTO<T> success(T data, String message) {
        return new ResponseDTO<>(true, message, data);
    }
    
    public static <T> ResponseDTO<T> success(T data) {
        return new ResponseDTO<>(true, "操作成功", data);
    }
    
    public static <T> ResponseDTO<T> success(String message) {
        return new ResponseDTO<>(true, message, null);
    }
    
    public static <T> ResponseDTO<T> error(String message) {
        return new ResponseDTO<>(false, message, null);
    }
    
    // Getters and setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
}