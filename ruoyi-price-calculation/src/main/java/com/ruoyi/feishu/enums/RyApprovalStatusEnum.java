package com.ruoyi.feishu.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 审批状态枚举（若依风格）
 */
@Getter
@AllArgsConstructor
public enum RyApprovalStatusEnum  {

    UNSTARTED(0, "未发起", "null"),
    CANCELED(1, "已取消", "CANCELED"),
    PROCESSING(2, "审批中", "PENDING"),
    APPROVED(3, "已通过", "APPROVED"),
    REJECTED(4, "已拒绝", "REJECTED"),
    DELETED(5, "已删除", "DELETED");

    private final Integer status;
    private final String desc;
    private final String feishuStatus;

    public static RyApprovalStatusEnum fromFeishuStatus(String feishuStatus) {
        for (RyApprovalStatusEnum value : values()) {
            if (value.feishuStatus.equals(feishuStatus)) {
                return value;
            }
        }
        return null;
    }

    public Integer getCode() {
        return status;
    }
}