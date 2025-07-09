package com.ruoyi.approval.main.service;

import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;

import java.util.List;

/**
 * 成本测算审批主Service接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
public interface ICostEstimationApprovalMainService 
{
    /**
     * 查询成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id);

    /**
     * 查询成本测算审批主列表
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主集合
     */
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain);


    /**
     * 新增成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 修改成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain);

    /**
     * 批量删除成本测算审批主
     * 
     * @param ids 需要删除的成本测算审批主主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainByIds(Long[] ids);

    /**
     * 删除成本测算审批主信息
     * 
     * @param id 成本测算审批主主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalMainById(Long id);

    /**
     * 批量更新
     * @param costEstimationApprovalMainList
     * @return
     */
    int updateBatch(List<CostEstimationApprovalMain> costEstimationApprovalMainList);

}
