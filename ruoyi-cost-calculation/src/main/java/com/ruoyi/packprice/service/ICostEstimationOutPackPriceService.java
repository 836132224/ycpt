package com.ruoyi.packprice.service;

import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;

import java.util.List;
import java.util.Map;

/**
 * 外包材报价Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
public interface ICostEstimationOutPackPriceService 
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


    public void checkUserDataScope(Long id);

    /**
     * 新增外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    public int insertCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice);

    /**
     * 批量新增外包材报价
     *
     * @param costEstimationOutPackPriceList 外包材报价
     * @return 结果
     */
    int batchInsertCostEstimationOutPackPrice(List<CostEstimationOutPackPrice> costEstimationOutPackPriceList);
    /**
     * 修改外包材报价
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 结果
     */
    public int updateCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice);

    /**
     * 批量删除外包材报价
     * 
     * @param ids 需要删除的外包材报价主键集合
     * @return 结果
     */
    public int deleteCostEstimationOutPackPriceByIds(Long[] ids);

    int selectMaxDef1(String approvalDetailsId);


    /**
     * 删除外包材报价信息
     * 
     * @param id 外包材报价主键
     * @return 结果
     */
    public int deleteCostEstimationOutPackPriceById(Long id);

    public int deleteCostEstimationOutPackPriceOfdef2NotNull(Map<String,Object> map);



}
