package com.ruoyi.pricecontractfreegift.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 赠品价值清单对象 price_contract_free_gift
 * 
 * @author ruoyi
 * @date 2025-10-16
 */
public class PriceContractFreeGift extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 自增主键ID */
    private Long id;

    /** 客户编码 */
    @Excel(name = "客户编码")
    private String customerCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 产品分类（妆/械） */
    @Excel(name = "产品分类")
    private String productCategory;

    /** 产品69码 */
    @Excel(name = "产品69码")
    private String productBarcode;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 产品规格 */
    @Excel(name = "产品规格")
    private String productSpec;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal retailPrice;

    /** 赠品价值 */
    @Excel(name = "赠品价值")
    private BigDecimal price;

    /** 折扣率（赠品价值/retail_price） */
    @Excel(name = "折扣率")
    private BigDecimal discountRate;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
//    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
//    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
//    @Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
//    @Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
//    @Excel(name = "预留字段5")
    private String def5;

    /** 预留字段6 */
//    @Excel(name = "预留字段6")
    private String def6;

    /** 预留字段7 */
//    @Excel(name = "预留字段7")
    private String def7;

    /** 预留字段8 */
//    @Excel(name = "预留字段8")
    private String def8;

    /** 预留字段9 */
//    @Excel(name = "预留字段9")
    private String def9;

    /** 预留字段10 */
//    @Excel(name = "预留字段10")
    private String def10;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setCustomerCode(String customerCode) 
    {
        this.customerCode = customerCode;
    }

    public String getCustomerCode() 
    {
        return customerCode;
    }

    public void setCustomerName(String customerName) 
    {
        this.customerName = customerName;
    }

    public String getCustomerName() 
    {
        return customerName;
    }

    public void setProductCategory(String productCategory) 
    {
        this.productCategory = productCategory;
    }

    public String getProductCategory() 
    {
        return productCategory;
    }

    public void setProductBarcode(String productBarcode) 
    {
        this.productBarcode = productBarcode;
    }

    public String getProductBarcode() 
    {
        return productBarcode;
    }

    public void setProductName(String productName) 
    {
        this.productName = productName;
    }

    public String getProductName() 
    {
        return productName;
    }

    public void setProductSpec(String productSpec) 
    {
        this.productSpec = productSpec;
    }

    public String getProductSpec() 
    {
        return productSpec;
    }

    public void setRetailPrice(BigDecimal retailPrice) 
    {
        this.retailPrice = retailPrice;
    }

    public BigDecimal getRetailPrice() 
    {
        return retailPrice;
    }

    public void setPrice(BigDecimal price) 
    {
        this.price = price;
    }

    public BigDecimal getPrice() 
    {
        return price;
    }

    public void setDiscountRate(BigDecimal discountRate) 
    {
        this.discountRate = discountRate;
    }

    public BigDecimal getDiscountRate() 
    {
        return discountRate;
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

    public void setDef6(String def6) 
    {
        this.def6 = def6;
    }

    public String getDef6() 
    {
        return def6;
    }

    public void setDef7(String def7) 
    {
        this.def7 = def7;
    }

    public String getDef7() 
    {
        return def7;
    }

    public void setDef8(String def8) 
    {
        this.def8 = def8;
    }

    public String getDef8() 
    {
        return def8;
    }

    public void setDef9(String def9) 
    {
        this.def9 = def9;
    }

    public String getDef9() 
    {
        return def9;
    }

    public void setDef10(String def10) 
    {
        this.def10 = def10;
    }

    public String getDef10() 
    {
        return def10;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("customerCode", getCustomerCode())
            .append("customerName", getCustomerName())
            .append("productCategory", getProductCategory())
            .append("productBarcode", getProductBarcode())
            .append("productName", getProductName())
            .append("productSpec", getProductSpec())
            .append("retailPrice", getRetailPrice())
            .append("price", getPrice())
            .append("discountRate", getDiscountRate())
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
            .append("def6", getDef6())
            .append("def7", getDef7())
            .append("def8", getDef8())
            .append("def9", getDef9())
            .append("def10", getDef10())
            .toString();
    }
}
