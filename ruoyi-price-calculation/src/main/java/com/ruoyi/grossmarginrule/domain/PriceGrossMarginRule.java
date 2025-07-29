package com.ruoyi.grossmarginrule.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;

/**
 * 毛利率规则维护对象 price_gross_margin_rule
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
public class PriceGrossMarginRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;


    /**
     * 唯一ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "id",sort=5)
    private Long id;

    /** 机制类型 */
    @Excel(name = "机制类型",readConverterExp="0=达播,1=自播",sort=30)
    private String mechanismType;

    /** 品牌 */
    //@Excel(name = "品牌",readConverterExp = "1=可复美,2=可丽金,3=可预,4=欣苷,5=参苷,6=可痕,7=无")
    private String brandDictionaryKey;

    /** 产品_分类 */
    @Excel(name = "产品分类",sort=20)
    private String product;

    /** 大促等级 */
    // @Excel(name = "大促等级",readConverterExp = "1=日常,2=A级,3=S级,4=618,5=双11")
    private String promotionLevelKey;

    /** 品牌字典type */
    private String brandDictionaryType;

    /** 品牌名称 */
    @Excel(name = "品牌",sort=10 )
    private String brandDictionaryName;

    /** 大促等级字典type */
    private String promotionLevelValue;

    /** 大促等级名称 */
    @Excel(name = "大促等级",sort=40)
    private String promotionLevelName;

    /** 毛利率调整最低 */
    //@Excel(name = "毛利率调整最低")
    private BigDecimal grossMarginAdjustMin;

    /** 毛利率调整最高 */
    //@Excel(name = "毛利率调整最高")
    private BigDecimal grossMarginAdjustMax;

    /** 运营端底线毛利率 */
    @Excel(name = "底线毛利率",sort=50)
    private BigDecimal grossProfitMarginBottomLine;

    /** 删除标识（0:正常 1:删除） */
    private Long delFlag;

    /** 预留字段1 */
    //@Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
    //@Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
    //@Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
    //@Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
    //@Excel(name = "预留字段5")
    private String def5;



    public void setId(Long id)
    {
        this.id = id;
    }
    public Long getId()
    {
        return id;
    }

    public void setMechanismType(String mechanismType)
    {
        this.mechanismType = mechanismType;
    }

    public String getMechanismType()
    {
        return mechanismType;
    }

    public void setBrandDictionaryKey(String brandDictionaryKey) 
    {
        this.brandDictionaryKey = brandDictionaryKey;
    }

    public String getBrandDictionaryKey() 
    {
        return brandDictionaryKey;
    }

    public void setProduct(String product) 
    {
        this.product = product;
    }

    public String getProduct() 
    {
        return product;
    }

    public void setPromotionLevelKey(String promotionLevelKey) 
    {
        this.promotionLevelKey = promotionLevelKey;
    }

    public String getPromotionLevelKey() 
    {
        return promotionLevelKey;
    }

    public void setBrandDictionaryType(String brandDictionaryType) 
    {
        this.brandDictionaryType = brandDictionaryType;
    }

    public String getBrandDictionaryType() 
    {
        return brandDictionaryType;
    }

    public void setBrandDictionaryName(String brandDictionaryName) 
    {
        this.brandDictionaryName = brandDictionaryName;
    }

    public String getBrandDictionaryName() 
    {
        return brandDictionaryName;
    }

    public void setPromotionLevelValue(String promotionLevelValue) 
    {
        this.promotionLevelValue = promotionLevelValue;
    }

    public String getPromotionLevelValue() 
    {
        return promotionLevelValue;
    }

    public void setPromotionLevelName(String promotionLevelName) 
    {
        this.promotionLevelName = promotionLevelName;
    }

    public String getPromotionLevelName() 
    {
        return promotionLevelName;
    }

    public void setGrossMarginAdjustMin(BigDecimal grossMarginAdjustMin) 
    {
        this.grossMarginAdjustMin = grossMarginAdjustMin;
    }

    public BigDecimal getGrossMarginAdjustMin() 
    {
        return grossMarginAdjustMin;
    }

    public void setGrossMarginAdjustMax(BigDecimal grossMarginAdjustMax) 
    {
        this.grossMarginAdjustMax = grossMarginAdjustMax;
    }

    public BigDecimal getGrossMarginAdjustMax() 
    {
        return grossMarginAdjustMax;
    }

    public void setGrossProfitMarginBottomLine(BigDecimal grossProfitMarginBottomLine) 
    {
        this.grossProfitMarginBottomLine = grossProfitMarginBottomLine;
    }

    public BigDecimal getGrossProfitMarginBottomLine() 
    {
        return grossProfitMarginBottomLine;
    }

    public void setDelFlag(Long delFlag) 
    {
        this.delFlag = delFlag;
    }

    public Long getDelFlag() 
    {
        return delFlag;
    }

    public void setDef1(String def1) 
    {
        this.def1 = def1;
    }

    public String getDef1() 
    {
        return def1;
    }

    public void setDef2(String def2) 
    {
        this.def2 = def2;
    }

    public String getDef2() 
    {
        return def2;
    }

    public void setDef3(String def3) 
    {
        this.def3 = def3;
    }

    public String getDef3() 
    {
        return def3;
    }

    public void setDef4(String def4) 
    {
        this.def4 = def4;
    }

    public String getDef4() 
    {
        return def4;
    }

    public void setDef5(String def5) 
    {
        this.def5 = def5;
    }

    public String getDef5() 
    {
        return def5;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("mechanismType", getMechanismType())
            .append("brandDictionaryKey", getBrandDictionaryKey())
            .append("product", getProduct())
            .append("promotionLevelKey", getPromotionLevelKey())
            .append("brandDictionaryType", getBrandDictionaryType())
            .append("brandDictionaryName", getBrandDictionaryName())
            .append("promotionLevelValue", getPromotionLevelValue())
            .append("promotionLevelName", getPromotionLevelName())
            .append("grossMarginAdjustMin", getGrossMarginAdjustMin())
            .append("grossMarginAdjustMax", getGrossMarginAdjustMax())
            .append("grossProfitMarginBottomLine", getGrossProfitMarginBottomLine())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("def1", getDef1())
            .append("def2", getDef2())
            .append("def3", getDef3())
            .append("def4", getDef4())
            .append("def5", getDef5())
            .toString();
    }
}
