package com.ruoyi.feishu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FeishuApprovalServiceImpl implements FeishuApprovalService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Override
    public String getApprovalDetailUrl(String approvalId) {
        String accessToken = getAccessToken();
        if (accessToken == null) {
            return null;
        }

        String url = "https://open.feishu.cn/open-apis/approval/v4/instances/" + approvalId;
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + accessToken);

        String response = HttpUtils.sendGet(url, headers);
        if (response != null) {
            // 解析响应，获取审批详情URL
            // 假设响应中包含审批详情URL
            // 示例响应：
            // {"code": 0, "msg": "success", "data": {"approval_detail_url": "https://open.feishu.cn/open-apis/approval/v4/instances/your-instance-id"}}
            JSONObject jsonObject = JSON.parseObject(response);
            if (jsonObject.getIntValue("code") == 0) {
                JSONObject data = jsonObject.getJSONObject("data");
                String approvalDetailUrl = data.getString("approval_detail_url");
                return approvalDetailUrl;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    private String getAccessToken() {
        String url = "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal/";
        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");

        Map<String, String> params = new HashMap<>();
        params.put("app_id", feishuConfig.getAppId());
        params.put("app_secret", feishuConfig.getAppSecret());

        String response = HttpUtils.sendPost(url, headers, params);
        if (response != null) {
            // 解析响应，获取access_token
            // 示例响应：
            // {"code": 0, "msg": "success", "data": {"tenant_access_token": "your-access-token", "expire": 7200}}
            JSONObject jsonObject = JSON.parseObject(response);
            if (jsonObject.getIntValue("code") == 0) {
                JSONObject data = jsonObject.getJSONObject("data");
                String accessToken = data.getString("tenant_access_token");
                return accessToken;
            } else {
                return null;
            }
        } else {
            return null;
        }
    }
}
