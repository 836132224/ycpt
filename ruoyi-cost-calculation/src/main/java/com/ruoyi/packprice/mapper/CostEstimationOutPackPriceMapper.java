package com.ruoyi.packprice.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.vo.PriceMessageVo;

import java.util.List;
import java.util.Map;

/**
 * 外包材报价Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@DataSource(DataSourceType.SLAVE)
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

    public int deleteCostEstimationOutPackPriceOfdef2NotNull(Map<String,Object> map);

    /**
     * 新增外包材报价
     *
     * @param costEstimationOutPackPriceList 外包材报价
     * @return 结果
     */
    public int batchInsertCostEstimationOutPackPrice(List<CostEstimationOutPackPrice> costEstimationOutPackPriceList);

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


    public int selectMaxDef1(String approvalDetailsId);


    /**
     * 批量删除外包材报价
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationOutPackPriceByIds(Long[] ids);

    /**
     * 查询外材报价数量
     * @param approvalDetailId
     * @return
     */
    int selectCostEstimationInPackPriceByDetailId(String approvalDetailId);

    List<PriceMessageVo> selectByDetailsId(Long approvalDetailsId);
}
