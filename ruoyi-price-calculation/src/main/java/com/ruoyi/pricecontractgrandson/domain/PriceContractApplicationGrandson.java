package com.ruoyi.pricecontractgrandson.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;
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

    private String serialNum;

    /** 唯一ID */
    private String uniqueId;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // 如果不想序列化出去
    private List<Long> sonIdList; // 用于接收批量查询的SonId列表

    /** 合同价格商品明细表-主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    @Excel(name = "审批编号")
    private String approveNo;

    /** 合同价格子表-主键ID(外键) */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "机制ID")
    private Long sonId;

    @Excel(name = "机制名称")
    private String activityName;

    /** 预留字段4 */
    @Excel(name = "审批创建日期")
    private String def4;

    /** 预留字段5 */
    @Excel(name = "审批结束日期")
    private String def5;

    /** 最终评判结果 */
    @Excel(name = "审批状态",dictType = "approval_status")
    private String finalJudgmentResult;

    @Excel(name = "申请人")
    private String nickName;

    /** 申请部门名称 */
    @Excel(name = "申请部门")
    private String approveDeptName;

    /** 渠道 */
    @Excel(name = "渠道",dictType = "price_contract_channel")
    private String channel;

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
    @Excel(name = "产品性质", dictType = "price_contract_product_nature")
    private String productNature;

    @Excel(name = "货品类别",readConverterExp = "1=礼盒,2=单品")
    private String sonDef3;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal retailPrice;

    /** 数量 */
    @Excel(name = "数量")
    private BigDecimal quantity;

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
    @Excel(name = "申请单位供货折扣")
    private BigDecimal appliedSupplyDiscount;

    /** 终端销售区域 */
    @Excel(name = "终端销售区域", dictType = "price_contract_terminal_sales_area")
    private String terminalSalesArea;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 终端销售渠道 */
    @Excel(name = "终端销售渠道")
    private String terminalSalesChannel;



    /** 执行开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "执行开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date effectiveStartTime;

    /** 执行结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "执行结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date effectiveEndTime;


    /** 申请单位供货价 */
    @Excel(name = "申请供货价")
    private BigDecimal sonAppliedSupplyPrice;

    /** 申请供货折扣 */
    @Excel(name = "申请供货折扣率")
    private BigDecimal sonAppliedSupplyDiscount;

    /** 配赠类型 */
    @Excel(name = "配赠类型", dictType = "offline_gift_type")
    private String incentiveType;

    /** 配赠比例 */
    @Excel(name = "配赠比例")
    private BigDecimal incentiveRatio;

    /** 返利方式 */
    @Excel(name = "返利方式", dictType = "offline_rebate_method")
    private String rebateMethod;

    /** 返货比例 */
    @Excel(name = "返货比例")
    private BigDecimal rebateGoodsRatio;

    /** 返现金额 */
    @Excel(name = "返现金额")
    private BigDecimal rebateCashAmount;

    /** 申请终端销售政策 */
    @Excel(name = "申请终端销售政策")
    private String appliedTerminalPolicy;

    /** 供货底价 */
    @Excel(name = "供货底价")
    private BigDecimal supplyFloorPrice;

    /** 供货底价折扣率 */
    @Excel(name = "供货底价折扣率")
    private BigDecimal supplyFloorDiscountRate;

    /** 经销商毛保比例 */
    @Excel(name = "经销商毛保比例")
    private BigDecimal distributorGrossMarginGuarantee;

    /** 经销商毛保比例（原始值） */
    @Excel(name = "经销商毛保比例（原始值）")
    private BigDecimal distributorGrossMarginGuaranteeOriginal;

    /** 渠道商毛保比例 */
    @Excel(name = "渠道商毛保比例")
    private BigDecimal channelPartnerGrossMarginGuarantee;

    /** 渠道商毛保比例（原始值） */
    @Excel(name = "渠道商毛保比例（原始值）")
    private BigDecimal channelPartnerGrossMarginGuaranteeOriginal;

    /** 满足毛保要求的最低价格 */
    @Excel(name = "满足毛保要求的最低价格")
    private BigDecimal minPriceForGmg;

    /** 申请终端销售价-日常 */
    @Excel(name = "申请终端销售价-日常")
    private BigDecimal appliedDailyRetailPrice;

    /** 申请终端销售机制-日常 */
    @Excel(name = "申请终端销售机制-日常")
    private String appliedDailyMechanism;

    /** 申请终端销售价-大促 */
    @Excel(name = "申请终端销售价-大促")
    private BigDecimal appliedPromoRetailPrice;

    /** 申请终端销售机制-大促 */
    @Excel(name = "申请终端销售机制-大促")
    private String appliedPromoMechanism;



    /** A价评估结果 */
    @Excel(name = "A价评估结果",readConverterExp = "1=通过,2=不通过")
    private String priceAEvaluation;


    /** 二手价合计 */
    @Excel(name = "二手价合计")
    private BigDecimal secondHandPriceSum;


    /** 二手价评估结果 */
    @Excel(name = "二手价评估结果",dictType = "offline_result")
    private String secondHandPriceEvaluation;

    /** 毛利率 */
    @Excel(name = "毛利率")
    private BigDecimal grossMargin;

    /** 毛利率评估结果 */
    @Excel(name = "毛利率评估结果",dictType = "offline_result")
    private String grossMarginEvaluation;

    /** 合同价格主表-主键ID(外键) */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
