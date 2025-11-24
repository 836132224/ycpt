package com.ruoyi.product.service;

import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.product.domain.CostEstimationProduct;

import java.util.List;
import java.util.Map;

/**
 * 产品基本信息Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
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


    List<Map<String,Object>> getMaterialList(Map<String,Object> map);


    /**
     * 检查用户权限
     */
    public void checkUserDataScope(Long id);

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

    /**
     * 根据标志查询料工费对应列表数据
     * @param flag
     * @return
     */
    List<String> getLGFList(String flag);

    /**
     * 修改产品状态
     * @param costEstimationApprovalMain
     * @return
     */
    int updateProductStatus(CostEstimationApprovalMain costEstimationApprovalMain);

}
