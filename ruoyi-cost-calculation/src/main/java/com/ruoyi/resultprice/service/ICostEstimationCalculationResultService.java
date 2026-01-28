package com.ruoyi.resultprice.service;

import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;

import java.util.List;

/**
 * 测算结果Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
public interface ICostEstimationCalculationResultService 
{
    /**
     * 查询测算结果
     * 
     * @param id 测算结果主键
     * @return 测算结果
     */
    public CostEstimationCalculationResult selectCostEstimationCalculationResultById(Long id);

    /**
     * 查询测算结果列表
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 测算结果集合
     */
    public List<CostEstimationCalculationResult> selectCostEstimationCalculationResultList(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 新增测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    public int insertCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 批量新增测算结果
     * @param costEstimationCalculationResults
     * @return
     */
    public int insertCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 修改测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    public int updateCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 批量删除测算结果
     * 
     * @param ids 需要删除的测算结果主键集合
     * @return 结果
     */
    public int deleteCostEstimationCalculationResultByIds(Long[] ids);

    /**
     * 批量修改测算结果
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 高效批量更新测算结果
     * 根据数据量自动选择最优策略
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatchOptimized(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 智能批量更新测算结果
     * 根据数据量和字段特征自动选择最优更新策略
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatchSmart(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 删除测算结果信息
     * 
     * @param id 测算结果主键
     * @return 结果
     */
    public int deleteCostEstimationCalculationResultById(Long id);
}
