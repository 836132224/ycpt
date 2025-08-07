package com.ruoyi.pricemechanismfillingmain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.utils.BigDecimalThreeDecimalConverter;
import com.ruoyi.common.utils.PercentageConverter;
import com.ruoyi.common.utils.StringPercentageConverter;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MechanismExportDto extends BaseEntity {

    /** 机制活动表-主键ID */
    @Excel(name = "机制ID")
    private String activityId;

    @Excel(name = "机制名称")
    private String activityName;

    /** 主键ID */
    @Excel(name = "机制审批ID")
    private String id;

    /** 电话号码 */
    @Excel(name = "手机号")
    private String userPhone;

    /** 填报人姓名 */
    @Excel(name = "填报人姓名")
    private String userName;

    /** 审批创建时间 */
    @Excel(name = "审批创建日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvalCreationTime;

    /** 审批结束时间 */
    @Excel(name = "审批结束日期", width = 30, dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private String approvalEndTime;

    /** 机制状态（0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝） */
    @Excel(name = "机制状态",readConverterExp = "0=未发起,1=已取消,2=审批中,3=已通过,4=已拒绝")
    private Integer mechanismStatus;

    /** 审批结果 */
    @Excel(name = "审批结果")
    private String approvalResult;


    /** 机制开始时间 */
    @Excel(name = "机制开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activityStartTime;

    /** 机制结束时间 */
    @Excel(name = "机制结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date activityEndTime;

    /** 机制有效期状态（0:长期 1:定期） */
    @Excel(name = "机制有效期状态（0:长期 1:定期）",readConverterExp = "0=长期,1=定期")
    private Integer activityType;

    /** 机制类型(0：达播；1：自营) */
    @Excel(name = "机制类型",readConverterExp = "0=达播,1=自营")
    private Integer mechanismType;

    /** 优惠方式name */
    @Excel(name = "优惠方式")
    private String discountMethodsName;

    /** 平台name */
    @Excel(name = "平台")
    private String platformName;

    /** 大促等级name */
    @Excel(name = "大促等级")
    private String promotionLevelName;

    /** 达人名称 */
    @Excel(name = "达人名称")
    private String expertName;

    /** 达人等级name */
    @Excel(name = "达人等级")
    private String expertLevelName;

    @Excel(name = "合作频次")
    private String cooperationFrequencyName;

    /** 品牌name */
    @Excel(name = "品牌")
    private String brandDictionaryName;

    /** 直播间名称 */
    @Excel(name = "直播间名称")
    private String liveRoomName;

    /** 直播时间 */
    @Excel(name = "直播时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date liveTime;

    /** 坑产预估 */
    @Excel(name = "坑产预估", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal pitProductionEstimation;

    /** 坑位费 */
    @Excel(name = "坑位费", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal pitFee;

    /** 佣金比例(%) */
    @Excel(name = "佣金比例(%)",handler = PercentageConverter.class)
    private BigDecimal commissionRate;

    /** Roi */
    @Excel(name = "Roi", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal roi;

    /** 页面标价 */
    @Excel(name = "页面标价", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal pagePrice;

    @Excel(name = "机制直播价", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal livePrice;

    /** 套装折扣率 */
    @Excel(name = "套装折扣率", handler = PercentageConverter.class)
    private BigDecimal packageDiscountRate;

    /** 活动：跨店满 */
    @Excel(name = "活动：跨店满", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityCrossStoreFull;

    /** 活动：跨店减 */
    @Excel(name = "活动：跨店减", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityCrossStoreReduction;

    /** 活动：优惠券 */
    @Excel(name = "活动：优惠券", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityCoupon;

    /** 活动：红包 */
    @Excel(name = "活动：红包", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityRedEnvelope;

    /** 活动：购物金冲 */
    @Excel(name = "活动：购物金冲", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityShoppingGoldRecharge;

    /** 活动：购物金得 */
    @Excel(name = "活动：购物金得", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal activityShoppingGoldEarned;

    /** 是88vip（0: 是 1:否） */
    @Excel(name = "是88vip（0: 是 1:否）",readConverterExp = "0=是,1=否")
    private Integer has88vip;

    /** 顾客最低到手价 */
    @Excel(name = "顾客最低到手价", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal minPurchasePrice;

    /** 活动详情(来源实际活动拼接) */
    @Excel(name = "活动详情(来源实际活动拼接)")
    private String activityDetails;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 直播价最终评定结果 */
    @Excel(name = "直播价最终评定结果")
    private String liveFinalEvaluationResult;

    /** 最低价最终评定结果 */
    @Excel(name = "最低价最终评定结果")
    private String lowestFinalEvaluationResult;

    /**
     * 二手价控制
     */
    @Excel(name = "二手价控制")
    private String secondHandStatus;

    /**
     * A价控制
     */
    @Excel(name = "A价控制")
    private String aPriceStatus;

    /**
     * 单支核算
     */
    @Excel(name = "单支核算")
    private String singlePriceStatus;

    @Excel(name = "零售总价", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal retailTotalPrice;

    /** 直播价税后收入 */
    @Excel(name = "直播价税后收入", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal liveStreamingRevenueAfterTax;

    /** 最低价税后收入 */
    @Excel(name = "最低价税后收入", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal lowestPostTaxIncome;

    /** 直播价毛利率 */
    @Excel(name = "直播价毛利率", handler = StringPercentageConverter.class)
    private String def1;

    /** 最低价毛利率 */
    @Excel(name = "最低价毛利率", handler = StringPercentageConverter.class)
    private String def2;

    /** 货品编号 */
    @Excel(name = "货品编号")
    private String materialCode;

    /** 货品名称 */
    @Excel(name = "货品名称")
    private String materialName;

    /** 品牌 */
    @Excel(name = "品牌")
    private String materialBrand;

    /** 规格 */
    @Excel(name = "规格")
    private String materialSpecification;

    /** 价格 */
    @Excel(name = "价格", handler = BigDecimalThreeDecimalConverter.class)
    private BigDecimal materialPrice;

    /** 数量 */
    @Excel(name = "数量")
    private Integer materialNum;

    /** 产品性质key（0:主品 1:赠品 2:秒杀品） */
    @Excel(name = "产品性质key（0:主品 1:赠品 2:秒杀品）",readConverterExp = "0=主品,1=赠品,2=秒杀品")
    private String materialPropertiesKey;


//    /** 机制活动商品表-主键ID */
//    @Excel(name = "机制活动商品主键ID")
//    private String materialId;

    /** 填报人ID */
//    @Excel(name = "填报人ID")
    private String userId;

    /**
     * 部门ID
     */
//    @Excel(name = "部门ID")
    private String deptId;


    /** 审批流ID */
//    @Excel(name = "审批流ID")
    private String approvalProcessId;



    /** 创建人 */
//    @Excel(name = "创建人")
    private String createBy;

    /** 更新人 */
//    @Excel(name = "更新人")
    private String updateBy;

    /** 更新时间 */
//    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    //    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    //    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;


    /** 市场均价 */
//    @Excel(name = "市场均价")
    private BigDecimal marketAveragePrice;

    /** 平均均价 */
//    @Excel(name = "平均均价")
    private BigDecimal averageAveragePrice;



//    /** 零售总价 */
//    @Excel(name = "零售总价")
//    private BigDecimal retailTotalPrice;
//    private BigDecimal retailTotalPrice;


}
