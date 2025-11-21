package com.ruoyi.feishu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuNewApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class FeishuNewApprovalServiceImpl implements FeishuNewApprovalService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 订阅审批定义（Approval Code）
     * @param approvalCode 审批模板ID（飞书后台获取）
     */
    public AjaxResult subscribeApproval() {
        String approvalCode = feishuConfig.getApprovalCode();
        // 1. 获取token
        String token = getTenantAccessToken();
        if (StringUtils.isEmpty(token)) {
            return AjaxResult.error("获取飞书token失败");
        }

        // 2. 设置请求头和URL
        String url = "https://open.feishu.cn/open-apis/approval/v4/approvals/" + approvalCode + "/subscribe";

        // 3. 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 4. 发送请求（空body用HttpEntity包装）
        HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);

        // 5. 处理响应
        String responseBody = responseEntity.getBody();
        if (responseBody.contains("\"code\":0")) {
            log.info("审批订阅成功 | approvalCode: {}", approvalCode);
            return AjaxResult.success("订阅成功");
        } else {
            log.error("审批订阅失败 | approvalCode: {}, response: {}", approvalCode, responseBody);
            return AjaxResult.error("订阅失败: " + responseBody);
        }
    }

    /**
     * 取消订阅审批定义
     */
    public AjaxResult unsubscribeApproval(String approvalCode) {
        String token = getTenantAccessToken();
        if (StringUtils.isEmpty(token)) {
            return AjaxResult.error("获取飞书token失败");
        }

        String url = "https://open.feishu.cn/open-apis/approval/v4/approvals/" + approvalCode + "/unsubscribe";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);

        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() &&
                    responseEntity.getBody().contains("\"code\":0")) {
                log.info("取消订阅成功 | approvalCode: {}", approvalCode);
                return AjaxResult.success("取消订阅成功");
            } else {
                log.error("取消订阅失败 | approvalCode: {}, response: {}", approvalCode, responseEntity.getBody());
                return AjaxResult.error("取消订阅失败: " + responseEntity.getBody());
            }
        } catch (Exception e) {
            log.error("取消订阅请求异常 | approvalCode: {}", approvalCode, e);
            return AjaxResult.error("取消订阅请求异常: " + e.getMessage());
        }
    }

    @Override
    public AjaxResult subscribeXxApproval() {
        String approvalCode = feishuConfig.getApprovalCodeNewCB();
        // 1. 获取token
        String token = getTenantAccessToken();
        if (StringUtils.isEmpty(token)) {
            return AjaxResult.error("获取飞书token失败");
        }

        // 2. 设置请求头和URL
        String url = "https://open.feishu.cn/open-apis/approval/v4/approvals/" + approvalCode + "/subscribe";

        // 3. 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 4. 发送请求（空body用HttpEntity包装）
        HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);

        // 5. 处理响应
        String responseBody = responseEntity.getBody();
        if (responseBody.contains("\"code\":0")) {
            log.info("审批订阅成功 | approvalCode: {}", approvalCode);
            return AjaxResult.success("订阅成功");
        } else {
            log.error("审批订阅失败 | approvalCode: {}, response: {}", approvalCode, responseBody);
            return AjaxResult.error("订阅失败: " + responseBody);
        }
    }

    @Override
    public AjaxResult unXxsubscribeApproval() {
        String token = getTenantAccessToken();
        String approvalCodeXX = feishuConfig.getApprovalCodeXX();
        if (StringUtils.isEmpty(token)) {
            return AjaxResult.error("获取飞书token失败");
        }

        String url = "https://open.feishu.cn/open-apis/approval/v4/approvals/" + approvalCodeXX + "/unsubscribe";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);

        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (responseEntity.getStatusCode().is2xxSuccessful() &&
                    responseEntity.getBody().contains("\"code\":0")) {
                log.info("取消订阅成功 | approvalCode: {}", approvalCodeXX);
                return AjaxResult.success("取消订阅成功");
            } else {
                log.error("取消订阅失败 | approvalCode: {}, response: {}", approvalCodeXX, responseEntity.getBody());
                return AjaxResult.error("取消订阅失败: " + responseEntity.getBody());
            }
        } catch (Exception e) {
            log.error("取消订阅请求异常 | approvalCode: {}", approvalCodeXX, e);
            return AjaxResult.error("取消订阅请求异常: " + e.getMessage());
        }
    }

    /**
     * 获取tenant_access_token（企业自建应用）
     */
    private String getTenantAccessToken() {
        String appId = feishuConfig.getAppId();
        String appSecret = feishuConfig.getAppSecret();
        String url = "https://open.feishu.cn/open-apis/auth/v3/tenant_access_token/internal";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("app_id", appId);
        body.put("app_secret", appSecret);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                JSONObject json = JSON.parseObject(responseEntity.getBody());
                if (json.getInteger("code") == 0) {
                    return json.getString("tenant_access_token");
                }
            }
            log.error("获取tenant_access_token失败: {}", responseEntity.getBody());
            return null;
        } catch (Exception e) {
            log.error("获取tenant_access_token请求异常", e);
            return null;
        }
    }
}
