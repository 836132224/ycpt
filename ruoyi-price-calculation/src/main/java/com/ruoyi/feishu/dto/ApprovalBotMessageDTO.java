package com.ruoyi.feishu.dto;

import com.alibaba.fastjson2.JSONObject;

public class ApprovalBotMessageDTO {
    private String approvalCode;
    private String nodeId;
    private String userId;
    private String msgType;
    private JSONObject content;

    // Getters and Setters
    public String getApprovalCode() { return approvalCode; }
    public void setApprovalCode(String approvalCode) { this.approvalCode = approvalCode; }

    public String getNodeId() { return nodeId; }
    public void setNodeId(String nodeId) { this.nodeId = nodeId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getMsgType() { return msgType; }
    public void setMsgType(String msgType) { this.msgType = msgType; }

    public JSONObject getContent() { return content; }
    public void setContent(JSONObject content) { this.content = content; }
}
