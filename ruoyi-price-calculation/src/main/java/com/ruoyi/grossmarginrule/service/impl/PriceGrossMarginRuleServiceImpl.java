package com.ruoyi.grossmarginrule.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.grossmarginrule.mapper.PriceGrossMarginRuleMapper;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.service.IPriceGrossMarginRuleService;

/**
 * 毛利率规则维护Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
@Service
public class PriceGrossMarginRuleServiceImpl implements IPriceGrossMarginRuleService 
{
    @Autowired
    private PriceGrossMarginRuleMapper priceGrossMarginRuleMapper;

    /**
     * 查询毛利率规则维护
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 毛利率规则维护
     */
    @Override
    public PriceGrossMarginRule selectPriceGrossMarginRuleByMechanismType(Long mechanismType)
    {
        return priceGrossMarginRuleMapper.selectPriceGrossMarginRuleByMechanismType(mechanismType);
    }

    /**
     * 查询毛利率规则维护列表
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 毛利率规则维护
     */
    @Override
    public List<PriceGrossMarginRule> selectPriceGrossMarginRuleList(PriceGrossMarginRule priceGrossMarginRule)
    {
        return priceGrossMarginRuleMapper.selectPriceGrossMarginRuleList(priceGrossMarginRule);
    }

    /**
     * 新增毛利率规则维护
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 结果
     */
    @Override
    public int insertPriceGrossMarginRule(PriceGrossMarginRule priceGrossMarginRule)
    {
        priceGrossMarginRule.setCreateTime(DateUtils.getNowDate());
        return priceGrossMarginRuleMapper.insertPriceGrossMarginRule(priceGrossMarginRule);
    }

    /**
     * 修改毛利率规则维护
     * 
     * @param priceGrossMarginRule 毛利率规则维护
     * @return 结果
     */
    @Override
    public int updatePriceGrossMarginRule(PriceGrossMarginRule priceGrossMarginRule)
    {
        priceGrossMarginRule.setUpdateTime(DateUtils.getNowDate());
        return priceGrossMarginRuleMapper.updatePriceGrossMarginRule(priceGrossMarginRule);
    }

    /**
     * 批量删除毛利率规则维护
     * 
     * @param mechanismTypes 需要删除的毛利率规则维护主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossMarginRuleByMechanismTypes(Long[] mechanismTypes)
    {
        return priceGrossMarginRuleMapper.deletePriceGrossMarginRuleByMechanismTypes(mechanismTypes);
    }

    /**
     * 删除毛利率规则维护信息
     * 
     * @param mechanismType 毛利率规则维护主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossMarginRuleByMechanismType(Long mechanismType)
    {
        return priceGrossMarginRuleMapper.deletePriceGrossMarginRuleByMechanismType(mechanismType);
    }
}
