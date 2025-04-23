package com.ruoyi.feishu.controller;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SequenceGenerator;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.domain.UserBasicInfo;
import com.ruoyi.feishu.dto.FeishuCallbackData;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.feishu.service.FeishuAuthService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import com.ruoyi.system.service.ISysUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.util.*;

import static com.ruoyi.common.utils.SecurityUtils.getLoginUser;


@RestController
@RequestMapping("/approval")
@Slf4j
public class FeishuApprovalController {

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;

    @Autowired
    private ISysUserService sysUserService;

    @Autowired
    private FeishuConfig feishuConfig;


    @PostMapping("/synApprovalStatus")
    public AjaxResult synApprovalStatus(@RequestBody String requestBody) {
        System.out.println("回调数据：" + requestBody);
        // 处理解析飞书回调数据
        try {
            FeishuCallbackData callbackData = parseCallbackData(requestBody);
            String status = callbackData.getStatus();
            int approvalStatus;
            String approvalResult = "未发起";
            if (status.equals("PENDING")) {
                approvalStatus = 2;
                approvalResult = "进行中";
            } else if (status.equals("APPROVED")) {
                approvalStatus = 3;
                approvalResult = "已结束";
            } else if (status.equals("REJECTED")) {
                approvalStatus = 4;
                approvalResult = "已结束";
            } else if (status.equals("CANCELED")) {
                approvalStatus = 1;
                approvalResult = "已结束";
            } else if (status.equals("DELETED")) {
                approvalStatus = 5;
                approvalResult = "已结束";
            } else {
                approvalStatus = 0;
                approvalResult = "未发起";
            }
            PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
            priceMechanismFillingMain.setMechanismStatus(approvalStatus);
            priceMechanismFillingMain.setApprovalResult(approvalResult);
            priceMechanismFillingMain.setApprovalProcessId(callbackData.getApprovalId());
            // 更新审批状态
            updateApprovalStatus(priceMechanismFillingMain);
            return AjaxResult.success("审批状态更新成功");
        } catch (Exception e) {
            e.printStackTrace();
            return AjaxResult.error("审批状态更新异常");
        }
    }

    private FeishuCallbackData parseCallbackData(String requestBody) {
        // 使用Jackson或其他JSON库解析回调数据
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(requestBody, FeishuCallbackData.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to parse callback data", e);
        }
    }

    private void updateApprovalStatus(PriceMechanismFillingMain priceMechanismFillingMain) {
        priceMechanismFillingMainService.updateApprovalStatus(priceMechanismFillingMain);
    }


    @GetMapping("/getApprovalStatus")
    public AjaxResult getApprovalStatus(@RequestParam String instanceId) {
        JSONObject jsonObject = feishuApprovalService.getApprovalStatus(instanceId);
        AjaxResult ajaxResult = AjaxResult.success();
        ajaxResult.put("code", jsonObject.getIntValue("code"));
        ajaxResult.put("msg", jsonObject.getString("msg"));
        ajaxResult.put("data", jsonObject.getJSONObject("data"));
        return ajaxResult;
    }

