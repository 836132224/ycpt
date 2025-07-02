package com.ruoyi.cost.service;

import java.util.List;
import com.ruoyi.cost.domain.CostEstimationProduct;

/**
 * 产品基本信息Service接口
 * 
 * @author ruoyi
 * @date 2025-07-01
 */
public interface ICostEstimationProductService 
{
    /**
     * 查询产品基本信息
     * 
     * @param id 产品基本信息主键
     * @return 产品基本信息
     */
    public CostEstimationProduct selectCostEstimationProductById(Long id);

    /**
     * 查询产品基本信息列表
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 产品基本信息集合
     */
    public List<CostEstimationProduct> selectCostEstimationProductList(CostEstimationProduct costEstimationProduct);

    /**
     * 新增产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    public int insertCostEstimationProduct(CostEstimationProduct costEstimationProduct);

    /**
     * 修改产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    public int updateCostEstimationProduct(CostEstimationProduct costEstimationProduct);

    /**
     * 批量删除产品基本信息
     * 
     * @param ids 需要删除的产品基本信息主键集合
     * @return 结果
     */
    public int deleteCostEstimationProductByIds(Long[] ids);

    /**
     * 删除产品基本信息信息
     * 
     * @param id 产品基本信息主键
     * @return 结果
     */
    public int deleteCostEstimationProductById(Long id);
}
