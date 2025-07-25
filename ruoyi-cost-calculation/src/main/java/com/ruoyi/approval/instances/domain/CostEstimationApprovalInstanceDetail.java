package com.ruoyi.approval.instances.domain;

import lombok.Data;

import java.util.List;

@Data
public class CostEstimationApprovalInstanceDetail {
    private String approvalCode;
    private String approvalName;
    private String departmentId;
    private String endTime;
    private String form;
    private String instanceCode;
    private String openId;
    private Boolean reverted;
    private String serialNumber;
    private String startTime;
    private String status;
    private String userId;

    private List<CostEstimationApprovalTask> taskList;

    private List<CostEstimationApprovalTimeline> timelineList;
}