//    @Excel(name = "合同价格主表-主键ID(外键)")
    private Long mainId;

    /** 合同价格商品明细表父ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
//    @Excel(name = "合同价格商品明细表父ID")
    private Long parentId;



    /** 库存总量 */
//    @Excel(name = "库存总量")
    private BigDecimal totalInventory;

    /** 目标销售量 */
//    @Excel(name = "目标销售量")
    private BigDecimal targetSalesVolume;


    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
//    @Excel(name = "机制名称")
    private String def1;

    /** 预留字段2 */
//    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
//    @Excel(name = "预留字段3")
    private String def3;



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

    /** 子表-合同价格申请商品明细集合 */
    private List<PriceContractApplicationGrandson> priceContractApplicationGrandsons;


    /** 产品统一标准名称 */
    private String materialNameTy;

    /** 最小生产单位 */
    private BigDecimal minNumber;

    /** 库存成本 */
    private BigDecimal inventoryCost;

    /** 年框货返比例 */
    private BigDecimal annualRebateRate;


    /**
     * 子表字段
     * @return
     */
    /** 业务场景 */
//    @Excel(name = "业务场景")
    private String businessScenario;

    /** 客户编码 */
//    @Excel(name = "客户编码")
    private String customerCode;


    /** 原供货价 */
//    @Excel(name = "原供货价")
    private BigDecimal sonOriginalSupplyPrice;

    /** 原供货折扣 */
//    @Excel(name = "原供货折扣率")
    private BigDecimal sonOriginalSupplyDiscount;

    /** 机制状态 （0-进行中，1-已通过，2-已拒绝） */
    @Excel(name = "机制审批结果",readConverterExp = "0=进行中,1=已通过,2=已拒绝")
    private String mechainsmStatus;


    /** 备注 */
//    @Excel(name = "备注")
    private String remarks;


    /**
     * 主表字段
     * @return
     */

    /** 申请部门ID */
//    @Excel(name = "申请部门ID" )
    private String approveDeptId;


    /** 业务背景 */
