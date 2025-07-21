package com.ruoyi.packprice.service;

import com.ruoyi.packprice.domain.CostEstimationInPackPrice;

import java.util.List;

/**
 * 内包材报价Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
public interface ICostEstimationInPackPriceService 
{
    /**
     * 查询内包材报价
     * 
     * @param id 内包材报价主键
     * @return 内包材报价
     */
    public CostEstimationInPackPrice selectCostEstimationInPackPriceById(Long id);

    /**
     * 查询内包材报价列表
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 内包材报价集合
     */
    public List<CostEstimationInPackPrice> selectCostEstimationInPackPriceList(CostEstimationInPackPrice costEstimationInPackPrice);


    /**
     * 检查用户权限
     */
    public void checkUserDataScope(Long id);


    /**
     * 新增内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    public int insertCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice);


    public int batchInsertCostEstimationInPackPrice(List<CostEstimationInPackPrice> costEstimationInPackPriceList);

    /**
     * 修改内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    public int updateCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice);

    /**
     * 批量删除内包材报价
     * 
     * @param ids 需要删除的内包材报价主键集合
     * @return 结果
     */
    public int deleteCostEstimationInPackPriceByIds(Long[] ids);



    /**
     * 导入用户数据
     *
     * @param list 数据列表
     * @param isUpdateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importCostEstimationInPackPrice(List<CostEstimationInPackPrice> list, Boolean isUpdateSupport, String operName);


    /**
     * 删除内包材报价信息
     * 
     * @param id 内包材报价主键
     * @return 结果
     */
    public int deleteCostEstimationInPackPriceById(Long id);
}
