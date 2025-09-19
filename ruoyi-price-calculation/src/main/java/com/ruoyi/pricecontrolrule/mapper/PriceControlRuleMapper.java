package com.ruoyi.pricecontrolrule.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 二手价规格维护Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-04-07
 */
@DataSource(DataSourceType.SLAVE)
public interface PriceControlRuleMapper 
{
    /**
     * 查询二手价规格维护
     * 
     * @param id 二手价规格维护主键
     * @return 二手价规格维护
     */
    public PriceControlRule selectPriceControlRuleById(Long id);

    /**
     * 查询二手价规格维护列表
     * 
     * @param priceControlRule 二手价规格维护
     * @return 二手价规格维护集合
     */
    public List<PriceControlRule> selectPriceControlRuleList(PriceControlRule priceControlRule);

    /**
     * 新增二手价规格维护
     * 
     * @param priceControlRule 二手价规格维护
     * @return 结果
     */
    public int insertPriceControlRule(PriceControlRule priceControlRule);

    /**
     * 修改二手价规格维护
     * 
     * @param priceControlRule 二手价规格维护
     * @return 结果
     */
    public int updatePriceControlRule(PriceControlRule priceControlRule);

    /**
     * 删除二手价规格维护
     * 
     * @param id 二手价规格维护主键
     * @return 结果
     */
    public int deletePriceControlRuleById(Long id);

    /**
     * 批量删除二手价规格维护
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceControlRuleByIds(Long[] ids);

    /**
     * 根据物料编码和促销级别查询
     * @param materialCode
     * @param promotionLevelKey
     * @return
     */
    PriceControlRule selectByCodeAndPromotionLevel(@Param("materialCode") String materialCode,
                                                   @Param("promotionLevelKey") String promotionLevelKey);
}
