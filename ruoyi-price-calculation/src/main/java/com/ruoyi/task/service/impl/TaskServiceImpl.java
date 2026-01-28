package com.ruoyi.task.service.impl;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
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
                // priceControlRule.setDef1("");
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




    @Async
    public void sendMessage() throws InterruptedException {
        String msg = "新版 “业财平台-价格管理系统” 上线及意见征集通知\n" +
                "各位同事：\n" +
                "        “业财平台-价格管理系统” 新版将于2025年5月7日正式上线。为确保系统顺利过渡并帮助大家快速熟悉新功能，现将相关安排通知如下:\n" +
                "\n" +
                "\uD83D\uDD39 新旧系统过渡安排\n" +
                "        自2025年5月7日起，老系统的新增机制功能将关闭，所有新发起的机制流程需在新系统中进行操作。请提前做好相应准备和调整。\n" +
                "\n" +
                "\uD83D\uDD39 新系统升级亮点\n" +
                "        ✅ 新增二手价测算功能\n" +
                "        ✅ 支持多项优惠活动同时配置，系统自动判别最优活动。\n" +
                "        ✅ 机制录入页面自动带出历史记录，便于快速填写。\n" +
                "        ✅ 机制添加支持 “产品形态分类”，便于管理与归类。\n" +
                "\n" +
                "\uD83D\uDD39 使用准备\n" +
                "        操作手册：https://h2rh5a414y.feishu.cn/docx/DYFZd6lJ9opeIwxgEJyc3N30nxE\n" +
                "\n" +
                "\uD83D\uDD39 反馈与支持\n" +
                "        问题建议填写：https://h2rh5a414y.feishu.cn/base/I7IRbpC3OaGTymsWdQlcVfinnJb?table=tblmlfKseFAIjlLS&view=vewK2ruDnL";

        //String accessToken = "t-g10456h0FAITYYR7WRTN7QHHW5D22JCAZWD65CM5";

        String accessToken = taskMapper.selectToken();
        List<String> strings = taskMapper.selectUserList();

        for (String s : strings){
            TextMessage message = new TextMessage(s,msg);
            // 发送消息的URL
            String url =  "https://open.feishu.cn/open-apis/message/v4/send/";
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + accessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");

            JSONObject requestBody = new JSONObject();
            requestBody.put("user_id", message.getReceive_id());
            requestBody.put("msg_type", message.getMsg_type().getType());
            requestBody.put("content", message.getContent());

            String response = HttpUtils.sendPost(url, requestBody.toJSONString(), headers);
            JSONObject responseJson = JSON.parseObject(response);
            if (responseJson.getIntValue("code") == 0) {
                System.out.println("消息发送成功");
            } else {
                System.out.println("消息发送失败: " + responseJson.getString("msg"));
            }
            Thread.sleep(1000);
        }
    }

}
