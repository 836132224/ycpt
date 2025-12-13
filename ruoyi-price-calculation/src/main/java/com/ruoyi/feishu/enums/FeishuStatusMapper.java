package com.ruoyi.feishu.enums;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class FeishuStatusMapper {
    private static final Map<String, ApprovalStatus> STATUS_MAP = new HashMap<>();
    
    static {
        STATUS_MAP.put("PENDING", ApprovalStatus.IN_PROGRESS);
        STATUS_MAP.put("APPROVED", ApprovalStatus.APPROVED);
        STATUS_MAP.put("REJECTED", ApprovalStatus.REJECTED);
        STATUS_MAP.put("CANCELED", ApprovalStatus.CANCELED);
        STATUS_MAP.put("DELETED", ApprovalStatus.DELETED);
        STATUS_MAP.put("RECALL", ApprovalStatus.CANCELED);
    }
    
    public ApprovalStatus map(String feishuStatus) {
        return STATUS_MAP.getOrDefault(feishuStatus, ApprovalStatus.NOT_INITIATED);
    }
}