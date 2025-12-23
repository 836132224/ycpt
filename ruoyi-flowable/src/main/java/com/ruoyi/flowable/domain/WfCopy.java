package com.ruoyi.flowable.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 *
 * 流程抄送对象 wf_copy
 *
 */
@Data
@EqualsAndHashCode(callSuper = true)

public class WfCopy extends BaseEntity {

    private static final long serialVersionUID=1L;

    /**
     * 抄送主键
     */

    private Long copyId;
    /**
     * 抄送标题
     */
    private String title;
    /**
     * 流程主键
     */
    private String processId;
    /**
     * 流程名称
     */
    private String processName;
    /**
     * 流程分类主键
     */
    private String categoryId;
    /**
     * 部署主键
     */
    private String deploymentId;
    /**
     * 流程实例主键
     */
    private String instanceId;
    /**
     * 任务主键
     */
    private String taskId;
    /**
     * 用户主键
     */
    private String userId;
    /**
     * 发起人Id
     */
    private String originatorId;
    /**
     * 发起人名称
     */
    private String originatorName;
    /**
     * 删除标志（0代表存在 2代表删除）
     */

    private String delFlag;

}
