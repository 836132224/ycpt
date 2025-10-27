package com.ruoyi.pricecontract.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 合同价格申请导出DTO
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceContractApplicationExportDTO extends BaseEntity {
    private static final long serialVersionUID = 1L;

    @Excel(name = "创建人")
    private String userName;

    @Excel(name = "部门名称")
    private String deptName;

    /** 渠道 */
    @Excel(name = "渠道",dictType = "price_contract_channel")
    private String channel;

    /** 终端销售区域 */
    @Excel(name = "终端销售区域",dictType = "price_contract_terminal_sales_area")
    private String terminalSalesArea;

    /** 业务背景 */
    @Excel(name = "业务背景")
    private String businessBackground;

    /** 审批编号 */
    @Excel(name = "审批编号")
    private String approveNo;

    /** 最终评判结果 */
    @Excel(name = "最终评判结果")
    private String finalJudgmentResult;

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


    /** 申请单位供货价 */
    @Excel(name = "申请单位供货价")
    private BigDecimal sonAppliedSupplyPrice;

    /** 申请供货折扣 */
    @Excel(name = "申请供货折扣")
    private BigDecimal sonAppliedSupplyDiscount;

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

    /** 渠道商毛保比例 */
    @Excel(name = "渠道商毛保比例")
    private BigDecimal channelPartnerGrossMarginGuarantee;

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

}
