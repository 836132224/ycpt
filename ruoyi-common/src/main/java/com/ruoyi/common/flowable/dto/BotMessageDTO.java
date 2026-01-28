package com.ruoyi.common.flowable.dto;

import lombok.Data;

@Data
public class BotMessageDTO {
    private String approvalCode;    // 审批定义Code
    private String instanceCode;    // 实例Code
    private String userId;          // 接收人ID
    private String uuid;          // 自定义的幂等 ID，最大长度为 ，用于保证消息只发送一次。64UUID 和 user_id 相同的请求，只会发送一次消息。
    private String title;           // 消息标题
    private String content;         // 消息内容
    private String status;          // 状态
    private String taskUrl;         // 任务跳转URL
}