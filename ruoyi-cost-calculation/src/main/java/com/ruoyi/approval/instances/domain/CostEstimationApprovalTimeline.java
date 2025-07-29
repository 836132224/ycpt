package com.ruoyi.approval.instances.domain;

import lombok.Data;

@Data
public class CostEstimationApprovalTimeline {
    private String instanceCode;
    private String createTime;
    private String type;
    private String nodeKey;
    private String taskId;
    private String openId;
    private String userId;
}
