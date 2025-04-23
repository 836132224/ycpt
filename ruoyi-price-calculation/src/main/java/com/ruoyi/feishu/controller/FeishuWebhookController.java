package com.ruoyi.feishu.controller;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.feishu.dto.FeishuEvent;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/web")
public class FeishuWebhookController {

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;


    /**
     * 接收飞书事件推送
     * 飞书会POST数据到这个接口：http://你的服务器/feishu-webhook
     */
    @PostMapping("/syn")
    @Anonymous
    public Object callbackApprovalStatus(@RequestBody FeishuEvent request) {
        JSONObject response = new JSONObject();
        // 1. 处理URL验证（飞书首次订阅时会发送）
        if ("url_verification".equals(request.getType())) {
            response.put("challenge", request.getChallenge());  // 直接返回 challenge
            System.out.println("处理URL"+response);
            return response;
        }
        // 2. 处理审批事件
        if ("approval_instance".equals(request.getHeader().getEvent_type())) {
            String instanceCode = request.getEvent().getInstance_code();
            String status = request.getEvent().getStatus();
            String userId = request.getEvent().getUser_id();
            System.out.printf("审批单 %s 状态变更为 %s，操作人 %s%n", instanceCode, status, userId);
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
            priceMechanismFillingMain.setApprovalProcessId(instanceCode);
            // 更新审批状态 审批状态  0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝
            priceMechanismFillingMainService.updateApprovalStatus(priceMechanismFillingMain);

        }

        // 3. 返回成功（HTTP 200）
        response.put("code", 0);
        response.put("msg", "success");
        return response;
    }
}