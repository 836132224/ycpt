package com.ruoyi.feishu.enums;

/**
 * description：飞书消息类型枚举
 * author：李旗
 * date: 2025/04/08 08:45
 */
public enum FeishuMsgType {
    TEXT("text"),
    POST("post"),
    CARD("interactive"),
    IMAGE("image"),
    FILE("file");

    private final String type;

    FeishuMsgType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}