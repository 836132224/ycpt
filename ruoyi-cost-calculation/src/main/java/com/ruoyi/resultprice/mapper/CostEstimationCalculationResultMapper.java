package com.ruoyi.resultprice.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;

import java.util.List;

/**
 * 测算结果Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationCalculationResultMapper 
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
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<CostEstimationCalculationResult> selectCostEstimationCalculationResultList(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 新增测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    public int insertCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 修改测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    public int updateCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult);

    /**
     * 删除测算结果
     * 
     * @param id 测算结果主键
     * @return 结果
     */
    public int deleteCostEstimationCalculationResultById(Long id);

    /**
     * 批量删除测算结果
     * 
     * @param ids 需要删除的数据主极集合
     * @return 结果
     */
    public int deleteCostEstimationCalculationResultByIds(Long[] ids);

    /**
     * 批量新增测算结果
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int insertCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 批量修改测算结果
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults);
}
