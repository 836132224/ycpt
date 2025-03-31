package com.ruoyi.feishu.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/approval")
public class FeishuApprovalController {

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    /**
     * 获取飞书审批链接
     * @return
     */
    @GetMapping("/getFeishuApprovalUrl")
    public AjaxResult getFeishuApprovalUrl() {
        String appId = feishuConfig.getAppId();
        String approvalCode = feishuConfig.getApprovalCode();
        String url = "https://applink.feishu.cn/client/mini_program/open?appId=" + appId
                + "&mode=APPROVAL_CREATE&path=pages%2Fform%2Findex%3Fid%3D" + approvalCode;

        return AjaxResult.success("approvalUrl",url);
    }

    /**
     * 获取飞书审批详情链接
     * @param approvalId 飞书审批实例ID
     * @return
     */
    @GetMapping("/getFeishuApprovalDetailUrl")
    public AjaxResult getFeishuApprovalDetailUrl(@RequestParam String approvalId) {
        String approvalDetailUrl = feishuApprovalService.getApprovalDetailUrl(approvalId);
        if (approvalDetailUrl != null) {
            return AjaxResult.success("approvalDetailUrl", approvalDetailUrl);
        } else {
            return AjaxResult.error("获取审批详情URL失败");
        }
    }
}
