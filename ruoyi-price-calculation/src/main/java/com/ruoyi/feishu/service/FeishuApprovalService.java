package com.ruoyi.feishu.service;


import com.alibaba.fastjson2.JSONObject;

import java.util.Map;

public interface FeishuApprovalService {



    /**
     * 获取飞书应用tenant_access_token
     * @return
     */
    String getAccessToken();


    public String getUserIdByMobile(String mobile) throws Exception;

    /**
     * 提交审批
     * @param userId
     * @param formData
     * @return
     */
    JSONObject submitApproval(String userId, Map<String, Object> formData);
}
