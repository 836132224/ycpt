package com.ruoyi.approval.detail.service;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.instances.dto.ApprovalNode;

import java.util.List;

/**
 * 成本测算审批明细Service接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
public interface ICostEstimationApprovalDetailsService 
{
    /**
     * 查询成本测算审批明细
     * 
     * @param id 成本测算审批明细主键
     * @return 成本测算审批明细
     */
    public CostEstimationApprovalDetails selectCostEstimationApprovalDetailsById(Long id);

    /**
     * 查询成本测算审批明细列表
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 成本测算审批明细集合
     */
    public List<CostEstimationApprovalDetails> selectCostEstimationApprovalDetailsList(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 新增成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    public int insertCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 修改成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    public int updateCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 批量删除成本测算审批明细
     * 
     * @param ids 需要删除的成本测算审批明细主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsByIds(Long[] ids);

    /**
     * 删除成本测算审批明细信息
     * 
     * @param id 成本测算审批明细主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsById(Long id);

    int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList);

    /**
     * 根据主表id获取明细数据
     * @param id
     * @return
     */
    List<CostEstimationApprovalDetails> selectByMainId(Long id);

    ApprovalNode selectWorkhorseByLeader(String nodeId);
}
