package com.ruoyi.materialarchive.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;

/**
 * 物料档案对象 material_archive
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
public class MaterialArchive extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "主键ID")
    private Long id;

    /** 存货主体 */
//    @Excel(name = "存货主体")
    private String inventorySubject;

    /** 存货编码 */
    @Excel(name = "存货编码")
    private String inventoryCode;

    /** 存货名称 */
    @Excel(name = "存货名称")
    private String inventoryName;

    /** 存货简称 */
    @Excel(name = "存货简称")
    private String inventoryShortName;

    /** 存货规格 */
    @Excel(name = "存货规格")
    private String inventorySpec;

    /** 品牌 */
    @Excel(name = "品牌")
    private String brand;

    /** 产品 */
    @Excel(name = "产品")
    private String product;

    /** 单价 */
    @Excel(name = "单价")
    private BigDecimal unitPrice;

    /** 存货成本 */
    @Excel(name = "存货成本")
    private BigDecimal inventoryCost;

//    @Excel(name = "品牌键")
    private String brandKey;

    /** 税率(%) */
    @Excel(name = "税率(%)")
    private BigDecimal taxRate;

    private Integer delFlag;


    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

    public String getBrandKey() {
        return brandKey;
    }

    public void setBrandKey(String brandKey) {
        this.brandKey = brandKey;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setInventorySubject(String inventorySubject) 
    {
        this.inventorySubject = inventorySubject;
    }

    public String getInventorySubject() 
    {
        return inventorySubject;
    }

    public void setInventoryCode(String inventoryCode) 
    {
        this.inventoryCode = inventoryCode;
    }

    public String getInventoryCode() 
    {
        return inventoryCode;
    }

    public void setInventoryName(String inventoryName) 
    {
        this.inventoryName = inventoryName;
    }

    public String getInventoryName() 
    {
        return inventoryName;
    }

    public void setInventoryShortName(String inventoryShortName) 
    {
        this.inventoryShortName = inventoryShortName;
    }

    public String getInventoryShortName() 
    {
        return inventoryShortName;
    }

    public void setInventorySpec(String inventorySpec) 
    {
        this.inventorySpec = inventorySpec;
    }

    public String getInventorySpec() 
    {
        return inventorySpec;
    }

    public void setBrand(String brand) 
    {
        this.brand = brand;
    }

    public String getBrand() 
    {
        return brand;
    }

    public void setProduct(String product) 
    {
        this.product = product;
    }

    public String getProduct() 
    {
        return product;
    }

    public void setUnitPrice(BigDecimal unitPrice) 
    {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getUnitPrice() 
    {
        return unitPrice;
    }

    public void setInventoryCost(BigDecimal inventoryCost) 
    {
        this.inventoryCost = inventoryCost;
    }

    public BigDecimal getInventoryCost() 
    {
        return inventoryCost;
    }

    public void setTaxRate(BigDecimal taxRate) 
    {
        this.taxRate = taxRate;
    }

    public BigDecimal getTaxRate() 
    {
        return taxRate;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("inventorySubject", getInventorySubject())
            .append("inventoryCode", getInventoryCode())
            .append("inventoryName", getInventoryName())
            .append("inventoryShortName", getInventoryShortName())
            .append("inventorySpec", getInventorySpec())
            .append("brand", getBrand())
            .append("product", getProduct())
            .append("unitPrice", getUnitPrice())
            .append("inventoryCost", getInventoryCost())
            .append("taxRate", getTaxRate())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
