package com.ruoyi.approval.detail.service.impl;

import java.util.Collections;
import java.util.List;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.detail.service.ICostEstimationApprovalDetailsService;
import com.ruoyi.approval.instances.dto.ApprovalNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 成本测算审批明细Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
public class CostEstimationApprovalDetailsServiceImpl implements ICostEstimationApprovalDetailsService
{
    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper costEstimationApprovalInstanceDetailMapper;

    /**
     * 查询成本测算审批明细
     * 
     * @param id 成本测算审批明细主键
     * @return 成本测算审批明细
     */
    @Override
    public CostEstimationApprovalDetails selectCostEstimationApprovalDetailsById(Long id)
    {
        return costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsById(id);
    }

    /**
     * 查询成本测算审批明细列表
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 成本测算审批明细
     */
    @Override
    public List<CostEstimationApprovalDetails> selectCostEstimationApprovalDetailsList(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        return costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsList(costEstimationApprovalDetails);
    }

    /**
     * 新增成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
        return costEstimationApprovalDetailsMapper.insertCostEstimationApprovalDetails(costEstimationApprovalDetails);
    }

    /**
     * 修改成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
        return costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetails(costEstimationApprovalDetails);
    }

    /**
     * 批量删除成本测算审批明细
     * 
     * @param ids 需要删除的成本测算审批明细主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsByIds(Long[] ids)
    {
        return costEstimationApprovalDetailsMapper.deleteCostEstimationApprovalDetailsByIds(ids);
    }

    /**
     * 删除成本测算审批明细信息
     * 
     * @param id 成本测算审批明细主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsById(Long id)
    {
        return costEstimationApprovalDetailsMapper.deleteCostEstimationApprovalDetailsById(id);
    }

    @Override
    public int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList) {
        for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
            // 1. 设置工作节点ID（单次设置即可）
            SnowflakeIdGenerator.setWorkerId(1);
            // 2. 直接生成ID
            long id = SnowflakeIdGenerator.nextId();
            System.out.println("雪花id: " + id);
            costEstimationApprovalDetails.setId(id);
            costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
            costEstimationApprovalDetails.setCreateBy("admin");
            costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
            costEstimationApprovalDetails.setUpdateBy("admin");
        }
        return costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
    }

    /**
     * 根据主表id查询子表数据
     * @param id
     * @return
     */
    @Override
    public List<CostEstimationApprovalDetails> selectByMainId(Long id) {
        return costEstimationApprovalDetailsMapper.selectByMainId(id);
    }

    @Override
    public ApprovalNode selectWorkhorseByLeader(String nodeId) {
        return costEstimationApprovalInstanceDetailMapper.getWorkhorseByLeader(nodeId);
    }
}
