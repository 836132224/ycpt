package com.ruoyi.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.mapper.PriceGrossMarginRuleMapper;
import com.ruoyi.task.mapper.TaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class TaskServiceImpl {
    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private PriceGrossMarginRuleMapper priceGrossMarginRuleMapper;

    /**
     * 更新飞书用户ID
     * @return
     */
    public void updateUserFeiShuId() throws InterruptedException {
        // 获取需要更新的用户数据
        List<Map<String, Object>> userHasNotFeishuUserIdList = taskMapper.getUserHasNotFeishuUserIdList();
        for (Map<String, Object> user : userHasNotFeishuUserIdList) {
            getFeishuUserIdOfGlobalUserId(user);
        }
    }

    /**
     *
     * 根据全局用户ID获取飞书用户ID
     *
     */
    public void getFeishuUserIdOfGlobalUserId(Map<String,Object> user) throws InterruptedException {
        //获取token
        String appId = "cli_a76b450c2fe3100c";
        String accessToken = taskMapper.getAccessToken(appId);
        String url = "https://open.feishu.cn/open-apis/contact/v3/users/batch";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization","Bearer " + accessToken);
        Map<String, Object> params = new HashMap<>();
        params.put("user_id_type", "user_id");
        params.put("user_ids",  user.get("feishu_global_userid").toString());

        // 将参数添加到URL中
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(url);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            builder.queryParam(entry.getKey(), entry.getValue());
        }

        String finalUrl = builder.toUriString();

        HttpEntity<String> request = new HttpEntity<>(headers);
        RestTemplate restTemplate = new RestTemplate();

        // 发送GET请求
        ResponseEntity<String> response = restTemplate.exchange(finalUrl, HttpMethod.GET, request, String.class);
        // 处理响应
        if (response.getStatusCode().is2xxSuccessful()) {
            String responseBody = response.getBody();
            JSONObject jsonObject = JSON.parseObject(responseBody);
            JSONObject jsonObject1 = jsonObject.getJSONObject("data").getJSONArray("items").getJSONObject(0);
            //获取openId和unionId
            user.put("feishu_user_id",jsonObject1.getString("open_id"));
            user.put("feishu_union_id",jsonObject1.getString("union_id"));
            taskMapper.updateUserFeiShuId(user);
            Thread.sleep(100);
        } else {
            log.error("请求失败，状态码：" + response.getStatusCodeValue());
        }

    }


    public void importPriceGrossMarginRule(){
        //获取需要插入的数据
        List<PriceGrossMarginRule> maps = priceGrossMarginRuleMapper.selectPriceGrossMarginRuleTemp1();
        for (PriceGrossMarginRule priceGrossMarginRule : maps) {
            priceGrossMarginRule.setId(IdUtil.getSnowflakeNextId());
        }
        priceGrossMarginRuleMapper.insertPriceGrossMarginRuleBatch(maps);

    }

}
