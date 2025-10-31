package com.ruoyi.approval.instances.domain;

import lombok.Data;

import java.util.List;

@Data
public class CostEstimationApprovalTask {
    private String instanceCode;
    private String taskId;
    private String nodeId;
    private String nodeName;
    private String openId;
    private String startTime;
    private String endTime;
    private String status;
    private String type;

    private String nickName;

    private List<CostEstimationApprovalTimeline> timelines;
}
