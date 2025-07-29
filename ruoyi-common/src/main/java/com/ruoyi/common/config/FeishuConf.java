package com.ruoyi.common.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "feishu")
public class FeishuConf {
    private String appId;          // 飞书应用App ID
    private String appSecret;      // 飞书应用App Secret
    private String approvalCode;    // 审批模板Code
    private String tokenUrl = "";        // 获取Token的API地址
    private String approvalUrl;     // 提交审批的API地址
}