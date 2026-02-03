package com.ruoyi.resultprice.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;

import java.util.List;
import java.util.Map;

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

    /**
     * 高效批量更新测算结果 - 临时表方式
     * 适用于大批量数据更新，性能更好
     *
     * @param costEstimationCalculationResults 测算结果列表
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatchOptimized(List<CostEstimationCalculationResult> costEstimationCalculationResults);

    /**
     * 分批次批量更新测算结果
     * 适用于超大数据量，分批处理避免SQL过长
     *
     * @param params 包含chunkList的参数Map
     * @return 结果
     */
    public int updateCostEstimationCalculationResultBatchChunk(Map<String, Object> params);

    /**
     * 根据ID列表批量查询测算结果
     *
     * @param ids 测算结果ID列表
     * @return 测算结果列表
     */
    public List<CostEstimationCalculationResult> selectCostEstimationCalculationResultByIds(List<Long> ids);

    /**
     * 根据审批明细ID列表批量查询测算结果
     *
     * @param approvalDetailsIds 审批明细ID列表
     * @return 测算结果列表
     */
    public List<CostEstimationCalculationResult> selectByApprovalDetailsIds(List<Long> approvalDetailsIds);
    @DataSource(DataSourceType.MASTER)
    String selectModelIdByModelKey(String modelKey);
}
