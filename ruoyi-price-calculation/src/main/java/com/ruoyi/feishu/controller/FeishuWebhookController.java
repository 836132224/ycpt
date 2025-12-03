package com.ruoyi.feishu.controller;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.dto.ApprovalBotMessageDTO;
import com.ruoyi.feishu.dto.FeishuEvent;
import com.ruoyi.feishu.enums.ApprovalStatus;
import com.ruoyi.feishu.enums.FeishuStatusMapper;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.feishu.service.FeishuNewApprovalService;
import com.ruoyi.feishu.service.impl.ApprovalAsyncService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;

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

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ApprovalAsyncService approvalAsyncService; // 注入异步服务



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

    @PostMapping("/syn")
    @Anonymous
    public Object callbackApprovalStatus(@RequestBody FeishuEvent request) {

        long sl = System.currentTimeMillis();
        try {
            log.info("飞书审批状态更新:{}", request);
            JSONObject response = new JSONObject();

            // 1. 处理URL验证（飞书首次订阅时会发送）
            if ("url_verification".equals(request.getType())) {
                response.put("challenge", request.getChallenge());  // 直接返回 challenge
                log.info("处理URL验证: challenge={}", request.getChallenge());
                return response;
            }
            log.info("处理飞书审批事件");
            String approvalCode = request.getEvent().getApproval_code();
            String instanceCode = request.getEvent().getInstance_code();
            String status = request.getEvent().getStatus();
            String userId = request.getEvent().getUser_id();
            log.info("审批模版code {}, 审批单 {}, 状态变更为 {}, 操作人 {}", approvalCode, instanceCode, status, userId);

            if (approvalCode.equals(feishuConfig.getApprovalCode())) {

                JSONObject jsonObject = feishuApprovalService.getApprovalStatus(instanceCode);
                log.info("电商价格管理审批流:{}", jsonObject);
                JSONObject data = jsonObject.getJSONObject("data");
                String approvalStatu = data.getString("status");

                int approvalStatus;
                String approvalResult = "未发起";
                switch (approvalStatu) {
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
                approvalAsyncService.asynDS(request);
                PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
                priceMechanismFillingMain.setMechanismStatus(approvalStatus);
                priceMechanismFillingMain.setApprovalResult(approvalResult);
                priceMechanismFillingMain.setApprovalProcessId(instanceCode);
                if(approvalResult.equals("已结束")){
                    Date nowDate = DateUtils.getNowDate();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    String approvalEndTime = sdf.format(nowDate);
                    priceMechanismFillingMain.setDef2(approvalEndTime);
                }
                log.info("审批主体实体:{}", priceMechanismFillingMain);
                // 更新审批状态 审批状态  0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝
                priceMechanismFillingMainService.updateApprovalStatus(priceMechanismFillingMain);
                log.info("审批状态更新成功: approvalProcessId={}, mechanismStatus={}, approvalResult={}",
                        instanceCode, approvalStatu, approvalResult);

                // 3. 返回成功（HTTP 200）
                response.put("code", 200);
                response.put("msg", "success");
                return response;
            }
            else if (approvalCode.equals(feishuConfig.getApprovalCodeNew())) {
                log.info("飞书审批流程222222");
                // 异步处理新审批代码逻辑
                approvalAsyncService.asyncProcessNewApprovalCode(request);
                // 立即返回成功，避免飞书 webhook 超时
                long el = System.currentTimeMillis();
                log.info("内存处理飞书审批事件耗时: {}ms", el - sl);
                response.put("code", 200);
                response.put("msg", "success");
                return response;
            }
            else if (approvalCode.equals(feishuConfig.getApprovalCodeNewCB())) {
                log.info("成本测算新审批流");
                // 异步处理新审批代码逻辑
                approvalAsyncService.asyncProcessNewApprovalCodeNewCB(request);
                // 立即返回成功，避免飞书 webhook 超时
                long el = System.currentTimeMillis();
                log.info("内存处理飞书审批事件耗时: {}ms", el - sl);
                response.put("code", 200);
                response.put("msg", "success");
                return response;
            } else if (approvalCode.equals(feishuConfig.getApprovalCodeXX())) {
                log.info("线下价格管理系统审批事件:{}", request);
                // 异步处理新审批代码逻辑
                approvalAsyncService.asynXX(request);
                // 立即返回成功，避免飞书 webhook 超时
                long el = System.currentTimeMillis();
                log.info("内存处理飞书审批事件耗时: {}ms", el - sl);
                response.put("code", 200);
                response.put("msg", "success");
                // 立即返回成功，避免飞书 webhook 超时
                return response;
            }


            long el = System.currentTimeMillis();
            log.info("外层处理飞书审批事件耗时: {}ms", el - sl);


            // 默认返回成功（HTTP 200）
            response.put("code", 200);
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
     * 线下价格管理订阅审批
     */
    @PostMapping("/subscribeXx")
    @Anonymous
    public AjaxResult subscribeXx() {
        return feishuNewApprovalService.subscribeXxApproval();
    }


    /**
     * 取消订阅
     */
    @PostMapping("/unsubscribe")
    @Anonymous
    public AjaxResult unXxsubscribe() {
        return feishuNewApprovalService.unXxsubscribeApproval();
    }

    /**
     * 订阅审批
     */
    @PostMapping("/subscribe/{approvalCode}")
    @Anonymous
    public AjaxResult subscribe() {
        return feishuNewApprovalService.subscribeApproval();
    }

    /**
     * 取消订阅
     */
    @PostMapping("/unsubscribe/{approvalCode}")
    @Anonymous
    public AjaxResult unsubscribe(@PathVariable String approvalCode) {
        return feishuNewApprovalService.unsubscribeApproval(approvalCode);
    }
}