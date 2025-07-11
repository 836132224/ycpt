package com.ruoyi.feishu.exception;


public class FeishuApiException extends RuntimeException {
    private final int code;
    
    public FeishuApiException(int code, String message) {
        super("飞书API错误[" + code + "]: " + message);
        this.code = code;
    }
    
    public boolean isTokenInvalid() {
        return code == 99991661; // Token无效错误码
    }
}