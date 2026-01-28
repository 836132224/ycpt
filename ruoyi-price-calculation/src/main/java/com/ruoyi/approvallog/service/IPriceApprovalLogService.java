package com.ruoyi.approvallog.service;

import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;

import java.util.List;


/**
 * 流程审批日志Service接口
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
public interface IPriceApprovalLogService 
{
    /**
     * 查询流程审批日志
     * 
     * @param id 流程审批日志主键
     * @return 流程审批日志
     */
    public PriceApprovalLog selectPriceApprovalLogById(Long id);

    /**
     * 查询流程审批日志列表
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 流程审批日志集合
     */
    public List<PriceApprovalLog> selectPriceApprovalLogList(PriceApprovalLog priceApprovalLog);

    /**
     * 新增流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    public int insertPriceApprovalLog(PriceApprovalLog priceApprovalLog);

    /**
     * 修改流程审批日志
     * 
     * @param priceApprovalLog 流程审批日志
     * @return 结果
     */
    public int updatePriceApprovalLog(PriceApprovalLog priceApprovalLog);

    /**
     * 批量删除流程审批日志
     * 
     * @param ids 需要删除的流程审批日志主键集合
     * @return 结果
     */
    public int deletePriceApprovalLogByIds(Long[] ids);

    /**
     * 删除流程审批日志信息
     * 
     * @param id 流程审批日志主键
     * @return 结果
     */
    public int deletePriceApprovalLogById(Long id);

    AjaxResult detailApprovalTask(PriceApprovalLog priceApprovalLog);

    /**
     * 审批任务
     * @param taskId
     * @param operatorOpenId
     * @param approvalCode
     * @param instanceCode
     */
    public void approveTask(String taskId, String operatorOpenId,
                            String approvalCode, String instanceCode);

    public AjaxResult rejectApprovalTask(PriceApprovalLog priceApprovalLog);

    PriceContractApplicationSon getApprovalComment(String detailId);

    List<PriceApprovalLog> selectByUserIdAndInstanceId(String userId, String instanceId);

}
