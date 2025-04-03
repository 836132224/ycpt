package com.ruoyi.pricemechanismfillingmain.dto;

import com.ruoyi.common.annotation.Excel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceMechanismActivityDto {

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

    /** 机制开始时间 */
    @Excel(name = "机制开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date activityStartTime;

    /** 机制结束时间 */
    @Excel(name = "机制结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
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

    /** 机制货品列表 */
    private List<PriceMechanismActivityMaterialDto> materials;
}
