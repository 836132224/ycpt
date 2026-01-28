package com.ruoyi.common.flowable.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class ApprovalDTO {
    private String initiatorId;      // 发起人飞书ID
    private String initiatorName;    // 发起人姓名
    private String departmentId;     // 部门ID
    private String title;           // 审批标题
    private String content;         // 审批内容
    private List<String> approvers; // 审批人列表
    private List<String> ccUsers;   // 抄送人列表
    private Map<String, Object> formData; // 表单数据
}