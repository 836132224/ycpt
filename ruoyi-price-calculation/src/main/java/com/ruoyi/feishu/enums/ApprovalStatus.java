package com.ruoyi.feishu.enums;

public enum ApprovalStatus {
    NOT_INITIATED(0, "未发起"),
    IN_PROGRESS(1, "进行中"),
    APPROVED(2, "已通过"),
    REJECTED(3, "已拒绝"),
    CANCELED(4, "已取消"),
    DELETED(5, "已删除");
    
    private final int code;
    private final String desc;

    ApprovalStatus(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}