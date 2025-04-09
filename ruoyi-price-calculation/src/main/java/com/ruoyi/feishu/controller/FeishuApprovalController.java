package com.ruoyi.feishu.controller;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

import static com.ruoyi.common.utils.SecurityUtils.getLoginUser;


@RestController
@RequestMapping("/approval")
@Slf4j
public class FeishuApprovalController {


    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @PostMapping("/submit")
    public AjaxResult submitApproval(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        try {
            // 获取当前用户手机号
            String mobile = getLoginUser().getUser().getPhonenumber();
//            String mobile = "+8615129805438";
            //用户的openId
            String userId = feishuApprovalService.getUserIdByMobile(mobile);
            if (userId == null) {
                return AjaxResult.error("未找到对应的飞书用户");
            }
            Integer mechanismType = priceMechanismFillingRequestDto.getMechanismType();

            String value = "";
            if (mechanismType == 0) {
                value = "m96r3n6u-o290jw4145-0";
            } else {
                value = "m96r3n6u-y91kssb98jg-0";
            }
            JSONArray formData = new JSONArray();
            JSONObject typeObject = new JSONObject();
            typeObject.put("id", "widget17440109678450001");
            typeObject.put("name", "线上类型");
            typeObject.put("type", "radioV2");
            typeObject.put("value", value);
            formData.add(typeObject);
            JSONObject level = new JSONObject();
            String promotionLevelName = priceMechanismFillingRequestDto.getPromotionLevelName();
            if (promotionLevelName.equals("日常")) {
                value = "m96r5b9w-x1peuboe3c-0";
            } else if (promotionLevelName.equals("A级")) {
                value = "m96r5b9w-wh8xlentpzj-0";
            } else if (promotionLevelName.equals("S级")) {
                value = "m96r5b9w-22mwat10bik-0";
            } else if (promotionLevelName.equals("618")) {
                value = "m96r5ba4-11wzgt0nrt1p-1";
            } else if (promotionLevelName.equals("双11")) {
                value = "m96r5ba4-bgoqyc0b95t-3";
            }
            level.put("id", "widget17440110457160001");
            level.put("name", "大促等级");
            level.put("type", "radioV2");
            level.put("value", value);
            formData.add(level);
            String brandDictionaryName = priceMechanismFillingRequestDto.getBrandDictionaryName();
            if (brandDictionaryName.equals("可复美")) {
                value = "$i18n-m96qrc2j-0lvlvyv4h1em-20";
            } else if (brandDictionaryName.equals("可丽金")) {
                value = "m96r7plg-usdh3zq0mm-1";
            } else if (brandDictionaryName.equals("可预")) {
                value = "m96r7plg-wwypuxbw9up-3";
            } else if (brandDictionaryName.equals("欣苷")) {
                value = "m96r7plg-4422xw510fp-5";
            } else if (brandDictionaryName.equals("参苷")) {
                value = "m96r7plg-zngum8myfr-7";
            } else if (brandDictionaryName.equals("可痕")) {
                value = "m96r7plg-ywuww81e2ba-9";
            } else {
                value = "m96r7plg-sihcskbth7d-11";
            }
            JSONObject brand = new JSONObject();
            brand.put("id", "widget17440111127320001");
            brand.put("name", "品牌");
            brand.put("type", "radioV2");
            brand.put("value", value);
            formData.add(brand);
            JSONObject detail = new JSONObject();
            detail.put("id", "widget17440112427880001");
            detail.put("name", "审批详情");
            detail.put("type", "input");
            detail.put("value", "测试审批");
            formData.add(detail);
            String form = JSONArray.toJSONString(formData);

            // 提交审批
            JSONObject jsonObject = feishuApprovalService.submitApproval(userId, form);

            return AjaxResult.success("审批提交成功,请前往飞书审批后台查看详情");
        } catch (Exception e) {
            log.error("提交审批失败", e);
            return AjaxResult.error("提交审批失败: " + e.getMessage());
        }
    }


    /**
     * 查看指定审批定义
     *
     * @return
     */
    @GetMapping("/getApprovalDefinition")
    public AjaxResult getApprovalDefinition() {
        try {
            // 获取审批定义
            String form = feishuApprovalService.getApprovalDefinition();
            return AjaxResult.success("测算审批表单", form);
        } catch (Exception e) {
            return AjaxResult.error("获取审批定义失败: " + e.getMessage());
        }
    }
}
