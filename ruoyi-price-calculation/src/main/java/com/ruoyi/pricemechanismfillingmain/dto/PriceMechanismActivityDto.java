package com.ruoyi.pricemechanismfillingmain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

//@Data
//@AllArgsConstructor
//@NoArgsConstructor
public class PriceMechanismActivityDto {

    private String id;

    /** 机制活动名称 */
    @Excel(name = "机制活动名称")
    private String activityName;

    /** 页面标价 */
    @Excel(name = "页面标价")
    private BigDecimal pagePrice;

    /** 机制直播价 */
    @Excel(name = "机制直播价")
    private BigDecimal livePrice;

    /** 机制有效期状态（0:长期 1:定期） */
    @Excel(name = "机制有效期状态（0:长期 1:定期）")
    private Integer activityType;

    /** 机制类型(0：达播；1：自营) */
    @Excel(name = "机制类型(0：达播；1：自营)")
    private Integer mechanismType;

    /** 机制开始时间 */
    @Excel(name = "机制开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date activityStartTime;

    /** 机制结束时间 */
    @Excel(name = "机制结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date activityEndTime;


    /** 活动：跨店满 */
    @Excel(name = "活动：跨店满")
    private BigDecimal activityCrossStoreFull;

    /** 活动：跨店减 */
    @Excel(name = "活动：跨店减")
    private BigDecimal activityCrossStoreReduction;

    /** 活动：优惠券 */
    @Excel(name = "活动：优惠券")
    private BigDecimal activityCoupon;

    /** 活动：红包 */
    @Excel(name = "活动：红包")
    private BigDecimal activityRedEnvelope;

    /** 是88vip（0: 是 1:否） */
    @Excel(name = "是88vip（0: 是 1:否）")
    private Integer has88vip;

    /** 活动：购物金冲 */
    @Excel(name = "活动：购物金冲")
    private BigDecimal activityShoppingGoldRecharge;

    /** 活动：购物金得 */
    @Excel(name = "活动：购物金得")
    private BigDecimal activityShoppingGoldEarned;

    /** 零售总价 */
    @Excel(name = "零售总价")
    private BigDecimal retailTotalPrice;

    /** 套装折扣率 */
    @Excel(name = "套装折扣率")
    private BigDecimal packageDiscountRate;

    /** 顾客最低到手价 */
    @Excel(name = "顾客最低到手价")
    private BigDecimal minPurchasePrice;

    /** 直播价税后收入 */
    @Excel(name = "直播价税后收入")
    private BigDecimal liveStreamingRevenueAfterTax;

    /** 直播价最终评定结果 */
    @Excel(name = "直播价最终评定结果")
    private String liveFinalEvaluationResult;

    /** 最低价税后收入 */
    @Excel(name = "最低价税后收入")
    private BigDecimal lowestPostTaxIncome;

    /** 最低价最终评定结果 */
    @Excel(name = "最低价最终评定结果")
    private String lowestFinalEvaluationResult;

    /**
     * 是否有活动（0-有，1-无）
     */
    private String type;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
    @Excel(name = "预留字段2")
    private String def2;


    /** 产品形态  */
    @Excel(name = "预留字段3")
    private String def3;

    private String def4;

    private String def5;



    /** 活动详情(来源实际活动拼接) */
    @Excel(name = "活动详情(来源实际活动拼接)")
    private String activityDetails;

    public String getActivityDetails() {
        return activityDetails;
    }

    public void setActivityDetails(String activityDetails) {
        this.activityDetails = activityDetails;
    }

    /**
     * 二手价控制
     */
    private String secondHandStatus;

    /**
     * A价控制
     */
    private String aPriceStatus;

    /**
     * 单支核算
     */
    private String singlePriceStatus;

    private String single1PriceStatus;

    public String getSingle1PriceStatus() {
        return single1PriceStatus;
    }

    public void setSingle1PriceStatus(String single1PriceStatus) {
        this.single1PriceStatus = single1PriceStatus;
    }

    /** 机制货品列表 */
    private List<PriceMechanismActivityMaterialDto> materials;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public BigDecimal getPagePrice() {
        return pagePrice;
    }

    public void setPagePrice(BigDecimal pagePrice) {
        this.pagePrice = pagePrice;
    }

    public BigDecimal getLivePrice() {
        return livePrice;
    }

    public void setLivePrice(BigDecimal livePrice) {
        this.livePrice = livePrice;
    }

    public Integer getActivityType() {
        return activityType;
    }

    public void setActivityType(Integer activityType) {
        this.activityType = activityType;
    }

    public Integer getMechanismType() {
        return mechanismType;
    }

    public void setMechanismType(Integer mechanismType) {
        this.mechanismType = mechanismType;
    }

    public Date getActivityStartTime() {
        return activityStartTime;
    }

    public void setActivityStartTime(Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    public Date getActivityEndTime() {
        return activityEndTime;
    }

    public void setActivityEndTime(Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    public BigDecimal getActivityCrossStoreFull() {
        return activityCrossStoreFull;
    }

    public void setActivityCrossStoreFull(BigDecimal activityCrossStoreFull) {
        this.activityCrossStoreFull = activityCrossStoreFull;
    }

    public BigDecimal getActivityCrossStoreReduction() {
        return activityCrossStoreReduction;
    }

    public void setActivityCrossStoreReduction(BigDecimal activityCrossStoreReduction) {
        this.activityCrossStoreReduction = activityCrossStoreReduction;
    }

    public BigDecimal getActivityCoupon() {
        return activityCoupon;
    }

    public void setActivityCoupon(BigDecimal activityCoupon) {
        this.activityCoupon = activityCoupon;
    }

    public BigDecimal getActivityRedEnvelope() {
        return activityRedEnvelope;
    }

    public void setActivityRedEnvelope(BigDecimal activityRedEnvelope) {
        this.activityRedEnvelope = activityRedEnvelope;
    }

    public Integer getHas88vip() {
        return has88vip;
    }

    public void setHas88vip(Integer has88vip) {
        this.has88vip = has88vip;
    }

    public BigDecimal getActivityShoppingGoldRecharge() {
        return activityShoppingGoldRecharge;
    }

    public void setActivityShoppingGoldRecharge(BigDecimal activityShoppingGoldRecharge) {
        this.activityShoppingGoldRecharge = activityShoppingGoldRecharge;
    }

    public BigDecimal getActivityShoppingGoldEarned() {
        return activityShoppingGoldEarned;
    }

    public void setActivityShoppingGoldEarned(BigDecimal activityShoppingGoldEarned) {
        this.activityShoppingGoldEarned = activityShoppingGoldEarned;
    }

    public BigDecimal getRetailTotalPrice() {
        return retailTotalPrice;
    }

    public void setRetailTotalPrice(BigDecimal retailTotalPrice) {
        this.retailTotalPrice = retailTotalPrice;
    }

    public BigDecimal getPackageDiscountRate() {
        return packageDiscountRate;
    }

    public void setPackageDiscountRate(BigDecimal packageDiscountRate) {
        this.packageDiscountRate = packageDiscountRate;
    }

    public BigDecimal getMinPurchasePrice() {
        return minPurchasePrice;
    }

    public void setMinPurchasePrice(BigDecimal minPurchasePrice) {
        this.minPurchasePrice = minPurchasePrice;
    }

    public BigDecimal getLiveStreamingRevenueAfterTax() {
        return liveStreamingRevenueAfterTax;
    }

    public void setLiveStreamingRevenueAfterTax(BigDecimal liveStreamingRevenueAfterTax) {
        this.liveStreamingRevenueAfterTax = liveStreamingRevenueAfterTax;
    }

    public String getLiveFinalEvaluationResult() {
        return liveFinalEvaluationResult;
    }

    public void setLiveFinalEvaluationResult(String liveFinalEvaluationResult) {
        this.liveFinalEvaluationResult = liveFinalEvaluationResult;
    }

    public BigDecimal getLowestPostTaxIncome() {
        return lowestPostTaxIncome;
    }

    public void setLowestPostTaxIncome(BigDecimal lowestPostTaxIncome) {
        this.lowestPostTaxIncome = lowestPostTaxIncome;
    }

    public String getLowestFinalEvaluationResult() {
        return lowestFinalEvaluationResult;
    }

    public void setLowestFinalEvaluationResult(String lowestFinalEvaluationResult) {
        this.lowestFinalEvaluationResult = lowestFinalEvaluationResult;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getSecondHandStatus() {
        return secondHandStatus;
    }

    public void setSecondHandStatus(String secondHandStatus) {
        this.secondHandStatus = secondHandStatus;
    }

    public String getaPriceStatus() {
        return aPriceStatus;
    }

    public void setaPriceStatus(String aPriceStatus) {
        this.aPriceStatus = aPriceStatus;
    }

    public String getSinglePriceStatus() {
        return singlePriceStatus;
    }

    public void setSinglePriceStatus(String singlePriceStatus) {
        this.singlePriceStatus = singlePriceStatus;
    }

    public List<PriceMechanismActivityMaterialDto> getMaterials() {
        return materials;
    }

    public void setMaterials(List<PriceMechanismActivityMaterialDto> materials) {
        this.materials = materials;
    }

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }
}
