package com.ruoyi.pricecontractson.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandsonImport;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 合同价格申请子对象 price_contract_application_son
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
public class PriceContractApplicationSonImport extends BaseEntity
{
    private static final long serialVersionUID = 1L;


    /** 机制标识 **/
    @Excel(name = "机制标识")
    private String mechanismMark;

    /** 客户编码 */
    @Excel(name = "客户编码")
    private String customerCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 终端销售渠道 */
    @Excel(name = "终端销售渠道")
    private String terminalSalesChannel;

    /** 返利方式 */
    @Excel(name = "返利方式",dictType = "offline_rebate_method")
    private String rebateMethod;

    /** 返货比例 */
    @Excel(name = "返货比例(%)")
    private BigDecimal rebateGoodsRatio;

    /** 年框货返比例 */
    @Excel(name = "年框货返比例(%)")
    private BigDecimal annualRebateRate;


    /** 返现金额 */
    @Excel(name = "返现金额")
    private BigDecimal rebateCashAmount;

    /** 经销商毛保比例 */
    @Excel(name = "经销商毛保比例(%)")
    private BigDecimal distributorGrossMarginGuarantee;

    /** 渠道商毛保比例 */
    @Excel(name = "渠道商毛保比例(%)")
    private BigDecimal channelPartnerGrossMarginGuarantee;

    /** 申请终端销售价-日常 */
    @Excel(name = "申请终端销售价-日常")
    private BigDecimal appliedDailyRetailPrice;

    /** 申请终端销售价-大促 */
    @Excel(name = "申请终端销售价-大促")
    private BigDecimal appliedPromoRetailPrice;

    /** 申请终端销售机制-大促 */
    @Excel(name = "申请终端销售机制-大促")
    private String appliedPromoMechanism;

    /** 执行开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "执行开始时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date effectiveStartTime;

    /** 执行结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "执行结束时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date effectiveEndTime;

    /** 备注 */
    @Excel(name = "备注")
    private String remarks;


    /** 业务场景 */
    @Excel(name = "业务场景", dictType = "price_contract_business_scenario")
    private String businessScenario;

    /** 配赠类型 */
    @Excel(name = "配赠类型",dictType = "offline_gift_type")
    private String incentiveType;

    /** 配赠比例 */
    @Excel(name = "配赠比例(%)")
    private BigDecimal incentiveRatio;




    /** 子表-合同价格申请商品明细集合 */
    private List<PriceContractApplicationGrandsonImport> priceContractApplicationGrandsons;













