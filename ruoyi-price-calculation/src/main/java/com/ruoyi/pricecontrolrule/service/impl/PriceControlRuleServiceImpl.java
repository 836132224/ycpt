package com.ruoyi.pricecontrolrule.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.mapper.PriceControlRuleMapper;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;


/**
 * 二手价规格维护Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-04-07
 */
@Service
public class PriceControlRuleServiceImpl implements IPriceControlRuleService
{
    @Autowired
    private PriceControlRuleMapper priceControlRuleMapper;

    /**
     * 查询二手价规格维护
     * 
     * @param id 二手价规格维护主键
     * @return 二手价规格维护
     */
    @Override
    public PriceControlRule selectPriceControlRuleById(Long id)
    {
        return priceControlRuleMapper.selectPriceControlRuleById(id);
    }

    /**
     * 查询二手价规格维护列表
     * 
     * @param priceControlRule 二手价规格维护
     * @return 二手价规格维护
     */
    @Override
    public List<PriceControlRule> selectPriceControlRuleList(PriceControlRule priceControlRule)
    {
        return priceControlRuleMapper.selectPriceControlRuleList(priceControlRule);
    }

    /**
     * 新增二手价规格维护
     * 
     * @param priceControlRule 二手价规格维护
     * @return 结果
     */
    @Override
    public int insertPriceControlRule(PriceControlRule priceControlRule)
    {
        Date nowDate = DateUtils.getNowDate();

        //根据传递的参数对对象进行拆分
        //大促登记key
        String[] promotionLevelKey = priceControlRule.getPromotionLevelKey().toString().split(",");
        //大促等级name
        String[] promotionLevelName = priceControlRule.getPromotionLevelName().toString().split(",");
        for (int a = 0; a < promotionLevelKey.length; a++) {
            PriceControlRule rule = new PriceControlRule();
            //大促登记key
            rule.setPromotionLevelKey(promotionLevelKey[a].trim());
            //大促等级name
            rule.setPromotionLevelName(promotionLevelName[a].trim());
            //设置物料编码
            rule.setMaterialCode(priceControlRule.getMaterialCode());
            //验证当前数据在库中是否存在
            List<PriceControlRule> priceControlRules = priceControlRuleMapper.selectPriceControlRuleList(rule);


            //设置物料商品名称
            rule.setMaterialName(priceControlRule.getMaterialName());
            //设置物料规格型号
            rule.setMaterialInventorySpec(priceControlRule.getMaterialInventorySpec());
            //设置A价控价
            rule.setaPriceControl(priceControlRule.getaPriceControl());
            //大促控价
            rule.setPromotionPriceControl(priceControlRule.getPromotionPriceControl());
            //二手单支超头单只控价
            rule.setSupeHeadPriceControl(priceControlRule.getSupeHeadPriceControl());
            //二手单支非超头单只控价
            rule.setNotSupeHeadPriceControl(priceControlRule.getNotSupeHeadPriceControl());
            //设置单支控价
            rule.setDef1(priceControlRule.getDef1());

            if (priceControlRules.size() == 0) {
                // 设置公共字段数据创建人
                rule.setCreateTime(nowDate);
                rule.setCreateBy(SecurityUtils.getUsername());
                // 设置公共字段数据更新人
                rule.setUpdateTime(nowDate);
                rule.setUpdateBy(SecurityUtils.getUsername());
                //设置唯一ID
                rule.setId(IdUtil.getSnowflakeNextId());
                priceControlRuleMapper.insertPriceControlRule(rule);
            } else {
                // 设置公共字段数据更新人
                rule.setUpdateTime(nowDate);
                rule.setUpdateBy(SecurityUtils.getUsername());
                //设置唯一ID
                rule.setId(priceControlRules.get(0).getId());
                priceControlRuleMapper.updatePriceControlRule(rule);
            }
        }
        return 1;
    }

    /**
     * 修改二手价规格维护
     * 
     * @param priceControlRule 二手价规格维护
     * @return 结果
     */
    @Override
    public int updatePriceControlRule(PriceControlRule priceControlRule)
    {
        priceControlRule.setUpdateTime(DateUtils.getNowDate());
        return priceControlRuleMapper.updatePriceControlRule(priceControlRule);
    }

    /**
     * 批量删除二手价规格维护
     * 
     * @param ids 需要删除的二手价规格维护主键
     * @return 结果
     */
    @Override
    public int deletePriceControlRuleByIds(Long[] ids)
    {
        return priceControlRuleMapper.deletePriceControlRuleByIds(ids);
    }

    /**
     * 删除二手价规格维护信息
     * 
     * @param id 二手价规格维护主键
     * @return 结果
     */
    @Override
    public int deletePriceControlRuleById(Long id)
    {
        return priceControlRuleMapper.deletePriceControlRuleById(id);
    }
}
