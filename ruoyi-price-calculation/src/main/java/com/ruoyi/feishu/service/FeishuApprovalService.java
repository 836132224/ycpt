package com.ruoyi.feishu.service;


import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.feishu.dto.ApprovalBotMessageDTO;
import org.springframework.http.HttpMethod;

import java.util.List;
import java.util.Map;

public interface FeishuApprovalService {

    /**
     * 发送审批bot消息
     * @param dto
     * @return
     */
    public JSONObject sendBotMessage(ApprovalBotMessageDTO dto);

    /**
     * 更新审批 Bot 消息
     */
    public JSONObject updateBotMessage(String messageId, JSONObject newContent);

    /**
     * 获取飞书应用tenant_access_token
     * @return
     */
    String getAccessToken();

    /**
     * 根据审批示例id获取审批状态
     * @param instanceId
     * @return
     */
    public JSONObject getApprovalStatus(String instanceId);

    /**
     * 根据手机号查询用户id
     * @param mobile
     * @return
     * @throws Exception
     */
    String getUserIdByMobile(String mobile) throws Exception;

    /**
     * 提交审批
     * @param userId
     * @param form
     * @return
     */
    JSONObject submitApproval(String userId,String form);

    JSONObject submitXxApproval(String userId,String form);

    public JSONObject submitCBApproval(String userId, String formData);

    /**
     * 获取审批定义
     * @return
     */
    String getApprovalDefinition();

    /**
     * 同步审批状态
     * @param instanceId
     * @return
     */
    int syncApprovalStatus(String instanceId);


    /**
     * 同步所有审批状态
     */
    public void syncAllPendingApprovals();

    public JSONObject searchApprovalInstances(String instanceCode);

    /**
     * 根据审批模板 code 查询所有审批实例
     *
     * @param approvalCode 审批模板唯一标识
     * @return 分页的审批实例列表
     */
    JSONObject searchApprovalInstancesByCode(String approvalCode);


    public JSONObject searchDetail(String approvalCode);

    /**
     * 获取审批实例
     * @param instanceId
     * @return
     */
    Map<String, Object> getApprovalInstance(String instanceId);

    String withdrawProcess(String processId, String userId, String accessToken);

    public String callFeishuApi(String url, HttpMethod method, Object body, String accessToken);



    boolean cancelApprovalInstance(String approvalCode, String instanceCode, String userId);

    public boolean rollbackApprovalInstance(String instanceCode, String taskId, String userId, String[] nodeKey);

    public List<JSONObject> getPotentialTasks(String instanceCode);

    JSONObject submitFormData(Map<String, Object> params);

    JSONObject submitYxApproval(String userId, String form);
}
