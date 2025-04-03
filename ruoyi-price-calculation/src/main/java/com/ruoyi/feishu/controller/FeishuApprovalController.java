package com.ruoyi.feishu.controller;

import com.google.gson.JsonParser;
import com.lark.oapi.Client;
import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReq;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReqBody;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserResp;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static com.ruoyi.common.utils.SecurityUtils.getLoginUser;

@RestController
@RequestMapping("/approval")
@Slf4j
public class FeishuApprovalController {


    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @PostMapping("/submit")
    public AjaxResult submitApproval(@RequestBody Map<String, Object> params) {
        try {
            // 获取当前用户手机号
//            String mobile = getLoginUser().getUser().getPhonenumber();
            String mobile = "+8615129805438";
            String userId = feishuApprovalService.getUserIdByMobile(mobile);
            if (userId == null) {
                return AjaxResult.error("未找到对应的飞书用户");
            }

            // 提交审批
            Map<String, Object> formData = (Map<String, Object>) params.get("formData");
            feishuApprovalService.submitApproval(userId, formData);

            return AjaxResult.success("审批提交成功");
        } catch (Exception e) {
            log.error("提交审批失败", e);
            return AjaxResult.error("提交审批失败: " + e.getMessage());
        }
    }
}
