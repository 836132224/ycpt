package com.ruoyi.feishu.dto;

import lombok.Data;

@Data
public class FeishuEvent {
    private String challenge;  // 新增：用于URL验证
    private String type;       // 新增：事件类型（如 url_verification）
    private String schema;
    private Header header;
    private EventBody event;

    @Data
    public static class Header {
        private String event_id;
        private String event_type;
        private String token;
        private String app_id;
    }

    @Data
    public static class EventBody {
        private String approval_code;
        private String instance_code;
        private String status;
        private String operate_time;
        private String user_id;
        private String form;
    }
}