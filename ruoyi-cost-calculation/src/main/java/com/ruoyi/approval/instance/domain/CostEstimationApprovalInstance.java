package com.ruoyi.approval.instance.domain;

import com.alibaba.fastjson2.JSONObject;
import lombok.Data;

@Data
public class CostEstimationApprovalInstance {

    private String id;
    private String approvalId;
    private String approvalCode;
    private String approvalName;
    private String groupName;
    private String instanceCode;
    private String serialId;
    private String startTime;     // 修改为 String 类型
    private String endTime;       // 修改为 String 类型
    private String status;
    private String userId;
    private String title;
    private JSONObject extra;
}
