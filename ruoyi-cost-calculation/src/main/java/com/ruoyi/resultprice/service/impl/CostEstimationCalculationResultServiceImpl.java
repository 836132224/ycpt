package com.ruoyi.resultprice.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import com.ruoyi.resultprice.mapper.CostEstimationCalculationResultMapper;
import com.ruoyi.resultprice.service.ICostEstimationCalculationResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 测算结果Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
@Service
public class CostEstimationCalculationResultServiceImpl implements ICostEstimationCalculationResultService 
{
    @Autowired
    private CostEstimationCalculationResultMapper costEstimationCalculationResultMapper;

    /**
     * 查询测算结果
     * 
     * @param id 测算结果主键
     * @return 测算结果
     */
    @Override
    public CostEstimationCalculationResult selectCostEstimationCalculationResultById(Long id)
    {
        return costEstimationCalculationResultMapper.selectCostEstimationCalculationResultById(id);
    }

    /**
     * 查询测算结果列表
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 测算结果
     */
    @Override
    public List<CostEstimationCalculationResult> selectCostEstimationCalculationResultList(CostEstimationCalculationResult costEstimationCalculationResult)
    {
        return costEstimationCalculationResultMapper.selectCostEstimationCalculationResultList(costEstimationCalculationResult);
    }

    /**
     * 新增测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    @Override
    public int insertCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult)
    {

        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        //自动生成id
        costEstimationCalculationResult.setId(IdUtil.getSnowflakeNextId());
        //设置创建人
        costEstimationCalculationResult.setCreateBy(loginUserName);
        //设置创建时间
        costEstimationCalculationResult.setCreateTime(nowDate);
        //设置更新人
        costEstimationCalculationResult.setUpdateBy(loginUserName);
        //设置更新时间
        costEstimationCalculationResult.setUpdateTime(nowDate);
        costEstimationCalculationResult.setCreateTime(DateUtils.getNowDate());
        return costEstimationCalculationResultMapper.insertCostEstimationCalculationResult(costEstimationCalculationResult);
    }

    /**
     * 修改测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    @Override
    public int updateCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult)
    {
        costEstimationCalculationResult.setCreateBy(null);
        costEstimationCalculationResult.setCreateTime(null);
        costEstimationCalculationResult.setUpdateBy(SecurityUtils.getUsername());
        costEstimationCalculationResult.setUpdateTime(DateUtils.getNowDate());
        return costEstimationCalculationResultMapper.updateCostEstimationCalculationResult(costEstimationCalculationResult);
    }

    /**
     * 批量删除测算结果
     * 
     * @param ids 需要删除的测算结果主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationCalculationResultByIds(Long[] ids)
    {
        return costEstimationCalculationResultMapper.deleteCostEstimationCalculationResultByIds(ids);
    }

    /**
     * 删除测算结果信息
     * 
     * @param id 测算结果主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationCalculationResultById(Long id)
    {
        return costEstimationCalculationResultMapper.deleteCostEstimationCalculationResultById(id);
    }
}
