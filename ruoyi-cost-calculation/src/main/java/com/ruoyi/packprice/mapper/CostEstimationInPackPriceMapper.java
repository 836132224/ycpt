package com.ruoyi.packprice.mapper;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.vo.PriceMessageVo;

import java.util.List;
import java.util.Map;

/**
 * 内包材报价Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationInPackPriceMapper 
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
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<CostEstimationInPackPrice> selectCostEstimationInPackPriceList(CostEstimationInPackPrice costEstimationInPackPrice);

    /**
     * 新增内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    public int insertCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice);

    /**
     * 删除内包材报价
     *
     * @return 删除结果
     */
    int deleteCostEstimationInPackOfdef2NotNull(Map<String, Object> map);

    public int batchInsertCostEstimationInPackPrice(List<CostEstimationInPackPrice> costEstimationInPackPriceList);
    /**
     * 修改内包材报价
     * 
     * @param costEstimationInPackPrice 内包材报价
     * @return 结果
     */
    public int updateCostEstimationInPackPrice(CostEstimationInPackPrice costEstimationInPackPrice);

    /**
     * 删除内包材报价
     * 
     * @param id 内包材报价主键
     * @return 结果
     */
    public int deleteCostEstimationInPackPriceById(Long id);

    /**
     * 批量删除内包材报价
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationInPackPriceByIds(Long[] ids);

    public int selectMaxDef1(String approvalDetailsId);

    /**
     * 根据详情id查询内包材报价
     * @param approvalDetailId
     * @return
     */
    int selectCostEstimationInPackPriceByDetailId(String approvalDetailId);

    List<PriceMessageVo> selectByDetailsId(Long approvalDetailsId);
}
