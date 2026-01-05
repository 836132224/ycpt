package com.ruoyi.common.flowable.dto;

import lombok.Data;

@Data
public class BotMessageDTO {
    private String approvalCode;    // 审批定义Code
    private String instanceCode;    // 实例Code
    private String userId;          // 接收人ID
    private String openId;          // 接收人OpenID
    private String title;           // 消息标题
    private String content;         // 消息内容
    private String status;          // 状态
    private String taskUrl;         // 任务跳转URL
}