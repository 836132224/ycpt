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
     * 批量修改成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细列表
     * @return 成功更新的记录数
     */
    public int updateCostEstimationApprovalDetailsBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetails);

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

    /**
     * 批量新增成本测算审批明细
     *
     * @param costEstimationApprovalDetailsList 成本测算审批明细列表
     * @return 成功插入的记录数
     */
    int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList);

    /**
     * 根据主表id获取明细数据
     *
     * @param id 主表ID
     * @return 成本测算审批明细列表
     */
    List<CostEstimationApprovalDetails> selectByMainId(Long id);

    /**
     * 根据节点ID查询审批节点信息
     *
     * @param nodeId 节点ID
     * @return 审批节点信息
     */
    ApprovalNode selectWorkhorseByLeader(String nodeId);
}
