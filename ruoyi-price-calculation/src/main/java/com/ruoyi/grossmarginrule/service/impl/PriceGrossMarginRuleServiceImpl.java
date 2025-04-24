package com.ruoyi.grossmarginrule.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.mapper.PriceGrossMarginRuleMapper;
import com.ruoyi.grossmarginrule.service.IPriceGrossMarginRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
     * @param id 毛利率规则维护主键
     * @return 毛利率规则维护
     */
    @Override
    public PriceGrossMarginRule selectPriceGrossMarginRuleById(Long id)
    {
        return priceGrossMarginRuleMapper.selectPriceGrossMarginRuleById(id);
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
        //根据传递的参数对对象进行拆分
        //营销机制
        String[] mechanismType = priceGrossMarginRule.getMechanismType().toString().split(",");
        //品牌key
        String[] brandDictionaryKey = priceGrossMarginRule.getBrandDictionaryKey().toString().split(",");
        //品牌name
        String[] brandDictionaryName = priceGrossMarginRule.getBrandDictionaryName().toString().split(",");

        //产品_分类
        String[] product = priceGrossMarginRule.getProduct().toString().split(",");
        //大促等级key
        String[] promotionLevelKey = priceGrossMarginRule.getPromotionLevelKey().toString().split(",");
        //大促等级name
        String[] promotionLevelName = priceGrossMarginRule.getPromotionLevelName().toString().split(",");

        Date nowDate = DateUtils.getNowDate();

        // 创建批量插入的数据列表
         List<PriceGrossMarginRule> ruleList = new ArrayList<>();
        for (int a = 0; a < mechanismType.length; a++) {
            for (int b = 0; b < brandDictionaryKey.length; b++) {
                for (int c = 0; c < product.length; c++ ) {
                    for (int d = 0; d < promotionLevelKey.length; d++ ) {
                        PriceGrossMarginRule rule = new PriceGrossMarginRule();
                        //设置营销机制类型
                        rule.setMechanismType(mechanismType[a].trim());
                        //设置品牌key
                        rule.setBrandDictionaryKey(brandDictionaryKey[b].trim());
                        //设置品牌name
                        rule.setBrandDictionaryName(brandDictionaryName[b].trim());
//                        rule.setBrandDictionaryName(brandDictionaryKey[b].trim());

                        //设置产品_分类
                        rule.setProduct(product[c].trim());
                        //设置大促等级key
                        rule.setPromotionLevelKey(promotionLevelKey[d].trim());
                        //设置大促等级name
                         rule.setPromotionLevelName(promotionLevelName[d].trim());
//                         rule.setPromotionLevelName(promotionLevelKey[d].trim());

                        //验证当前数据在库中是否存在
                        List<PriceGrossMarginRule> priceGrossMarginRules = priceGrossMarginRuleMapper.selectPriceGrossMarginRuleList(rule);

                        rule.setGrossMarginAdjustMin(priceGrossMarginRule.getGrossMarginAdjustMin());
                        rule.setGrossMarginAdjustMax(priceGrossMarginRule.getGrossMarginAdjustMax());
                        rule.setGrossProfitMarginBottomLine(priceGrossMarginRule.getGrossProfitMarginBottomLine());

                        if (priceGrossMarginRules.size() == 0) {
                            // 设置公共字段数据创建人
                            rule.setCreateTime(nowDate);
                            rule.setCreateBy(SecurityUtils.getUsername());
                            // 设置公共字段数据更新人
                            rule.setUpdateTime(nowDate);
                            rule.setUpdateBy(SecurityUtils.getUsername());
                            //设置唯一ID
                            rule.setId(IdUtil.getSnowflakeNextId());
                            priceGrossMarginRuleMapper.insertPriceGrossMarginRule(rule);
                        } else {
                            // 设置公共字段数据更新人
                            rule.setUpdateTime(nowDate);
                            rule.setUpdateBy(SecurityUtils.getUsername());
                            //设置唯一ID
                            rule.setId(priceGrossMarginRules.get(0).getId());
                            priceGrossMarginRuleMapper.updatePriceGrossMarginRule(rule);
                        }

                        // 添加到列表
                        //ruleList.add(rule);
                    }
                }
            }
        }
        //priceGrossMarginRuleMapper.insertPriceGrossMarginRuleBatch(ruleList);
        return 1;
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
        priceGrossMarginRule.setCreateBy(SecurityUtils.getUsername());
        return priceGrossMarginRuleMapper.updatePriceGrossMarginRule(priceGrossMarginRule);
    }

    /**
     * 批量删除毛利率规则维护
     * 
     * @param ids 需要删除的毛利率规则维护主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossMarginRuleByIds(Long[] ids)
    {
        return priceGrossMarginRuleMapper.deletePriceGrossMarginRuleByIds(ids);
    }

    /**
     * 删除毛利率规则维护信息
     * 
     * @param id 毛利率规则维护主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossMarginRuleById(Long id)
    {
        return priceGrossMarginRuleMapper.deletePriceGrossMarginRuleById(id);
    }

    @Override
    public String importPriceGrossMarginRule(List<PriceGrossMarginRule> priceGrossMarginRuleList, boolean updateSupport, String operName) {
        if (StringUtils.isNull(priceGrossMarginRuleList) || priceGrossMarginRuleList.size() == 0)
        {
            throw new RuntimeException("导入数据不能为空！");
        }
        Date nowDate = DateUtils.getNowDate();
        for (PriceGrossMarginRule priceGrossMarginRule : priceGrossMarginRuleList){
            priceGrossMarginRule.setUpdateBy(operName);
            priceGrossMarginRule.setUpdateTime(nowDate);
        }
        priceGrossMarginRuleMapper.updatePriceGrossMarginRuleBatch(priceGrossMarginRuleList);
        return "数据更新完成";
    }





}
