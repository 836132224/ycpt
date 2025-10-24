package com.ruoyi.pricecontractgrandson.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.List;

/**
 * 合同价格申请商品明细对象 price_contract_application_grandson
 * 
 * @author 殷瑜泰
 * @date 2025-10-20
 */
public class PriceContractApplicationGrandson extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 唯一ID */
    private String uniqueId;

    /** 合同价格商品明细表-主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 合同价格子表-主键ID(外键) */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "合同价格子表-主键ID(外键)")
    private Long sonId;

    /** 合同价格主表-主键ID(外键) */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "合同价格主表-主键ID(外键)")
    private Long mainId;

    /** 合同价格商品明细表父ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "合同价格商品明细表父ID")
    private Long parentId;

    /** 产品编码 */
    @Excel(name = "产品编码")
    private String productCode;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 产品规格 */
    @Excel(name = "产品规格")
    private String productSpec;

    /** 产品性质 */
    @Excel(name = "产品性质")
    private String productNature;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal retailPrice;

    /** 数量 */
    @Excel(name = "数量")
    private BigDecimal quantity;

    /** 库存总量 */
    @Excel(name = "库存总量")
    private BigDecimal totalInventory;

    /** 目标销售量 */
    @Excel(name = "目标销售量")
    private BigDecimal targetSalesVolume;

    /** A价 */
    @Excel(name = "A价")
    private BigDecimal priceA;

    /** 二手价 */
    @Excel(name = "二手价")
    private BigDecimal secondHandPrice;

    /** 原供货价 */
    @Excel(name = "原供货价")
    private BigDecimal originalSupplyPrice;

    /** 原供货折扣 */
    @Excel(name = "原供货折扣")
    private BigDecimal originalSupplyDiscount;

    /** 申请单位供货价 */
    @Excel(name = "申请单位供货价")
    private BigDecimal appliedSupplyPrice;

    /** 申请供货折扣 */
    @Excel(name = "申请供货折扣")
    private BigDecimal appliedSupplyDiscount;


    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
    @Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
    @Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
    @Excel(name = "预留字段5")
    private String def5;

    /** 预留字段6 */
    @Excel(name = "预留字段6")
    private String def6;

    /** 预留字段7 */
    @Excel(name = "预留字段7")
    private String def7;

    /** 预留字段8 */
    @Excel(name = "预留字段8")
    private String def8;

    /** 预留字段9 */
    @Excel(name = "预留字段9")
    private String def9;

    /** 预留字段10 */
    @Excel(name = "预留字段10")
    private String def10;

    /** 子表-合同价格申请商品明细集合 */
    private List<PriceContractApplicationGrandson> priceContractApplicationGrandsons;


    /** 产品统一标准名称 */
    private String materialNameTy;

    /** 最小生产单位 */
    private BigDecimal minNumber;

    /** 库存成本 */
    private BigDecimal inventoryCost;


    public BigDecimal getInventoryCost() {
        return inventoryCost;
    }

    public void setInventoryCost(BigDecimal inventoryCost) {
        this.inventoryCost = inventoryCost;
    }

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setSonId(Long sonId) 
    {
        this.sonId = sonId;
    }

    public Long getSonId() 
    {
        return sonId;
    }

    public void setMainId(Long mainId) 
    {
        this.mainId = mainId;
    }

    public Long getMainId() 
    {
        return mainId;
    }

    public void setParentId(Long parentId) 
    {
        this.parentId = parentId;
    }

    public Long getParentId() 
    {
        return parentId;
    }

    public void setProductCode(String productCode) 
    {
        this.productCode = productCode;
    }

    public String getProductCode() 
    {
        return productCode;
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

    public void setProductNature(String productNature) 
    {
        this.productNature = productNature;
    }

    public String getProductNature() 
    {
        return productNature;
    }

    public void setRetailPrice(BigDecimal retailPrice) 
    {
        this.retailPrice = retailPrice;
    }

    public BigDecimal getRetailPrice() 
    {
        return retailPrice;
    }

    public void setQuantity(BigDecimal quantity) 
    {
        this.quantity = quantity;
    }

    public BigDecimal getQuantity() 
    {
        return quantity;
    }

    public void setTotalInventory(BigDecimal totalInventory) 
    {
        this.totalInventory = totalInventory;
    }

    public BigDecimal getTotalInventory() 
    {
        return totalInventory;
    }

    public void setTargetSalesVolume(BigDecimal targetSalesVolume) 
    {
        this.targetSalesVolume = targetSalesVolume;
    }

    public BigDecimal getTargetSalesVolume() 
    {
        return targetSalesVolume;
    }

    public void setPriceA(BigDecimal priceA) 
    {
        this.priceA = priceA;
    }

    public BigDecimal getPriceA() 
    {
        return priceA;
    }

    public void setSecondHandPrice(BigDecimal secondHandPrice) 
    {
        this.secondHandPrice = secondHandPrice;
    }

    public BigDecimal getSecondHandPrice() 
    {
        return secondHandPrice;
    }


    public BigDecimal getOriginalSupplyPrice() {
        return originalSupplyPrice;
    }

    public void setOriginalSupplyPrice(BigDecimal originalSupplyPrice) {
        this.originalSupplyPrice = originalSupplyPrice;
    }

    public BigDecimal getOriginalSupplyDiscount() {
        return originalSupplyDiscount;
    }

    public void setOriginalSupplyDiscount(BigDecimal originalSupplyDiscount) {
        this.originalSupplyDiscount = originalSupplyDiscount;
    }

    public BigDecimal getAppliedSupplyPrice() {
        return appliedSupplyPrice;
    }

    public void setAppliedSupplyPrice(BigDecimal appliedSupplyPrice) {
        this.appliedSupplyPrice = appliedSupplyPrice;
    }

    public BigDecimal getAppliedSupplyDiscount() {
        return appliedSupplyDiscount;
    }

    public void setAppliedSupplyDiscount(BigDecimal appliedSupplyDiscount) {
        this.appliedSupplyDiscount = appliedSupplyDiscount;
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

    public List<PriceContractApplicationGrandson> getPriceContractApplicationGrandsons() {
        return priceContractApplicationGrandsons;
    }

    public void setPriceContractApplicationGrandsons(List<PriceContractApplicationGrandson> priceContractApplicationGrandsons) {
        this.priceContractApplicationGrandsons = priceContractApplicationGrandsons;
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
            .append("sonId", getSonId())
            .append("mainId", getMainId())
            .append("parentId", getParentId())
            .append("productCode", getProductCode())
            .append("productName", getProductName())
            .append("productSpec", getProductSpec())
            .append("productNature", getProductNature())
            .append("retailPrice", getRetailPrice())
            .append("quantity", getQuantity())
            .append("totalInventory", getTotalInventory())
            .append("targetSalesVolume", getTargetSalesVolume())
            .append("priceA", getPriceA())
            .append("secondHandPrice", getSecondHandPrice())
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
