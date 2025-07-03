package com.ruoyi.approval.main.service.impl;

import java.util.List;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.mapper.CostEstimationApprovalMainMapper;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.uuid.IdUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 成本测算审批主Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
public class CostEstimationApprovalMainServiceImpl implements ICostEstimationApprovalMainService
{
    @Autowired
    private CostEstimationApprovalMainMapper costEstimationApprovalMainMapper;

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    /**
     * 查询成本测算审批主
     * 
     * @param id 成本测算审批主主键
     * @return 成本测算审批主
     */
    @Override
    public CostEstimationApprovalMain selectCostEstimationApprovalMainById(Long id)
    {
        return costEstimationApprovalMainMapper.selectCostEstimationApprovalMainById(id);
    }

    /**
     * 查询成本测算审批主列表
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 成本测算审批主
     */
    @Override
    public List<CostEstimationApprovalMain> selectCostEstimationApprovalMainList(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        List<CostEstimationApprovalMain> costEstimationApprovalMains = costEstimationApprovalMainMapper.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        for (CostEstimationApprovalMain estimationApprovalMain : costEstimationApprovalMains) {
            //获取审批编号
            String approvalNo = estimationApprovalMain.getApprovalId();
            //根据审批编号查询审批详情数据列表
            List<CostEstimationApprovalDetails>  costEstimationApprovalDetailsList = costEstimationApprovalDetailsMapper.selectDetailsListByApprovalNo(approvalNo);
            //产品数据纳入对应审批主表中
            estimationApprovalMain.setCostEstimationApprovalDetailsList(costEstimationApprovalDetailsList);
        }
        return costEstimationApprovalMains;
    }

    /**
     * 新增成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        // 1. 设置工作节点ID（单次设置即可）
        SnowflakeIdGenerator.setWorkerId(1);
        // 2. 直接生成ID
        long id = SnowflakeIdGenerator.nextId();
        System.out.println("雪花id: " + id);

        costEstimationApprovalMain.setId(id);
        costEstimationApprovalMain.setCreateTime(DateUtils.getNowDate());
        return costEstimationApprovalMainMapper.insertCostEstimationApprovalMain(costEstimationApprovalMain);
    }

    /**
     * 修改成本测算审批主
     * 
     * @param costEstimationApprovalMain 成本测算审批主
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalMain(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        costEstimationApprovalMain.setUpdateTime(DateUtils.getNowDate());
        return costEstimationApprovalMainMapper.updateCostEstimationApprovalMain(costEstimationApprovalMain);
    }

    /**
     * 批量删除成本测算审批主
     * 
     * @param ids 需要删除的成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainByIds(Long[] ids)
    {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainByIds(ids);
    }

    /**
     * 删除成本测算审批主信息
     * 
     * @param id 成本测算审批主主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalMainById(Long id)
    {
        return costEstimationApprovalMainMapper.deleteCostEstimationApprovalMainById(id);
    }
}
