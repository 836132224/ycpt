package com.ruoyi.grossmarginrule.mapper;

import java.util.List;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;

/**
 * 毛利率规则维护Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
public interface PriceGrossMarginRuleMapper 
{
    /**
     * 查询毛利率规则维护
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 毛利率规则维护
     */
    public PriceGrossMarginRule selectPriceGrossMarginRuleByMechanismType(Long mechanismType);

    /**
     * 查询毛利率规则维护列表
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 毛利率规则维护集合
     */
    public List<PriceGrossMarginRule> selectPriceGrossMarginRuleList(PriceGrossMarginRule priceGrossMarginRule);

    /**
     * 新增毛利率规则维护
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 结果
     */
    public int insertPriceGrossMarginRule(PriceGrossMarginRule priceGrossMarginRule);

    /**
     * 修改毛利率规则维护
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 结果
     */
    public int updatePriceGrossMarginRule(PriceGrossMarginRule priceGrossMarginRule);

    /**
     * 删除毛利率规则维护
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 结果
     */
    public int deletePriceGrossMarginRuleByMechanismType(Long mechanismType);

    /**
     * 批量删除毛利率规则维护
     * 
     * @param mechanismTypes 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceGrossMarginRuleByMechanismTypes(Long[] mechanismTypes);
}
