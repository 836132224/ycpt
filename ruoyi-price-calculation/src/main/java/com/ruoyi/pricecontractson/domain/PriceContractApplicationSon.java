package com.ruoyi.pricecontractson.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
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
public class PriceContractApplicationSon extends BaseEntity
{
    private static final long serialVersionUID = 1L;


    /** 唯一ID */
    private  String uniqueId;


    /** 合同价格子表-主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 合同主表-主键ID（外键） */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Excel(name = "合同主表-主键ID", readConverterExp = "外=键")
    private Long contractApplicationMainId;

    /** 业务场景 */
    @Excel(name = "业务场景")
    private String businessScenario;

    /** 客户编码 */
    @Excel(name = "客户编码")
    private String customerCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 终端销售渠道 */
    @Excel(name = "终端销售渠道")
    private String terminalSalesChannel;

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

    /** 配赠类型 */
    @Excel(name = "配赠类型")
    private String incentiveType;

    /** 配赠比例 */
    @Excel(name = "配赠比例")
    private BigDecimal incentiveRatio;

    /** 返利方式 */
    @Excel(name = "返利方式")
    private String rebateMethod;

    /** 返货比例 */
    @Excel(name = "返货比例")
    private BigDecimal rebateGoodsRatio;

    /** 年框货返比例 */
    @Excel(name = "年框货返比例")
    private BigDecimal annualRebateRate;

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

    /** 经销商毛保比例（数据库原始值） */
    @Excel(name = "经销商毛保比例（数据库原始值）")
    private BigDecimal distributorGrossMarginGuaranteeOriginal;

    /** 渠道商毛保比例 */
    @Excel(name = "渠道商毛保比例")
    private BigDecimal channelPartnerGrossMarginGuarantee;

    /** 渠道商毛保比例（数据库原始值） */
    @Excel(name = "渠道商毛保比例（数据库原始值）")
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

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    @Excel(name = "毛利率审批结果")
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

    private String flag;

    private PriceApprovalLog priceApprovalLog;

    private  List<String> commentList;

    private  List<PriceApprovalLog> priceApprovalLogs;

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

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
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

    /** 子表-合同价格申请商品明细集合 */
    private List<PriceContractApplicationGrandson> priceContractApplicationGrandsons;


    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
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

    public String getUniqueId() {
        return uniqueId;
    }

    public void setUniqueId(String uniqueId) {
        this.uniqueId = uniqueId;
    }

    public List<PriceContractApplicationGrandson> getPriceContractApplicationGrandsons() {
        return priceContractApplicationGrandsons;
    }

    public void setPriceContractApplicationGrandsons(List<PriceContractApplicationGrandson> priceContractApplicationGrandsons) {
        this.priceContractApplicationGrandsons = priceContractApplicationGrandsons;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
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
