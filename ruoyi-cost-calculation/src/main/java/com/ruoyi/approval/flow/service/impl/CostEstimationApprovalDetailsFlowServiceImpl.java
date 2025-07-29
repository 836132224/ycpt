package com.ruoyi.approval.flow.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.mapper.CostEstimationApprovalDetailsFlowMapper;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 人员确认Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-03
 */
@Service
public class CostEstimationApprovalDetailsFlowServiceImpl implements ICostEstimationApprovalDetailsFlowService
{
    @Autowired
    private CostEstimationApprovalDetailsFlowMapper costEstimationApprovalDetailsFlowMapper;

    /**
     * 查询人员确认
     * 
     * @param id 人员确认主键
     * @return 人员确认
     */
    @Override
    public CostEstimationApprovalDetailsFlow selectCostEstimationApprovalDetailsFlowById(Long id)
    {
        return costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowById(id);
    }

    /**
     * 查询人员确认列表
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 人员确认
     */
    @Override
    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowList(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        return costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
    }

    @Override
    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowListFor1(BaseEntity entity)
    {
        return costEstimationApprovalDetailsFlowMapper.selectCostEstimationApprovalDetailsFlowListFor1(entity);
    }




    @Override
    public List<Map<String,String>> selectApprovalCountByLoginName(String loginName){
        return costEstimationApprovalDetailsFlowMapper.selectApprovalCountByLoginName(loginName);
    }

    /**
     * 新增人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();

        //自动生成id
        costEstimationApprovalDetailsFlow.setId(IdUtil.getSnowflakeNextId());
        //设置创建人
        costEstimationApprovalDetailsFlow.setCreateBy(loginUserName);
        //设置创建时间
        costEstimationApprovalDetailsFlow.setCreateTime(nowDate);
        //设置更新人
        costEstimationApprovalDetailsFlow.setUpdateBy(loginUserName);
        //设置更新时间
        costEstimationApprovalDetailsFlow.setUpdateTime(nowDate);

        return costEstimationApprovalDetailsFlowMapper.insertCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);
    }

    /**
     * 修改人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        costEstimationApprovalDetailsFlow.setCreateBy(null);
        costEstimationApprovalDetailsFlow.setCreateTime(null);
        costEstimationApprovalDetailsFlow.setUpdateBy(SecurityUtils.getUsername());
        costEstimationApprovalDetailsFlow.setUpdateTime(DateUtils.getNowDate());

        return costEstimationApprovalDetailsFlowMapper.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow);
    }


    /**
     * 批量删除人员确认
     * 
     * @param ids 需要删除的人员确认主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsFlowByIds(Long[] ids)
    {
        return costEstimationApprovalDetailsFlowMapper.deleteCostEstimationApprovalDetailsFlowByIds(ids);
    }

    /**
     * 删除人员确认信息
     * 
     * @param id 人员确认主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsFlowById(Long id)
    {
        return costEstimationApprovalDetailsFlowMapper.deleteCostEstimationApprovalDetailsFlowById(id);
    }

    @Override
    public CostEstimationApprovalDetailsFlow selectDetailsFlow(CostEstimationApprovalDetailsFlow flow) {
        return costEstimationApprovalDetailsFlowMapper.selectDetailsFlow(flow);
    }

    @Override
    public int updateStatus(CostEstimationApprovalDetailsFlow flow) {
        return costEstimationApprovalDetailsFlowMapper.updateStatus(flow);
    }
}
