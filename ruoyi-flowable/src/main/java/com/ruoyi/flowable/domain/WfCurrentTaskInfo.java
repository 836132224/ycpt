package com.ruoyi.flowable.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 当前任务信息对象
 * 包含流程实例的当前任务相关信息
 */
@Data
public class WfCurrentTaskInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 任务编号
     */
    private String taskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务定义Key
     */
    private String taskDefKey;

    /**
     * 任务处理人ID
     */
    private String assigneeId;

    /**
     * 任务处理人名称
     */
    private String assigneeName;

    /**
     * 流程实例ID
     */
    private String procInsId;

    /**
     * 任务创建时间
     */
    private java.util.Date createTime;

    /**
     * 任务描述，可选的额外信息
     */
    private String description;

    /**
     * 候选用户ID列表
     */
    private List<String> candidateUserIds;

    /**
     * 候选用户ID列表（逗号分隔，兼容旧版本）
     */
    private String candidateUserIdsStr;

    /**
     * 候选用户名称列表
     */
    private List<String> candidateUserNames;

    /**
     * 候选用户名称列表（逗号分隔，兼容旧版本）
     */
    private String candidateUserNamesStr;

    /**
     * 候选用户组ID列表
     */
    private List<String> candidateGroupIds;

    /**
     * 候选用户组ID列表（逗号分隔，兼容旧版本）
     */
    private String candidateGroupIdsStr;

    /**
     * 候选用户组名称列表（逗号分隔）
     */
    private String candidateGroupNames;

    /**
     * 统一的候选用户ID列表
     * 包含所有候选用户ID和用户组中用户的ID
     */
    private List<String> unifiedCandidateUserIds;

    /**
     * 统一的候选用户ID列表（逗号分隔，兼容旧版本）
     */
    private String unifiedCandidateUserIdsStr;

    /**
     * 统一的候选用户名称列表（逗号分隔）
     */
    private String unifiedCandidateUserNamesStr;

    public WfCurrentTaskInfo() {
    }

    public WfCurrentTaskInfo(String taskId, String taskName, String assigneeId, String procInsId) {
        this.taskId = taskId;
        this.taskName = taskName;
        this.assigneeId = assigneeId;
        this.procInsId = procInsId;
    }
}