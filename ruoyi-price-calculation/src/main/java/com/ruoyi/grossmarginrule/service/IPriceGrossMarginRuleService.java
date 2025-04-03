package com.ruoyi.grossmarginrule.service;

import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;

import java.util.List;

/**
 * 毛利率规则维护Service接口
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
public interface IPriceGrossMarginRuleService 
{
    /**
     * 查询毛利率规则维护
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 毛利率规则维护
     */
    public PriceGrossMarginRule selectPriceGrossMarginRuleById(Long mechanismType);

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
     * 批量删除毛利率规则维护
     * 
     * @param mechanismTypes 需要删除的毛利率规则维护主键集合
     * @return 结果
     */
    public int deletePriceGrossMarginRuleByIds(Long[] mechanismTypes);

    /**
     * 删除毛利率规则维护信息
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 结果
     */
    public int deletePriceGrossMarginRuleById(Long mechanismType);
}
