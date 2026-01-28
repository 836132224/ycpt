package com.ruoyi.pricecontrolrule.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;

/**
 * 二手价规格维护对象 price_control_rule
 * 
 * @author 殷瑜泰
 * @date 2025-04-07
 */
public class PriceControlRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 唯一ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 商品编码 */
    @Excel(name = "商品编码",sort=10 )
    private String materialCode;

    /** 大促等级key */
    //@Excel(name = "大促等级key")
    private String promotionLevelKey;

    /** 品牌 */
    @Excel(name = "品牌",sort=15)
    private String brandName;


    /** 商品名称 */
    @Excel(name = "商品名称",sort=20)
    private String materialName;

    /** 包装规格 */
    @Excel(name = "包装规格",sort=40)
    private String materialInventorySpec;

    /** A价控价 */
    @Excel(name = "A价控价",sort=50)
    private BigDecimal aPriceControl;

    /** 大促等级字典type */
    //@Excel(name = "大促等级字典type")
    private String promotionLevelValue;

    /** 大促等级name */
    @Excel(name = "大促等级",sort=30)
    private String promotionLevelName;


    /** 大促等级控价 */
    @Excel(name = "大促等级控价",sort=60)
    private BigDecimal promotionPriceControl;


    /** 超头单支控价 */
    @Excel(name = "超头单支控价",sort = 70)
    private BigDecimal supeHeadPriceControl;

    /** 非超头单支控价 */
    @Excel(name = "非超头单支控价",sort = 80)
    private BigDecimal notSupeHeadPriceControl;



    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    //@Excel(name = "品牌")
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

    /** 预留字段5 */
    private String materialNameTy;

    /** 最小生产单位 */
    private BigDecimal minNumber;



    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setMaterialCode(String materialCode) 
    {
        this.materialCode = materialCode;
    }

    public String getMaterialCode() 
    {
        return materialCode;
    }

    public void setPromotionLevelKey(String promotionLevelKey) 
    {
        this.promotionLevelKey = promotionLevelKey;
    }

    public String getPromotionLevelKey() 
    {
        return promotionLevelKey;
    }

    public void setMaterialName(String materialName) 
    {
        this.materialName = materialName;
    }

    public String getMaterialName() 
    {
        return materialName;
    }

    public void setMaterialInventorySpec(String materialInventorySpec) 
    {
        this.materialInventorySpec = materialInventorySpec;
    }

    public String getMaterialInventorySpec() 
    {
        return materialInventorySpec;
    }

    public void setaPriceControl(BigDecimal aPriceControl) 
    {
        this.aPriceControl = aPriceControl;
    }

    public BigDecimal getaPriceControl() 
    {
        return aPriceControl;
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

    public void setPromotionPriceControl(BigDecimal promotionPriceControl) 
    {
        this.promotionPriceControl = promotionPriceControl;
    }

    public BigDecimal getPromotionPriceControl() 
    {
        return promotionPriceControl;
    }

    public void setSupeHeadPriceControl(BigDecimal supeHeadPriceControl) 
    {
        this.supeHeadPriceControl = supeHeadPriceControl;
    }

    public BigDecimal getSupeHeadPriceControl() 
    {
        return supeHeadPriceControl;
    }

    public void setNotSupeHeadPriceControl(BigDecimal notSupeHeadPriceControl) 
    {
        this.notSupeHeadPriceControl = notSupeHeadPriceControl;
    }

    public BigDecimal getNotSupeHeadPriceControl() 
    {
        return notSupeHeadPriceControl;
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


    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getDef5()
    {
        return def5;
    }

    public String getMaterialNameTy() {
        return materialNameTy;
    }

    public void setMaterialNameTy(String materialNameTy) {
        this.materialNameTy = materialNameTy;
    }


    public BigDecimal getMinNumber() {
        return minNumber;
    }

    public void setMinNumber(BigDecimal minNumber) {
        this.minNumber = minNumber;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("materialCode", getMaterialCode())
            .append("brandName", getBrandName())
            .append("promotionLevelKey", getPromotionLevelKey())
            .append("materialName", getMaterialName())
            .append("materialInventorySpec", getMaterialInventorySpec())
            .append("aPriceControl", getaPriceControl())
            .append("promotionLevelValue", getPromotionLevelValue())
            .append("promotionLevelName", getPromotionLevelName())
            .append("promotionPriceControl", getPromotionPriceControl())
            .append("supeHeadPriceControl", getSupeHeadPriceControl())
            .append("notSupeHeadPriceControl", getNotSupeHeadPriceControl())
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
