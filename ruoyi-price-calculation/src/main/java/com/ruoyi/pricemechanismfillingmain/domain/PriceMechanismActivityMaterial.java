package com.ruoyi.pricemechanismfillingmain.domain;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.FieldPermission;
import com.ruoyi.common.core.domain.BaseEntity;

import java.math.BigDecimal;

public class PriceMechanismActivityMaterial extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 机制活动商品表-主键ID */
    private String id;

    /** 机制活动表-主键ID（外键） */
    @Excel(name = "机制活动表-主键ID（外键）")
    private String activityId;

    /** 货品编号 */
    @Excel(name = "货品编号")
    private String materialCode;

    /** 货品名称 */
    @Excel(name = "货品名称")
    @FieldPermission({"system:common:api","system:common1:api2"})
    private String materialName;

    /** 品牌 */
    @Excel(name = "品牌")
    private String materialBrand;

    /** 规格 */
    @Excel(name = "规格")
    private String materialSpecification;

    /** 价格 */
    @Excel(name = "价格")
    private BigDecimal materialPrice;

    /** 数量 */
    @Excel(name = "数量")
    private Integer materialNum;

    /** 产品性质key（0:主品 1:赠品 2:秒杀品） */
    @Excel(name = "产品性质key（0:主品 1:赠品 2:秒杀品）")
    private String materialPropertiesKey;

    /** 产品性质字典类型 */
    @Excel(name = "产品性质字典类型")
    private String materialPropertiesType;

    /** 产品性质名称 */
    @Excel(name = "产品性质名称")
    private String materialPropertiesName;

    /** 零售总价 */
    @Excel(name = "零售总价")
    private BigDecimal retailTotalPrice;

    /** 删除标志（0代表存在 1代表删除） */
    @Excel(name = "删除标志（0代表存在 1代表删除）")
    private Integer delFlag;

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

    private BigDecimal promotionPriceControl;

    public BigDecimal getPromotionPriceControl() {
        return promotionPriceControl;
    }

    public void setPromotionPriceControl(BigDecimal promotionPriceControl) {
        this.promotionPriceControl = promotionPriceControl;
    }

    private String promotionLevelName;

    public String getPromotionLevelName() {
        return promotionLevelName;
    }

    public void setPromotionLevelName(String promotionLevelName) {
        this.promotionLevelName = promotionLevelName;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getActivityId() {
        return activityId;
    }

    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    @FieldPermission({"system:common:api","system:common1:api2"})
    public String getMaterialName() {
        return materialName;
    }

    @FieldPermission({"system:common:api","system:common1:api2"})
    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }


    public String getMaterialBrand() {
        return materialBrand;
    }

    public void setMaterialBrand(String materialBrand) {
        this.materialBrand = materialBrand;
    }

    public String getMaterialSpecification() {
        return materialSpecification;
    }

    public void setMaterialSpecification(String materialSpecification) {
        this.materialSpecification = materialSpecification;
    }

    public BigDecimal getMaterialPrice() {
        return materialPrice;
    }

    public void setMaterialPrice(BigDecimal materialPrice) {
        this.materialPrice = materialPrice;
    }

    public Integer getMaterialNum() {
        return materialNum;
    }

    public void setMaterialNum(Integer materialNum) {
        this.materialNum = materialNum;
    }

    public String getMaterialPropertiesKey() {
        return materialPropertiesKey;
    }

    public void setMaterialPropertiesKey(String materialPropertiesKey) {
        this.materialPropertiesKey = materialPropertiesKey;
    }

    public String getMaterialPropertiesType() {
        return materialPropertiesType;
    }

    public void setMaterialPropertiesType(String materialPropertiesType) {
        this.materialPropertiesType = materialPropertiesType;
    }

    public String getMaterialPropertiesName() {
        return materialPropertiesName;
    }

    public void setMaterialPropertiesName(String materialPropertiesName) {
        this.materialPropertiesName = materialPropertiesName;
    }

    public BigDecimal getRetailTotalPrice() {
        return retailTotalPrice;
    }

    public void setRetailTotalPrice(BigDecimal retailTotalPrice) {
        this.retailTotalPrice = retailTotalPrice;
    }

    public String getDef1() {
        return def1;
    }

    public void setDef1(String def1) {
        this.def1 = def1;
    }

    public String getDef2() {
        return def2;
    }

    public void setDef2(String def2) {
        this.def2 = def2;
    }

    public String getDef3() {
        return def3;
    }

    public void setDef3(String def3) {
        this.def3 = def3;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }
}