    /**
     * 原始业务系统链接
     */
    @PostMapping("/submit")
    public AjaxResult submitApproval(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
        try {
            // 获取当前用户手机号
            Long userId = SecurityUtils.getUserId();
            // 用户的userId（飞书系统用户唯一标识）
            SysUser sysUser = sysUserService.selectUserById(userId);
            String feishuUserId = sysUser.getFeishuGlobalUserid();
            if (feishuUserId == null) {
                return AjaxResult.error("未找到对应的飞书用户");
            }

            // 获取机制类型（0-达播，1-自播）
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
            if ("日常".equals(promotionLevelName)) {
                value = "m96r5b9w-x1peuboe3c-0";
            } else if ("A级".equals(promotionLevelName)) {
                value = "m96r5b9w-wh8xlentpzj-0";
            } else if ("S级".equals(promotionLevelName)) {
                value = "m96r5b9w-22mwat10bik-0";
            } else if ("618".equals(promotionLevelName)) {
                value = "m96r5ba4-11wzgt0nrt1p-1";
            } else if ("双11".equals(promotionLevelName)) {
                value = "m96r5ba4-bgoqyc0b95t-3";
            }
            level.put("id", "widget17440110457160001");
            level.put("name", "大促等级");
            level.put("type", "radioV2");
            level.put("value", value);
            formData.add(level);

            JSONObject brand = new JSONObject();
            String brandDictionaryName = priceMechanismFillingRequestDto.getBrandDictionaryName();
            if ("可复美".equals(brandDictionaryName)) {
                value = "$i18n-m96qrc2j-0lvlvyv4h1em-20";
            } else if ("可丽金".equals(brandDictionaryName)) {
                value = "m96r7plg-usdh3zq0mm-1";
            } else if ("可预".equals(brandDictionaryName)) {
                value = "m96r7plg-wwypuxbw9up-3";
            } else if ("欣苷".equals(brandDictionaryName)) {
                value = "m96r7plg-4422xw510fp-5";
            } else if ("参苷".equals(brandDictionaryName)) {
                value = "m96r7plg-zngum8myfr-7";
            } else if ("可痕".equals(brandDictionaryName)) {
                value = "m96r7plg-ywuww81e2ba-9";
            } else {
                value = "m96r7plg-sihcskbth7d-11";
            }
            brand.put("id", "widget17440111127320001");
            brand.put("name", "品牌");
            brand.put("type", "radioV2");
            brand.put("value", value);
            formData.add(brand);

            // 保存或更新数据
            String id = priceMechanismFillingRequestDto.getId();
            PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
            if (Objects.isNull(id)) {
                // 新增数据
                priceMechanismFillingMain.setId(SequenceGenerator.getNextSequenceId());
                Long deptId = SecurityUtils.getDeptId();
                priceMechanismFillingMain.setUserId(userId);
                priceMechanismFillingMain.setDeptId(deptId);
                priceMechanismFillingMain.setMechanismStatus(0);

                List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
                if (priceMechanismFillingMains.size() >= 3) {
                    return AjaxResult.error("您的填报暂存数量已经达到三次,请提交审批通过后重新填报");
                }
                BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
                PriceMechanismFillingMain result = priceMechanismFillingMainService.insertPriceMechanism(priceMechanismFillingRequestDto);
                if (result == null) {
                    return AjaxResult.error("数据保存失败");
                }
                priceMechanismFillingRequestDto.setId(result.getId());
            } else {
                // 更新数据
                priceMechanismFillingMain.setId(id);
                BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
                int updateResult = priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain);
                if (updateResult <= 0) {
                    return AjaxResult.error("数据更新失败");
                }
            }

            // 生成授权链接
            String mechanismId = priceMechanismFillingRequestDto.getId();
            String activeType = priceMechanismFillingRequestDto.getMechanismType().toString();

            JSONObject detail = new JSONObject();
            detail.put("id", "widget17440112427880001");
            detail.put("name", "审批详情");
            detail.put("type", "input");
            String url = "http://internalai1.xajuzi.com/priceCalculation/watchView?mechanismId="+mechanismId+"&activeType="+activeType;
            log.info("飞书回调url{}", url);
            detail.put("value", url);
            formData.add(detail);

            JSONObject number = new JSONObject();
            number.put("id", "widget17450325535020001");
            number.put("name", "测算机制流水号");
            number.put("type", "input");
            number.put("value", priceMechanismFillingRequestDto.getId());
            formData.add(number);
            String form = JSONArray.toJSONString(formData);

            // 提交审批
            JSONObject jsonObject = feishuApprovalService.submitApproval(feishuUserId, form);
            log.info("飞书审批提交结果：{}", jsonObject);
            JSONObject data = jsonObject.getJSONObject("data");
            String approvalCode = data.getString("instance_code");

            priceMechanismFillingRequestDto.setApprovalProcessId(approvalCode);
            int i = feishuApprovalService.syncApprovalStatus(approvalCode);
            BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
            BigDecimal commissionRate = priceMechanismFillingMain.getCommissionRate();
            if (commissionRate != null) {
                BigDecimal commissionRateDecimal = commissionRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                priceMechanismFillingMain.setCommissionRate(commissionRateDecimal);
            }
            String approvalResult = "进行中";
            if (i == 2) {
                approvalResult = "进行中";
            } else if (i == 3) {
                approvalResult = "已结束";
            } else if (i == 4) {
                approvalResult = "已结束";
            } else if (i == 1) {
                approvalResult = "已结束";
            } else if (i == 5) {
                approvalResult = "已结束";
            } else {
                approvalResult = "未发起";
            }
            priceMechanismFillingMain.setApprovalResult(approvalResult);
            priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain);
            return AjaxResult.success("提交成功，请前往飞书审批流程查看详情", url);
        } catch (Exception e) {
            log.error("提交审批失败", e);
            return AjaxResult.error("提交审批失败: " + e.getMessage());
        }
    }

