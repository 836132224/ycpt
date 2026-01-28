package com.ruoyi.approval.instances.dto;

import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import lombok.Data;

import java.util.List;

// 审批状态返回DTO
@Data
public class ApprovalStatusDTO {
    private String instanceId;
    private String currentStatus;
    private List<String> currentHandlers;
    private List<CostEstimationApprovalTask> allTasks;
}