//    @Excel(name = "业务背景")
    private String businessBackground;

    private String sonDef1;

    private String mainDef1;

    private String mainDef2;

    private String mainDef3;

    private String mainDef4;

    private String mainDef5;

    public String getSonDef3() {
        return sonDef3;
    }

    public void setSonDef3(String sonDef3) {
        this.sonDef3 = sonDef3;
    }

    public String getMechainsmStatus() {
        return mechainsmStatus;
    }

    public void setMechainsmStatus(String mechainsmStatus) {
        this.mechainsmStatus = mechainsmStatus;
    }

    public BigDecimal getDistributorGrossMarginGuaranteeOriginal() {
        return distributorGrossMarginGuaranteeOriginal;
    }

    public void setDistributorGrossMarginGuaranteeOriginal(BigDecimal distributorGrossMarginGuaranteeOriginal) {
        this.distributorGrossMarginGuaranteeOriginal = distributorGrossMarginGuaranteeOriginal;
    }

    public BigDecimal getChannelPartnerGrossMarginGuaranteeOriginal() {
        return channelPartnerGrossMarginGuaranteeOriginal;
    }

    public void setChannelPartnerGrossMarginGuaranteeOriginal(BigDecimal channelPartnerGrossMarginGuaranteeOriginal) {
        this.channelPartnerGrossMarginGuaranteeOriginal = channelPartnerGrossMarginGuaranteeOriginal;
    }

    public BigDecimal getAnnualRebateRate() {
        return annualRebateRate;
    }

    public void setAnnualRebateRate(BigDecimal annualRebateRate) {
        this.annualRebateRate = annualRebateRate;
    }

    public String getSerialNum() {
        return serialNum;
    }

    public void setSerialNum(String serialNum) {
        this.serialNum = serialNum;
    }

    public List<Long> getSonIdList() {
        return sonIdList;
    }

    public void setSonIdList(List<Long> sonIdList) {
        this.sonIdList = sonIdList;
    }

    public String getSonDef1() {
        return sonDef1;
    }

    public void setSonDef1(String sonDef1) {
        this.sonDef1 = sonDef1;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public String getMainDef1() {
        return mainDef1;
    }

    public void setMainDef1(String mainDef1) {
        this.mainDef1 = mainDef1;
    }

    public String getMainDef2() {
        return mainDef2;
    }

    public void setMainDef2(String mainDef2) {
        this.mainDef2 = mainDef2;
    }

    public String getMainDef3() {
        return mainDef3;
    }

    public void setMainDef3(String mainDef3) {
        this.mainDef3 = mainDef3;
    }

    public String getMainDef4() {
        return mainDef4;
    }

    public void setMainDef4(String mainDef4) {
        this.mainDef4 = mainDef4;
    }

    public String getMainDef5() {
        return mainDef5;
    }

    public void setMainDef5(String mainDef5) {
        this.mainDef5 = mainDef5;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getApproveNo() {
        return approveNo;
    }

    public void setApproveNo(String approveNo) {
        this.approveNo = approveNo;
    }

    public String getApproveDeptId() {
        return approveDeptId;
    }

    public void setApproveDeptId(String approveDeptId) {
        this.approveDeptId = approveDeptId;
    }

    public String getApproveDeptName() {
        return approveDeptName;
    }

    public void setApproveDeptName(String approveDeptName) {
        this.approveDeptName = approveDeptName;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getTerminalSalesArea() {
        return terminalSalesArea;
    }

    public void setTerminalSalesArea(String terminalSalesArea) {
        this.terminalSalesArea = terminalSalesArea;
    }

    public String getBusinessBackground() {
        return businessBackground;
    }

    public void setBusinessBackground(String businessBackground) {
        this.businessBackground = businessBackground;
    }

    public String getFinalJudgmentResult() {
        return finalJudgmentResult;
    }

    public void setFinalJudgmentResult(String finalJudgmentResult) {
        this.finalJudgmentResult = finalJudgmentResult;
    }

    public String getBusinessScenario() {
        return businessScenario;
    }

    public void setBusinessScenario(String businessScenario) {
        this.businessScenario = businessScenario;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getTerminalSalesChannel() {
        return terminalSalesChannel;
    }

    public void setTerminalSalesChannel(String terminalSalesChannel) {
        this.terminalSalesChannel = terminalSalesChannel;
    }

    public BigDecimal getSonOriginalSupplyPrice() {
        return sonOriginalSupplyPrice;
    }

    public void setSonOriginalSupplyPrice(BigDecimal sonOriginalSupplyPrice) {
        this.sonOriginalSupplyPrice = sonOriginalSupplyPrice;
    }

    public BigDecimal getSonOriginalSupplyDiscount() {
        return sonOriginalSupplyDiscount;
    }

    public void setSonOriginalSupplyDiscount(BigDecimal sonOriginalSupplyDiscount) {
        this.sonOriginalSupplyDiscount = sonOriginalSupplyDiscount;
    }

    public BigDecimal getSonAppliedSupplyPrice() {
        return sonAppliedSupplyPrice;
    }

    public void setSonAppliedSupplyPrice(BigDecimal sonAppliedSupplyPrice) {
        this.sonAppliedSupplyPrice = sonAppliedSupplyPrice;
    }

    public BigDecimal getSonAppliedSupplyDiscount() {
        return sonAppliedSupplyDiscount;
    }

    public void setSonAppliedSupplyDiscount(BigDecimal sonAppliedSupplyDiscount) {
        this.sonAppliedSupplyDiscount = sonAppliedSupplyDiscount;
    }

    public String getIncentiveType() {
        return incentiveType;
    }

    public void setIncentiveType(String incentiveType) {
        this.incentiveType = incentiveType;
    }

    public BigDecimal getIncentiveRatio() {
        return incentiveRatio;
    }

    public void setIncentiveRatio(BigDecimal incentiveRatio) {
        this.incentiveRatio = incentiveRatio;
    }

    public String getRebateMethod() {
        return rebateMethod;
    }

    public void setRebateMethod(String rebateMethod) {
        this.rebateMethod = rebateMethod;
    }

    public BigDecimal getRebateGoodsRatio() {
        return rebateGoodsRatio;
    }

    public void setRebateGoodsRatio(BigDecimal rebateGoodsRatio) {
        this.rebateGoodsRatio = rebateGoodsRatio;
    }

    public BigDecimal getRebateCashAmount() {
        return rebateCashAmount;
    }

    public void setRebateCashAmount(BigDecimal rebateCashAmount) {
        this.rebateCashAmount = rebateCashAmount;
    }

    public String getAppliedTerminalPolicy() {
        return appliedTerminalPolicy;
    }

    public void setAppliedTerminalPolicy(String appliedTerminalPolicy) {
        this.appliedTerminalPolicy = appliedTerminalPolicy;
    }

    public BigDecimal getSupplyFloorPrice() {
        return supplyFloorPrice;
    }

    public void setSupplyFloorPrice(BigDecimal supplyFloorPrice) {
        this.supplyFloorPrice = supplyFloorPrice;
    }

    public BigDecimal getSupplyFloorDiscountRate() {
        return supplyFloorDiscountRate;
    }

    public void setSupplyFloorDiscountRate(BigDecimal supplyFloorDiscountRate) {
        this.supplyFloorDiscountRate = supplyFloorDiscountRate;
    }

    public BigDecimal getDistributorGrossMarginGuarantee() {
        return distributorGrossMarginGuarantee;
    }

    public void setDistributorGrossMarginGuarantee(BigDecimal distributorGrossMarginGuarantee) {
        this.distributorGrossMarginGuarantee = distributorGrossMarginGuarantee;
    }

    public BigDecimal getChannelPartnerGrossMarginGuarantee() {
        return channelPartnerGrossMarginGuarantee;
    }

    public void setChannelPartnerGrossMarginGuarantee(BigDecimal channelPartnerGrossMarginGuarantee) {
        this.channelPartnerGrossMarginGuarantee = channelPartnerGrossMarginGuarantee;
    }

    public BigDecimal getMinPriceForGmg() {
        return minPriceForGmg;
    }

    public void setMinPriceForGmg(BigDecimal minPriceForGmg) {
        this.minPriceForGmg = minPriceForGmg;
    }

    public BigDecimal getAppliedDailyRetailPrice() {
        return appliedDailyRetailPrice;
    }

    public void setAppliedDailyRetailPrice(BigDecimal appliedDailyRetailPrice) {
        this.appliedDailyRetailPrice = appliedDailyRetailPrice;
    }

    public String getAppliedDailyMechanism() {
        return appliedDailyMechanism;
    }

    public void setAppliedDailyMechanism(String appliedDailyMechanism) {
        this.appliedDailyMechanism = appliedDailyMechanism;
    }

    public BigDecimal getAppliedPromoRetailPrice() {
        return appliedPromoRetailPrice;
    }

    public void setAppliedPromoRetailPrice(BigDecimal appliedPromoRetailPrice) {
        this.appliedPromoRetailPrice = appliedPromoRetailPrice;
    }

    public String getAppliedPromoMechanism() {
        return appliedPromoMechanism;
    }

    public void setAppliedPromoMechanism(String appliedPromoMechanism) {
        this.appliedPromoMechanism = appliedPromoMechanism;
    }

    public Date getEffectiveStartTime() {
        return effectiveStartTime;
    }

    public void setEffectiveStartTime(Date effectiveStartTime) {
        this.effectiveStartTime = effectiveStartTime;
    }

    public Date getEffectiveEndTime() {
        return effectiveEndTime;
    }

    public void setEffectiveEndTime(Date effectiveEndTime) {
        this.effectiveEndTime = effectiveEndTime;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getPriceAEvaluation() {
        return priceAEvaluation;
    }

    public void setPriceAEvaluation(String priceAEvaluation) {
        this.priceAEvaluation = priceAEvaluation;
    }

    public BigDecimal getSecondHandPriceSum() {
        return secondHandPriceSum;
    }

    public void setSecondHandPriceSum(BigDecimal secondHandPriceSum) {
        this.secondHandPriceSum = secondHandPriceSum;
    }

    public String getSecondHandPriceEvaluation() {
        return secondHandPriceEvaluation;
    }

    public void setSecondHandPriceEvaluation(String secondHandPriceEvaluation) {
        this.secondHandPriceEvaluation = secondHandPriceEvaluation;
    }

    public BigDecimal getGrossMargin() {
        return grossMargin;
    }

    public void setGrossMargin(BigDecimal grossMargin) {
        this.grossMargin = grossMargin;
    }

    public String getGrossMarginEvaluation() {
        return grossMarginEvaluation;
    }

    public void setGrossMarginEvaluation(String grossMarginEvaluation) {
        this.grossMarginEvaluation = grossMarginEvaluation;
    }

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
