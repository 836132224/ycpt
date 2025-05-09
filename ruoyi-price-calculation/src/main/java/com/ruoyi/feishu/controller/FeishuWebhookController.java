package com.ruoyi.feishu.controller;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.feishu.dto.ApprovalBotMessageDTO;
import com.ruoyi.feishu.dto.FeishuEvent;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.feishu.service.FeishuNewApprovalService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/web")
@Slf4j
public class FeishuWebhookController {

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private FeishuNewApprovalService feishuNewApprovalService;

    @PostMapping("/send-bot-message")
    public AjaxResult sendBotMessage(
            @RequestParam String approvalCode,
            @RequestParam String nodeId,
            @RequestParam String userId,
            @RequestParam String status) {

        ApprovalBotMessageDTO dto = new ApprovalBotMessageDTO();
        dto.setApprovalCode(approvalCode);
        dto.setNodeId(nodeId);
        dto.setUserId(userId);
        dto.setMsgType("text");

        JSONObject content = new JSONObject();
        content.put("text", "审批状态已更新为：" + status);
        dto.setContent(content);

        JSONObject response = feishuApprovalService.sendBotMessage(dto);
        return AjaxResult.success(response);
    }


    /**
     * 接收飞书事件推送
     */
    @PostMapping("/syn")
    @Anonymous
    public Object callbackApprovalStatus(@RequestBody FeishuEvent request) {
        try {
            log.info("飞书审批状态更新:{}", request);
            JSONObject response = new JSONObject();
            // 1. 处理URL验证（飞书首次订阅时会发送）
            if ("url_verification".equals(request.getType())) {
                response.put("challenge", request.getChallenge());  // 直接返回 challenge
                log.info("处理URL验证: challenge={}", request.getChallenge());
                return response;
            }

//            // 2. 处理审批事件
//            if ("approval_instance".equals(request.getHeader().getEvent_type())) {
                log.info("处理飞书审批事件");

                String instanceCode = request.getEvent().getInstance_code();
                String status = request.getEvent().getStatus();
                String userId = request.getEvent().getUser_id();

                log.info("审批单 {} 状态变更为 {}，操作人 {}", instanceCode, status, userId);

                int approvalStatus;
                String approvalResult = "未发起";

                switch (status) {
                    case "PENDING":
                        approvalStatus = 2;
                        approvalResult = "进行中";
                        break;
                    case "APPROVED":
                        approvalStatus = 3;
                        approvalResult = "已结束";
                        break;
                    case "REJECTED":
                        approvalStatus = 4;
                        approvalResult = "已结束";
                        break;
                    case "CANCELED":
                        approvalStatus = 1;
                        approvalResult = "已结束";
                        break;
                    case "DELETED":
                        approvalStatus = 5;
                        approvalResult = "已结束";
                        break;
                    default:
                        approvalStatus = 0;
                        approvalResult = "未发起";
                        break;
                }

                PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
                priceMechanismFillingMain.setMechanismStatus(approvalStatus);
                priceMechanismFillingMain.setApprovalResult(approvalResult);
                priceMechanismFillingMain.setApprovalProcessId(instanceCode);

                log.info("审批主体实体:{}", priceMechanismFillingMain);

                // 更新审批状态 审批状态  0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝
                priceMechanismFillingMainService.updateApprovalStatus(priceMechanismFillingMain);

                log.info("审批状态更新成功: approvalProcessId={}, mechanismStatus={}, approvalResult={}",
                        instanceCode, approvalStatus, approvalResult);
//            }

            // 3. 返回成功（HTTP 200）
            response.put("code", 0);
            response.put("msg", "success");
            return response;
        } catch (Exception e) {
            log.error("处理飞书审批事件时发生异常", e);
            JSONObject errorResponse = new JSONObject();
            errorResponse.put("code", -1);
            errorResponse.put("msg", "处理飞书审批事件时发生异常");
            return errorResponse;
        }
    }

    /**
     * 订阅审批
     */
    @PostMapping("/subscribe/{approvalCode}")
    public AjaxResult subscribe() {
        return feishuNewApprovalService.subscribeApproval();
    }

    /**
     * 取消订阅
     */
    @PostMapping("/unsubscribe/{approvalCode}")
    public AjaxResult unsubscribe(@PathVariable String approvalCode) {
        return feishuNewApprovalService.unsubscribeApproval(approvalCode);
    }
}