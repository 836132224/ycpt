package com.ruoyi.api.feishu;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "feishuApprovalClient", url = "https://open.feishu.cn/open-apis")
public interface FeishuApprovalApi {

    /**
     * 发送审批 Bot 消息
     */
    @PostMapping("/approval/bot/message/create")
    JSONObject createBotMessage(@RequestHeader("Authorization") String accessToken, @RequestBody JSONObject request);

    /**
     * 更新审批 Bot 消息
     */
    @PostMapping("/approval/bot/message/update")
    JSONObject updateBotMessage(@RequestHeader("Authorization") String accessToken, @RequestBody JSONObject request);
}
