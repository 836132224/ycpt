package com.ruoyi.approval.flow.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.approval.flow.service.ApprovalService;
import com.ruoyi.approval.flow.service.FeishuOauthService;
import com.ruoyi.common.config.FeishuConf;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class ApprovalServiceImpl implements ApprovalService {
    @Autowired
    private FeishuConf feishuConfig;
    @Autowired
    private FeishuOauthService feishuAuthService;
    @Autowired
    private RestTemplate restTemplate;

    public String submitApproval(String userId, String formData) {
        String url = feishuConfig.getApprovalUrl();
        String token = feishuAuthService.getTenantAccessToken();

        String requestBody = String.format(
                "{\"approval_code\":\"%s\",\"user_id\":\"%s\",\"form\":%s}",
                feishuConfig.getApprovalCode(), userId, formData
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + token);
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            JsonNode root = new ObjectMapper().readTree(response.getBody());
            return root.path("instance_code").asText(); // 返回审批实例ID
        } catch (Exception e) {
            log.error("提交审批失败: {}", e.getMessage());
            throw new RuntimeException("审批提交失败");
        }
    }
}