    /** 合同主表-主键ID（外键） */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "合同主表-主键ID", readConverterExp = "外=键")
    private Long contractApplicationMainId;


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



    /** 申请终端销售政策 */
    @Excel(name = "申请终端销售政策")
    private String appliedTerminalPolicy;

    /** 供货底价 */
    @Excel(name = "供货底价")
    private BigDecimal supplyFloorPrice;

    /** 供货底价折扣率 */
    @Excel(name = "供货底价折扣率")
    private BigDecimal supplyFloorDiscountRate;


    /** 满足毛保要求的最低价格 */
    @Excel(name = "满足毛保要求的最低价格")
    private BigDecimal minPriceForGmg;



    /** 申请终端销售机制-日常 */
    @Excel(name = "申请终端销售机制-日常")
    private String appliedDailyMechanism;



    /** A价评估结果 */
    @Excel(name = "A价评估结果")
    private String priceAEvaluation;


    /** 二手价合计 */
    @Excel(name = "二手价合计")
    private BigDecimal secondHandPriceSum;


    /** 二手价评估结果 */
    @Excel(name = "二手价评估结果")
    private String secondHandPriceEvaluation;

    /** 毛利率 */
    @Excel(name = "毛利率")
    private BigDecimal grossMargin;

    /** 毛利率评估结果 */
    @Excel(name = "毛利率评估结果")
    private String grossMarginEvaluation;

    /** 最低价与二手价差额 */
    @Excel(name = "最低价与二手价差额",defaultValue = "0")
    private String def2;



    @Excel(name = "货品类别", readConverterExp = "1=礼盒,2=单品" )
    private String def3;


    private PriceApprovalLog priceApprovalLog;
    private  List<String> commentList;
    private  List<PriceApprovalLog> priceApprovalLogs;


    public String getDef3() {
        return def3;
    }
    public void setDef3(String def3) {
        this.def3 = def3;
    }

    public String getDef2() {
        return def2;
    }

    public void setDef2(String def2) {
        this.def2 = def2;
    }

    public BigDecimal getAnnualRebateRate() {
        return annualRebateRate;
    }

    public void setAnnualRebateRate(BigDecimal annualRebateRate) {
        this.annualRebateRate = annualRebateRate;
    }

    public String getMechanismMark() {
        return mechanismMark;
    }

    public void setMechanismMark(String mechanismMark) {
        this.mechanismMark = mechanismMark;
    }

    public List<PriceApprovalLog> getPriceApprovalLogs() {
        return priceApprovalLogs;
    }

    public PriceApprovalLog getPriceApprovalLog() {
        return priceApprovalLog;
    }

    public void setPriceApprovalLog(PriceApprovalLog priceApprovalLog) {
        this.priceApprovalLog = priceApprovalLog;
    }

    public void setPriceApprovalLogs(List<PriceApprovalLog> priceApprovalLogs) {
        this.priceApprovalLogs = priceApprovalLogs;
    }

    public List<String> getCommentList() {
        return commentList;
    }

    public void setCommentList(List<String> commentList) {
        this.commentList = commentList;
    }




    public void setContractApplicationMainId(Long contractApplicationMainId) 
    {
        this.contractApplicationMainId = contractApplicationMainId;
    }

    public Long getContractApplicationMainId() 
    {
        return contractApplicationMainId;
    }

    public void setBusinessScenario(String businessScenario) 
    {
        this.businessScenario = businessScenario;
    }

    public String getBusinessScenario() 
    {
        return businessScenario;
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

    public void setTerminalSalesChannel(String terminalSalesChannel) 
    {
        this.terminalSalesChannel = terminalSalesChannel;
    }

    public String getTerminalSalesChannel() 
    {
        return terminalSalesChannel;
    }

    public void setOriginalSupplyPrice(BigDecimal originalSupplyPrice) 
    {
        this.originalSupplyPrice = originalSupplyPrice;
    }

    public BigDecimal getOriginalSupplyPrice() 
    {
        return originalSupplyPrice;
    }

    public void setOriginalSupplyDiscount(BigDecimal originalSupplyDiscount) 
    {
        this.originalSupplyDiscount = originalSupplyDiscount;
    }

    public BigDecimal getOriginalSupplyDiscount() 
    {
        return originalSupplyDiscount;
    }

    public void setAppliedSupplyPrice(BigDecimal appliedSupplyPrice) 
    {
        this.appliedSupplyPrice = appliedSupplyPrice;
    }

    public BigDecimal getAppliedSupplyPrice() 
    {
        return appliedSupplyPrice;
    }

    public void setAppliedSupplyDiscount(BigDecimal appliedSupplyDiscount) 
    {
        this.appliedSupplyDiscount = appliedSupplyDiscount;
    }

    public BigDecimal getAppliedSupplyDiscount() 
    {
        return appliedSupplyDiscount;
    }

    public void setIncentiveType(String incentiveType) 
    {
        this.incentiveType = incentiveType;
    }

    public String getIncentiveType() 
    {
        return incentiveType;
    }

    public void setIncentiveRatio(BigDecimal incentiveRatio) 
    {
        this.incentiveRatio = incentiveRatio;
    }

    public BigDecimal getIncentiveRatio() 
    {
        return incentiveRatio;
    }

    public void setRebateMethod(String rebateMethod) 
    {
        this.rebateMethod = rebateMethod;
    }

    public String getRebateMethod() 
    {
        return rebateMethod;
    }

    public void setRebateGoodsRatio(BigDecimal rebateGoodsRatio) 
    {
        this.rebateGoodsRatio = rebateGoodsRatio;
    }

    public BigDecimal getRebateGoodsRatio() 
    {
        return rebateGoodsRatio;
    }

    public void setRebateCashAmount(BigDecimal rebateCashAmount) 
    {
        this.rebateCashAmount = rebateCashAmount;
    }

    public BigDecimal getRebateCashAmount() 
    {
        return rebateCashAmount;
    }

    public void setAppliedTerminalPolicy(String appliedTerminalPolicy) 
    {
        this.appliedTerminalPolicy = appliedTerminalPolicy;
    }

    public String getAppliedTerminalPolicy() 
    {
        return appliedTerminalPolicy;
    }

    public void setSupplyFloorPrice(BigDecimal supplyFloorPrice) 
    {
        this.supplyFloorPrice = supplyFloorPrice;
    }

    public BigDecimal getSupplyFloorPrice() 
    {
        return supplyFloorPrice;
    }

    public void setSupplyFloorDiscountRate(BigDecimal supplyFloorDiscountRate) 
    {
        this.supplyFloorDiscountRate = supplyFloorDiscountRate;
    }

    public BigDecimal getSupplyFloorDiscountRate() 
    {
        return supplyFloorDiscountRate;
    }

    public void setDistributorGrossMarginGuarantee(BigDecimal distributorGrossMarginGuarantee) 
    {
        this.distributorGrossMarginGuarantee = distributorGrossMarginGuarantee;
    }

    public BigDecimal getDistributorGrossMarginGuarantee() 
    {
        return distributorGrossMarginGuarantee;
    }

    public void setChannelPartnerGrossMarginGuarantee(BigDecimal channelPartnerGrossMarginGuarantee) 
    {
        this.channelPartnerGrossMarginGuarantee = channelPartnerGrossMarginGuarantee;
    }

    public BigDecimal getChannelPartnerGrossMarginGuarantee() 
    {
        return channelPartnerGrossMarginGuarantee;
    }

    public void setMinPriceForGmg(BigDecimal minPriceForGmg) 
    {
        this.minPriceForGmg = minPriceForGmg;
    }

    public BigDecimal getMinPriceForGmg() 
    {
        return minPriceForGmg;
    }

    public void setAppliedDailyRetailPrice(BigDecimal appliedDailyRetailPrice) 
    {
        this.appliedDailyRetailPrice = appliedDailyRetailPrice;
    }

    public BigDecimal getAppliedDailyRetailPrice() 
    {
        return appliedDailyRetailPrice;
    }

    public void setAppliedDailyMechanism(String appliedDailyMechanism) 
    {
        this.appliedDailyMechanism = appliedDailyMechanism;
    }

    public String getAppliedDailyMechanism() 
    {
        return appliedDailyMechanism;
    }

    public void setAppliedPromoRetailPrice(BigDecimal appliedPromoRetailPrice) 
    {
        this.appliedPromoRetailPrice = appliedPromoRetailPrice;
    }

    public BigDecimal getAppliedPromoRetailPrice() 
    {
        return appliedPromoRetailPrice;
    }

    public void setAppliedPromoMechanism(String appliedPromoMechanism) 
    {
        this.appliedPromoMechanism = appliedPromoMechanism;
    }

    public String getAppliedPromoMechanism() 
    {
        return appliedPromoMechanism;
    }

    public void setEffectiveStartTime(Date effectiveStartTime) 
    {
        this.effectiveStartTime = effectiveStartTime;
    }

    public Date getEffectiveStartTime() 
    {
        return effectiveStartTime;
    }

    public void setEffectiveEndTime(Date effectiveEndTime) 
    {
        this.effectiveEndTime = effectiveEndTime;
    }

    public Date getEffectiveEndTime() 
    {
        return effectiveEndTime;
    }

    public void setRemarks(String remarks) 
    {
        this.remarks = remarks;
    }

    public String getRemarks() 
    {
        return remarks;
    }

    public void setPriceAEvaluation(String priceAEvaluation) 
    {
        this.priceAEvaluation = priceAEvaluation;
    }

    public String getPriceAEvaluation() 
    {
        return priceAEvaluation;
    }

    public BigDecimal getSecondHandPriceSum() {
        return secondHandPriceSum;
    }

    public void setSecondHandPriceSum(BigDecimal secondHandPriceSum) {
        this.secondHandPriceSum = secondHandPriceSum;
    }

    public void setSecondHandPriceEvaluation(String secondHandPriceEvaluation)
    {
        this.secondHandPriceEvaluation = secondHandPriceEvaluation;
    }

    public String getSecondHandPriceEvaluation() 
    {
        return secondHandPriceEvaluation;
    }

    public void setGrossMargin(BigDecimal grossMargin) 
    {
        this.grossMargin = grossMargin;
    }

    public BigDecimal getGrossMargin() 
    {
        return grossMargin;
    }

    public void setGrossMarginEvaluation(String grossMarginEvaluation) 
    {
        this.grossMarginEvaluation = grossMarginEvaluation;
    }

    public String getGrossMarginEvaluation() 
    {
        return grossMarginEvaluation;
    }

    public List<PriceContractApplicationGrandsonImport> getPriceContractApplicationGrandsons() {
        return priceContractApplicationGrandsons;
    }

    public void setPriceContractApplicationGrandsons(List<PriceContractApplicationGrandsonImport> priceContractApplicationGrandsons) {
        this.priceContractApplicationGrandsons = priceContractApplicationGrandsons;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("contractApplicationMainId", getContractApplicationMainId())
            .append("businessScenario", getBusinessScenario())
            .append("customerCode", getCustomerCode())
            .append("customerName", getCustomerName())
            .append("terminalSalesChannel", getTerminalSalesChannel())
            .append("originalSupplyPrice", getOriginalSupplyPrice())
            .append("originalSupplyDiscount", getOriginalSupplyDiscount())
            .append("appliedSupplyPrice", getAppliedSupplyPrice())
            .append("appliedSupplyDiscount", getAppliedSupplyDiscount())
            .append("incentiveType", getIncentiveType())
            .append("incentiveRatio", getIncentiveRatio())
            .append("rebateMethod", getRebateMethod())
            .append("rebateGoodsRatio", getRebateGoodsRatio())
            .append("rebateCashAmount", getRebateCashAmount())
            .append("appliedTerminalPolicy", getAppliedTerminalPolicy())
            .append("supplyFloorPrice", getSupplyFloorPrice())
            .append("supplyFloorDiscountRate", getSupplyFloorDiscountRate())
            .append("distributorGrossMarginGuarantee", getDistributorGrossMarginGuarantee())
            .append("channelPartnerGrossMarginGuarantee", getChannelPartnerGrossMarginGuarantee())
            .append("minPriceForGmg", getMinPriceForGmg())
            .append("appliedDailyRetailPrice", getAppliedDailyRetailPrice())
            .append("appliedDailyMechanism", getAppliedDailyMechanism())
            .append("appliedPromoRetailPrice", getAppliedPromoRetailPrice())
            .append("appliedPromoMechanism", getAppliedPromoMechanism())
            .append("effectiveStartTime", getEffectiveStartTime())
            .append("effectiveEndTime", getEffectiveEndTime())
            .append("remarks", getRemarks())
            .append("priceAEvaluation", getPriceAEvaluation())
            .append("secondHandPriceEvaluation", getSecondHandPriceEvaluation())
            .append("grossMargin", getGrossMargin())
            .append("grossMarginEvaluation", getGrossMarginEvaluation())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
