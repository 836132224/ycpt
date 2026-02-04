package com.ruoyi.flowable.dto;

import lombok.Data;

import java.util.Date;

@Data
public class RollbackState {
    private String stateId;
    private String processInstanceId;
    private String processDefinitionId;
    private String originalTaskId;
    private String originalTaskDefinitionKey;
    private String rollbackNodeId;
    private String gatewayId;
    private String originalBranchId;
    private String reason;
    private Date createTime;
    private Date completeTime;

}