package com.ruoyi.approval.flow.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

@Service
@Slf4j
public class FeishuOauthServiceImpl implements FeishuOauthService {

    @Autowired
    private FeishuConf feishuConfig;
    @Autowired
    private RestTemplate restTemplate;

    @Override
    public String getTenantAccessToken() {
        String url = feishuConfig.getTokenUrl();
        String requestBody = String.format("{\"app_id\":\"%s\",\"app_secret\":\"%s\"}",
                feishuConfig.getAppId(), feishuConfig.getAppSecret());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            JsonNode root = new ObjectMapper().readTree(response.getBody());
            return root.path("tenant_access_token").asText();
        } catch (Exception e) {
            log.error("获取飞书Token失败: {}", e.getMessage());
            throw new RuntimeException("飞书认证失败");
        }
    }
}
