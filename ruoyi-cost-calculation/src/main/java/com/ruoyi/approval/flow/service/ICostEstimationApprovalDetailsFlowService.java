package com.ruoyi.approval.flow.service;

import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.List;
import java.util.Map;

/**
 * 人员确认Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-03
 */
public interface ICostEstimationApprovalDetailsFlowService 
{
    /**
     * 查询人员确认
     * 
     * @param id 人员确认主键
     * @return 人员确认
     */
    public CostEstimationApprovalDetailsFlow selectCostEstimationApprovalDetailsFlowById(Long id);

    /**
     * 查询人员确认列表
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 人员确认集合
     */
    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowList(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);

    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowListFor1(BaseEntity entity);



    public List<Map<String,String>> selectApprovalCountByLoginName(String loginName);
    /**
     * 新增人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    public int insertCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);

    /**
     * 修改人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    public int updateCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);




    /**
     * 批量删除人员确认
     * 
     * @param ids 需要删除的人员确认主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsFlowByIds(Long[] ids);

    /**
     * 删除人员确认信息
     * 
     * @param id 人员确认主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsFlowById(Long id);

    CostEstimationApprovalDetailsFlow selectDetailsFlow(CostEstimationApprovalDetailsFlow flow);

    int updateStatus(CostEstimationApprovalDetailsFlow flow);
}
