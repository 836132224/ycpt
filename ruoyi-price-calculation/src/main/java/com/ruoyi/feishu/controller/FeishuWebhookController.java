package com.ruoyi.feishu.controller;

import com.ruoyi.feishu.dto.FeishuEvent;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/approval")
public class FeishuWebhookController {

    @PostMapping("/synApprovalStatus")
    public Map<String, Object> handleFeishuEvent(@RequestBody FeishuEvent request) {
        Map<String, Object> response = new HashMap<>();

        // 1. 处理 URL 验证（飞书首次订阅时会发送）
        if ("url_verification".equals(request.getType())) {
            response.put("challenge", request.getChallenge());  // 直接返回 challenge
            return response;
        }

        // 2. 处理审批事件
        if (request.getHeader() != null
                && "approval_instance".equals(request.getHeader().getEvent_type())) {
            String instanceCode = request.getEvent().getInstance_code();
            String status = request.getEvent().getStatus();
            System.out.println("[审批状态变更] 单号: " + instanceCode + ", 状态: " + status);

            // TODO: 在这里更新你的业务系统
        }

        // 3. 返回成功响应
        response.put("code", 0);
        response.put("msg", "success");
        return response;
    }
}