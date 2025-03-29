package com.ruoyi.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.config.FeishuConfig;
import com.ruoyi.domain.UserBasicInfo;
import com.ruoyi.service.FeishuAuthService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.sql.SQLOutput;
import java.util.HashMap;
import java.util.Map;

@Service
public class FeishuAuthServiceImpl implements FeishuAuthService {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 获取 Access Token
     *
     * @param code 飞书返回的授权码
     * @return Access Token
     */
    @Override
    public String getAccessToken(String code) {
        String url = feishuConfig.getAuthUrl();
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new HashMap<>();
        body.put("grant_type", "authorization_code");
        body.put("code", code);
        body.put("app_id", feishuConfig.getAppId());
        body.put("app_secret", feishuConfig.getAppSecret());

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);


        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = response.getBody();
            // 获取 data 对应的值，并将其转换为 Map
            if (responseBody.containsKey("data")) {
                Object dataObject = responseBody.get ("data");
                if (dataObject instanceof Map) {
                    Map<String, Object> dataMap = (Map<String, Object>) dataObject;
                    // 获取 access_token
                    String accessToken = (String) dataMap.get ("access_token");
                    System.out.println ("Access Token: " + accessToken);
                    return accessToken;
                } else {
                    throw new IllegalArgumentException ("Data is not a Map type");
                }
            }
        }
        return "error";
    }

    /**
     * 获取用户信息
     *
     * @param accessToken Access Token
     * @return 用户信息
     */
    @Override
    public Map<String, Object> getUserInfo(String accessToken, String openId) {
        String url = String.format("https://open.feishu.cn/open-apis/contact/v1/user/get?user_id_type=open_id&user_id=%s", openId);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + accessToken);

        Map<String, Object> response = restTemplate.getForObject(url, Map.class, headers);

        if (response != null && "0".equals(response.get("code").toString())) {
            return (Map<String, Object>) response.get("data");
        } else {
            throw new RuntimeException("Failed to get user info: " + response.get("msg"));
        }
    }


    /**
     * 获取用户基本信息
     *
     * @param accessToken AccessToken
     * @return 用户基本信息
     */
    @Override
    public UserBasicInfo getUserBasicInfo(String accessToken) {
        String url = "https://open.feishu.cn/open-apis/authen/v1/user_info";

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);

        HttpEntity<String> request = new HttpEntity<>(headers);
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = response.getBody();
            if (responseBody != null && "0".equals(responseBody.get("code").toString())) {

                JSONObject mapToJsonObject = new JSONObject(responseBody);
                JSONObject data = mapToJsonObject.getJSONObject("data");
                System.out.println(data.toString());
                UserBasicInfo userBasicInfo = jsonToEntity(data, UserBasicInfo.class);
                System.out.println(userBasicInfo);
                return userBasicInfo;

            } else {
                throw new RuntimeException("Failed to get user basic info: " + responseBody.get("msg"));
            }
        } else {
            throw new RuntimeException("Failed to get user basic info: " + response.getStatusCode());
        }
    }

    public static UserBasicInfo jsonToEntity(JSONObject jsonObject, Class<UserBasicInfo> clazz) {
        return JSON.parseObject(jsonObject.toString(), clazz);
    }


}
