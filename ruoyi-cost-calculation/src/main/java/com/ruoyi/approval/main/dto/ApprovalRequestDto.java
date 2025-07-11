package com.ruoyi.approval.main.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Data
public class ApprovalRequestDto {
    @NotBlank
    private String taskId; // 审批任务ID
    @NotBlank
    private String operatorOpenId; // 操作人open_id
    
    private String comment; // 审批意见
    
    private Map<String, Object> formData; // 需要填写的表单数据

    private String instanceCode;

    private String approvalCode;
}