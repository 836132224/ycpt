package com.ruoyi.feishu.service;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;

public interface FeishuApprovalService {

    /**
     * 获取飞书审批详情链接
     * @param approvalId 飞书审批实例ID
     * @return
     */
    String getApprovalDetailUrl(String approvalId);

    String submitApprovalToFeishu(PriceMechanismFillingMain priceMechanismFillingMain);
}
