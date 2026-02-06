package com.ruoyi.common.flowable.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class InstanceDTO {
    private String approvalCode;     // 实例编号
    private String instanceId;     // 实例编号
    private String title;     // 实例编号
    private String status;         //状态
    private String userId;          // 发起人ID
    private String userName;        // 发起人姓名
    private String openId;          // 发起人OpenID
    private String departmentId;    // 部门ID
    private Long startTime;         // 开始时间
    private Long endTime;           // 结束时间
    private String serialNumber;    // 流水号
    private String pcUrl;             // 跳转地址
    private Map<String, Object> formData; // 表单数据
    private List<TaskNode> taskNodes;     // 任务节点
    private List<String> ccUsers; // 抄送人列表(仅CC节点)

    @Data
    public static class TaskNode {
        private String id;          // 节点ID
        private String name;        // 节点名称
        private String nodeType;    // 节点类型(APPROVE/CC)
        private String customNodeId; // 自定义节点ID
        private String userId;      // 处理人ID
        private String openId;      // 处理人OpenID
        private String status;      // 状态(PENDING/APPROVED/REJECTED/TRANSFERRED)
        private Long startTime;     // 开始时间
        private Long endTime;       // 结束时间
    }
}