//    /**
//     * 构建审批回调链接
//     * @param priceMechanismFillingRequestDto
//     * @return
//     */
//    @PostMapping("/submit")
//    public AjaxResult submitApproval(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) {
//        try {
//            // 获取当前用户手机号
//            Long userId = SecurityUtils.getUserId();
//            // 用户的userId（飞书系统用户唯一标识）
//            SysUser sysUser = sysUserService.selectUserById(userId);
//            String feishuUserId = sysUser.getFeishuGlobalUserid();
//            if (feishuUserId == null) {
//                return AjaxResult.error("未找到对应的飞书用户");
//            }
//
//            // 获取机制类型（0-达播，1-自播）
//            Integer mechanismType = priceMechanismFillingRequestDto.getMechanismType();
//            String value = "";
//            if (mechanismType == 0) {
//                value = "m96r3n6u-o290jw4145-0";
//            } else {
//                value = "m96r3n6u-y91kssb98jg-0";
//            }
//            JSONArray formData = new JSONArray();
//
//            JSONObject typeObject = new JSONObject();
//            typeObject.put("id", "widget17440109678450001");
//            typeObject.put("name", "线上类型");
//            typeObject.put("type", "radioV2");
//            typeObject.put("value", value);
//            formData.add(typeObject);
//
//            JSONObject level = new JSONObject();
//            String promotionLevelName = priceMechanismFillingRequestDto.getPromotionLevelName();
//            if ("日常".equals(promotionLevelName)) {
//                value = "m96r5b9w-x1peuboe3c-0";
//            } else if ("A级".equals(promotionLevelName)) {
//                value = "m96r5b9w-wh8xlentpzj-0";
//            } else if ("S级".equals(promotionLevelName)) {
//                value = "m96r5b9w-22mwat10bik-0";
//            } else if ("618".equals(promotionLevelName)) {
//                value = "m96r5ba4-11wzgt0nrt1p-1";
//            } else if ("双11".equals(promotionLevelName)) {
//                value = "m96r5ba4-bgoqyc0b95t-3";
//            }
//            level.put("id", "widget17440110457160001");
//            level.put("name", "大促等级");
//            level.put("type", "radioV2");
//            level.put("value", value);
//            formData.add(level);
//
//            JSONObject brand = new JSONObject();
//            String brandDictionaryName = priceMechanismFillingRequestDto.getBrandDictionaryName();
//            if ("可复美".equals(brandDictionaryName)) {
//                value = "$i18n-m96qrc2j-0lvlvyv4h1em-20";
//            } else if ("可丽金".equals(brandDictionaryName)) {
//                value = "m96r7plg-usdh3zq0mm-1";
//            } else if ("可预".equals(brandDictionaryName)) {
//                value = "m96r7plg-wwypuxbw9up-3";
//            } else if ("欣苷".equals(brandDictionaryName)) {
//                value = "m96r7plg-4422xw510fp-5";
//            } else if ("参苷".equals(brandDictionaryName)) {
//                value = "m96r7plg-zngum8myfr-7";
//            } else if ("可痕".equals(brandDictionaryName)) {
//                value = "m96r7plg-ywuww81e2ba-9";
//            } else {
//                value = "m96r7plg-sihcskbth7d-11";
//            }
//            brand.put("id", "widget17440111127320001");
//            brand.put("name", "品牌");
//            brand.put("type", "radioV2");
//            brand.put("value", value);
//            formData.add(brand);
//
//            // 保存或更新数据
//            String id = priceMechanismFillingRequestDto.getId();
//            PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
//            if (Objects.isNull(id)) {
//                // 新增数据
//                priceMechanismFillingMain.setId(SequenceGenerator.getNextSequenceId());
//                Long deptId = SecurityUtils.getDeptId();
//                priceMechanismFillingMain.setUserId(userId);
//                priceMechanismFillingMain.setDeptId(deptId);
//                priceMechanismFillingMain.setMechanismStatus(0);
//
//                List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
//                if (priceMechanismFillingMains.size() >= 3) {
//                    return AjaxResult.error("您的填报暂存数量已经达到三次,请提交审批通过后重新填报");
//                }
//                BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
//                PriceMechanismFillingMain result = priceMechanismFillingMainService.insertPriceMechanism(priceMechanismFillingRequestDto);
//                if (result == null) {
//                    return AjaxResult.error("数据保存失败");
//                }
//                priceMechanismFillingRequestDto.setId(result.getId());
//            } else {
//                // 更新数据
//                priceMechanismFillingMain.setId(id);
//                BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
//                int updateResult = priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain);
//                if (updateResult <= 0) {
//                    return AjaxResult.error("数据更新失败");
//                }
//            }
//
//            // 生成授权链接
//            String mechanismId = priceMechanismFillingRequestDto.getId();
//            String activeType = priceMechanismFillingRequestDto.getMechanismType().toString();
//            String originalUrl = "http://internalai1.xajuzi.com/priceCalculation/watchView?mechanismId="+mechanismId+"&activeType="+activeType;
//
//            // 生成飞书免登链接（包裹原始链接）
//            String redirectUri = URLEncoder.encode(originalUrl, "UTF-8");
//            String authUrl = "https://open.feishu.cn/open-apis/authen/v1/index?" +
//                    "redirect_uri=" + redirectUri +
//                    "&app_id=" + feishuConfig.getAppId() + // 从配置获取飞书应用ID
//                    "&state=" + mechanismId; // 可选参数，可用于安全验证
//
//            JSONObject detail = new JSONObject();
//            detail.put("id", "widget17440112427880001");
//            detail.put("name", "审批详情");
//            detail.put("type", "input");
//            log.info("飞书回调url{}", authUrl);
//            detail.put("value", authUrl); // 这里放入的是飞书免登链接
//            formData.add(detail);
//
//            JSONObject number = new JSONObject();
//            number.put("id", "widget17450325535020001");
//            number.put("name", "测算机制流水号");
//            number.put("type", "input");
//            number.put("value", priceMechanismFillingRequestDto.getId());
//            formData.add(number);
//            String form = JSONArray.toJSONString(formData);
//
//            // 提交审批
//            JSONObject jsonObject = feishuApprovalService.submitApproval(feishuUserId, form);
//            log.info("飞书审批提交结果：{}", jsonObject);
//            JSONObject data = jsonObject.getJSONObject("data");
//            String approvalCode = data.getString("instance_code");
//
//            priceMechanismFillingRequestDto.setApprovalProcessId(approvalCode);
//            int i = feishuApprovalService.syncApprovalStatus(approvalCode);
//            BeanUtils.copyProperties(priceMechanismFillingRequestDto, priceMechanismFillingMain);
//            BigDecimal commissionRate = priceMechanismFillingMain.getCommissionRate();
//            if (commissionRate != null) {
//                BigDecimal commissionRateDecimal = commissionRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
//                priceMechanismFillingMain.setCommissionRate(commissionRateDecimal);
//            }
//            String approvalResult = "进行中";
//            if (i == 2) {
//                approvalResult = "进行中";
//            } else if (i == 3) {
//                approvalResult = "已结束";
//            } else if (i == 4) {
//                approvalResult = "已结束";
//            } else if (i == 1) {
//                approvalResult = "已结束";
//            } else if (i == 5) {
//                approvalResult = "已结束";
//            } else {
//                approvalResult = "未发起";
//            }
//            priceMechanismFillingMain.setApprovalResult(approvalResult);
//            priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain);
//            return AjaxResult.success("提交成功，请前往飞书审批流程查看详情", authUrl);
//        } catch (Exception e) {
//            log.error("提交审批失败", e);
//            return AjaxResult.error("提交审批失败: " + e.getMessage());
//        }
//    }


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



    /**
     * 生成飞书授权链接
     *
     * @param mechanismId 机制ID
     * @param activeType  活动类型
     * @return 生成的授权链接
     */
    public String generateAuthorizationUrl(String mechanismId, String activeType) throws UnsupportedEncodingException {
        try {
            String appId = feishuConfig.getAppId();
            String redirectUri = feishuConfig.getApprovalDetail();
            // 对 redirectUri 进行 URL 编码
            String encodedRedirectUri = URLEncoder.encode(redirectUri, "UTF-8");

            // 构建包含额外参数的 redirectUri
            StringBuilder fullRedirectUri = new StringBuilder(encodedRedirectUri);
            if (!fullRedirectUri.toString().contains("?")) {
                fullRedirectUri.append("?");
            } else {
                fullRedirectUri.append("&");
            }
            fullRedirectUri.append("mechanismId=").append(URLEncoder.encode(mechanismId, "UTF-8"));
            fullRedirectUri.append("&").append("activeType=").append(URLEncoder.encode(activeType, "UTF-8"));

            // 构建最终的授权链接
            String authorizationUrl = String.format("https://open.feishu.cn/open-apis/authen/v1/authorize?app_id=%s&redirect_uri=%s",
                    appId, fullRedirectUri.toString());

            return authorizationUrl;
        } catch (UnsupportedEncodingException e) {
            log.error("生成授权链接失败", e);
            return null;
        }
    }


    /**
     * 飞书回调接口
     */
    @GetMapping("/detail")
    public void callback(HttpServletResponse response) throws IOException {
        String redirectUrl = feishuConfig.getApprovalDetail();
        log.info("重定向URL", redirectUrl);
        String redirectUri = URLEncoder.encode(redirectUrl, "UTF-8");
        log.info("重定向URI", redirectUri);
        String appId = feishuConfig.getAppId();

        String url = String.format("https://open.feishu.cn/open-apis/authen/v1/index?" +
                "app_id=%s&redirect_uri=%s&state=ruoyi_sso", appId, redirectUri);
        log.info("详细url", url);
        response.sendRedirect(url);
    }


}
