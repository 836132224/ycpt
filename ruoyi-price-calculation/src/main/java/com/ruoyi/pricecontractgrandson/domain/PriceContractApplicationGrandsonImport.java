package com.ruoyi.pricecontractgrandson.domain;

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
public class PriceContractApplicationGrandsonImport extends BaseEntity
{

    /** 机制标识 **/
    @Excel(name = "机制标识")
    private String mechanismMark;

    /** 产品编码 */
    @Excel(name = "物料编码", type = Excel.Type.IMPORT)
    private String productCode;

    /** 产品名称 */
    @Excel(name = "物料名称", type = Excel.Type.IMPORT)
    private String productName;

    /** 产品规格 */
    @Excel(name = "产品规格", type = Excel.Type.IMPORT)
    private String productSpec;

    /** 产品性质 */
     @Excel(name = "产品性质",dictType = "price_contract_product_nature")
    private String productNature;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal retailPrice;

    /** 数量 */
    @Excel(name = "数量", type = Excel.Type.IMPORT)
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




    /** 子表-合同价格申请商品明细集合 */
    private List<PriceContractApplicationGrandsonImport> priceContractApplicationGrandsons;

    /** 产品统一标准名称 */
    private String materialNameTy;

    /** 最小生产单位 */
    private BigDecimal minNumber;

    /** 库存成本 */
    private BigDecimal inventoryCost;




    public String getMechanismMark() {
        return mechanismMark;
    }

    public void setMechanismMark(String mechanismMark) {
        this.mechanismMark = mechanismMark;
    }

    public BigDecimal getInventoryCost() {
        return inventoryCost;
    }

    public void setInventoryCost(BigDecimal inventoryCost) {
        this.inventoryCost = inventoryCost;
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


    public List<PriceContractApplicationGrandsonImport> getPriceContractApplicationGrandsons() {
        return priceContractApplicationGrandsons;
    }

    public void setPriceContractApplicationGrandsons(List<PriceContractApplicationGrandsonImport> priceContractApplicationGrandsons) {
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
            .toString();
    }
}
