package com.ruoyi.feishu.service;

import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;

public interface FeishuNewApprovalService {


    /**
     * 订阅审批事件
     * @param approvalCode
     * @return
     */
    public AjaxResult subscribeApproval();

    /**
     * 取消订阅审批事件
     * @param approvalCode
     * @return
     */
    public AjaxResult unsubscribeApproval(String approvalCode);
}
