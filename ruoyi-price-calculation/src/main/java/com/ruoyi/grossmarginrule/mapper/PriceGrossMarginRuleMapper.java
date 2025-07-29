package com.ruoyi.grossmarginrule.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;

import java.util.List;

/**
 * 毛利率规则维护Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
@DataSource(DataSourceType.SLAVE)
public interface PriceGrossMarginRuleMapper 
{
    /**
     * 查询毛利率规则维护
     * 
     * @param id 毛利率规则维护主键
     * @return 毛利率规则维护
     */
    public PriceGrossMarginRule selectPriceGrossMarginRuleById(Long id);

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
     * 批量新增毛利率规则维护
     * @param priceGrossMarginRules
     * @return 结果
     */
    int insertPriceGrossMarginRuleBatch(List<PriceGrossMarginRule> priceGrossMarginRules);



    /**
     * 修改毛利率规则维护
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 结果
     */
    public int updatePriceGrossMarginRule(PriceGrossMarginRule priceGrossMarginRule);

    /**
     * 批量修改毛利率规则维护
     * @param list
     * @return
     */
    public int updatePriceGrossMarginRuleBatch(List<PriceGrossMarginRule> list);

    /**
     * 删除毛利率规则维护
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 结果
     */
    public int deletePriceGrossMarginRuleById(Long mechanismType);

    /**
     * 批量删除毛利率规则维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceGrossMarginRuleByIds(Long[] ids);


    List<PriceGrossMarginRule> selectPriceGrossMarginRuleTemp1();




}
