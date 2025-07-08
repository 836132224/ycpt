package com.ruoyi.packprice.mapper;

import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;

import java.util.List;

/**
 * 外包材报价Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
public interface CostEstimationOutPackPriceMapper 
{
    /**
     * 查询外包材报价
     * 
     * @param id 外包材报价主键
     * @return 外包材报价
     */
    public CostEstimationOutPackPrice selectCostEstimationOutPackPriceById(Long id);

    /**
     * 查询外包材报价列表
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 外包材报价集合
     */
    public List<CostEstimationOutPackPrice> selectCostEstimationOutPackPriceList(CostEstimationOutPackPrice costEstimationOutPackPrice);

    /**
     * 新增外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    public int insertCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice);

    /**
     * 修改外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    public int updateCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice);

    /**
     * 删除外包材报价
     * 
     * @param id 外包材报价主键
     * @return 结果
     */
    public int deleteCostEstimationOutPackPriceById(Long id);

    /**
     * 批量删除外包材报价
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationOutPackPriceByIds(Long[] ids);
}
