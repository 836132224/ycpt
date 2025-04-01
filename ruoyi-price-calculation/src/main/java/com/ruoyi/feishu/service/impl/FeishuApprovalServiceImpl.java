package com.ruoyi.feishu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class FeishuApprovalServiceImpl implements FeishuApprovalService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RestTemplate restTemplate;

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


    /**
     * 提交审批数据到飞书
     * @param priceMechanismFillingMain 审批数据
     * @return 审批实例ID
     */
    public String submitApprovalToFeishu(PriceMechanismFillingMain priceMechanismFillingMain) {
        String url = "https://open.feishu.cn/open-apis/approval/v4/instances";
        String accessToken = getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(Objects.requireNonNull(accessToken));

        String requestBody = "{\n" +
                "  \"user_id_type\": \"user_id\",\n" +
                "  \"approvers\": [\n" +
                "    {\n" +
                "      \"user_id\": \"user_id_1\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"form\": {\n" +
                "    \"fields\": " + priceMechanismFillingMain.getBrandDictionaryName() + "\n" +
                "  },\n" +
                "  \"process_code\": \"" + priceMechanismFillingMain.getDiscountMethodsName() + "\"\n" +
                "}";

        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        String response = restTemplate.postForObject(url, request, String.class);

        // 解析响应获取审批实例ID
        String approvalInstanceId = parseApprovalInstanceId(response);

        return approvalInstanceId;
    }

    private String parseApprovalInstanceId(String response) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            JsonNode rootNode = objectMapper.readTree(response);
            JsonNode dataNode = rootNode.path("data");
            JsonNode instanceCodeNode = dataNode.path("instance_code");
            if (instanceCodeNode.isTextual()) {
                return instanceCodeNode.asText();
            } else {
                throw new RuntimeException("Failed to parse approval instance ID from response: " + response);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse response: " + response, e);
        }
    }
}
