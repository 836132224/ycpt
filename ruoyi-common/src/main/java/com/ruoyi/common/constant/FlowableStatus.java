package com.ruoyi.common.constant;

/**
 * 流程状态
 *
 * @author ruoyi
 *
 */
public class FlowableStatus {
    /**
     * 审批中
     */
    public static final String PENDING = "PENDING";

    /**
     * 任务同意
     */
    public static final String APPROVED = "APPROVED";

    /**
     * 任务拒绝
     */
    public static final String REJECTED = "REJECTED";

    /**
     * 任务转交
     */
    public static final String TRANSFERRED = "TRANSFERRED";

    /**
     * 任务加签
     */
    public static final String COUNTERSIGN = "COUNTERSIGN";

    /**
     * 任务通过但审批人未操作。审批人看不到该任务时，如需查看可抄送至该审批人
     */
    public static final String DONE = "DONE";

    /**
     * 审批发起人撤回
     */
    public static final String CANCELED = "CANCELED";

    /**
     * 审批被删除
     */
    public static final String DELETED = "DELETED";

    /**
     * 状态隐藏（不显示状态）
     */
    public static final String HIDDEN = "HIDDEN";

    /**
     * 审批终止
     */
    public static final String TERMINATED = "TERMINATED";

    /**
     * 审批退回
     */
    public static final String BACK = "BACK";
}
