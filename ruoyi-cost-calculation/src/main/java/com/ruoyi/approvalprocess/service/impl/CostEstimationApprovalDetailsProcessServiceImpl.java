package com.ruoyi.approvalprocess.service.impl;

import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;
import com.ruoyi.approvalprocess.mapper.CostEstimationApprovalDetailsProcessMapper;
import com.ruoyi.approvalprocess.service.ICostEstimationApprovalDetailsProcessService;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 流程确认Service业务层处理
 * 
 * @author 殷瑜泰
 *
 */
@Service
public class CostEstimationApprovalDetailsProcessServiceImpl implements ICostEstimationApprovalDetailsProcessService 
{
    @Autowired
    private CostEstimationApprovalDetailsProcessMapper costEstimationApprovalDetailsProcessMapper;

    /**
     * 查询流程确认
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 流程确认
     */
    @Override
    public CostEstimationApprovalDetailsProcess selectCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId)
    {
        return costEstimationApprovalDetailsProcessMapper.selectCostEstimationApprovalDetailsProcessByApprovalDetailsId(approvalDetailsId);
    }

    /**
     * 查询流程确认列表
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 流程确认
     */
    @Override
    public List<CostEstimationApprovalDetailsProcess> selectCostEstimationApprovalDetailsProcessList(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        return costEstimationApprovalDetailsProcessMapper.selectCostEstimationApprovalDetailsProcessList(costEstimationApprovalDetailsProcess);
    }

    /**
     * 新增流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        return costEstimationApprovalDetailsProcessMapper.insertCostEstimationApprovalDetailsProcess(costEstimationApprovalDetailsProcess);
    }

    /**
     * 修改流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        costEstimationApprovalDetailsProcess.setUpdateTime(DateUtils.getNowDate());
        return costEstimationApprovalDetailsProcessMapper.updateCostEstimationApprovalDetailsProcess(costEstimationApprovalDetailsProcess);
    }

    /**
     * 批量删除流程确认
     * 
     * @param approvalDetailsIds 需要删除的流程确认主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsIds(Long[] approvalDetailsIds)
    {
        return costEstimationApprovalDetailsProcessMapper.deleteCostEstimationApprovalDetailsProcessByApprovalDetailsIds(approvalDetailsIds);
    }

    /**
     * 删除流程确认信息
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId)
    {
        return costEstimationApprovalDetailsProcessMapper.deleteCostEstimationApprovalDetailsProcessByApprovalDetailsId(approvalDetailsId);
    }
}
