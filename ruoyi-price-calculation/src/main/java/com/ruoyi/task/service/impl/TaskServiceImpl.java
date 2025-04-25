package com.ruoyi.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.mapper.PriceGrossMarginRuleMapper;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.task.mapper.TaskMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@EnableAsync
public class TaskServiceImpl {
    @Autowired
    private TaskMapper taskMapper;

    @Autowired
    private PriceGrossMarginRuleMapper priceGrossMarginRuleMapper;

    @Autowired
    private ISysDictDataService sysDictDataService;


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


    @Async
    public void importPriceGrossMarginRule(){
        try {
            // 获取需要插入的数据
            List<PriceGrossMarginRule> maps = priceGrossMarginRuleMapper.selectPriceGrossMarginRuleTemp1();
            // 如果数据为空，直接返回
            if (maps.isEmpty()) {
                log.info("No data to import for PriceGrossMarginRule.");
                return;
            }

            // maps中筛选出来brand_dictionary_type为空的数据，并且按照brand_dictionary_name去重
            List<PriceGrossMarginRule> filteredAndDistinctMaps = maps.stream()
                    .filter(rule -> StringUtils.isBlank(rule.getBrandDictionaryType()))
                    .collect(Collectors.collectingAndThen(
                            Collectors.toMap(
                                    PriceGrossMarginRule::getBrandDictionaryName,
                                    rule -> rule,
                                    (existing, replacement) -> existing
                            ),
                            map -> new ArrayList<>(map.values())
            ));
            //循环插入数据品牌字典数据
            for (PriceGrossMarginRule priceGrossMarginRule : filteredAndDistinctMaps){
                SysDictData sysDictData = new SysDictData();
                sysDictData.setDictLabel(priceGrossMarginRule.getBrandDictionaryName());
                sysDictData.setDictType("brand_choice");
                sysDictData.setListClass("default");
                sysDictData.setIsDefault("N");
                sysDictData.setStatus("0");
                sysDictData.setCreateBy("admin");
                sysDictDataService.insertDictDataAutoID(sysDictData);
            }
            if (!filteredAndDistinctMaps.isEmpty()) {
                maps = priceGrossMarginRuleMapper.selectPriceGrossMarginRuleTemp1();
            }

            // 批量生成 ID
            for (PriceGrossMarginRule priceGrossMarginRule : maps) {
                priceGrossMarginRule.setId(IdUtil.getSnowflakeNextId());
            }

            // 批量插入数据
            priceGrossMarginRuleMapper.insertPriceGrossMarginRuleBatch(maps);
            log.info("Successfully imported {} PriceGrossMarginRule records.", maps.size());
        } catch (Exception e) {
            log.error("Failed to import PriceGrossMarginRule records", e);
        }

    }


    /**
     * 自动同步二手控价信息
     */
    @Async
    public void importPriceControlRule(){
        try {
            // 获取需要插入的二手价数据
            List<PriceControlRule> maps = taskMapper.selectPriceControlRuleTemp1();

            // 如果数据为空，直接返回
            if (maps.isEmpty()) {
                log.info("No data to import for PriceGrossMarginRule.");
                return;
            }
            // 批量生成 ID
            for (PriceControlRule priceControlRule : maps) {
                priceControlRule.setId(IdUtil.getSnowflakeNextId());
                priceControlRule.setDelFlag(0L);
                priceControlRule.setDef1("");
                priceControlRule.setDef2("");
                priceControlRule.setDef3("");
                priceControlRule.setDef4("");
                priceControlRule.setDef5("");
            }
            // 批量插入数据
            taskMapper.insertPriceControlRuleBatch(maps);
            log.info("Successfully imported {} PriceGrossMarginRule records.", maps.size());
        } catch (Exception e) {
            log.error("Failed to import PriceGrossMarginRule records", e);
        }

    }



}
