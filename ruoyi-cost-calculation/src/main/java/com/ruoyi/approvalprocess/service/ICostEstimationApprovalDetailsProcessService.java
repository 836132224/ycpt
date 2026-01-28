package com.ruoyi.approvalprocess.service;

import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;

import java.util.List;

/**
 * 流程确认Service接口
 * 
 * @author 殷瑜泰
 *
 */
public interface ICostEstimationApprovalDetailsProcessService 
{
    /**
     * 查询流程确认
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 流程确认
     */
    public CostEstimationApprovalDetailsProcess selectCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId);

    /**
     * 查询流程确认列表
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 流程确认集合
     */
    public List<CostEstimationApprovalDetailsProcess> selectCostEstimationApprovalDetailsProcessList(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);

    /**
     * 新增流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    public int insertCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);

    /**
     * 修改流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    public int updateCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);

    /**
     * 批量删除流程确认
     * 
     * @param approvalDetailsIds 需要删除的流程确认主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsIds(Long[] approvalDetailsIds);

    /**
     * 删除流程确认信息
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId);
}
