package com.ruoyi.pricemechanismfillingmain.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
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
public class PriceMechanismFillingRequestDto {

    private String id;

    private String deptId;

    @Excel(name = "用户手机号")
    private String userPhone;

    @Excel(name = "填报人")
    private String userName;

    @Excel(name = "用户id")
    private String userId;

    /** 机制类型(0：达播；1：自营) */
    @Excel(name = "机制类型(0：达播；1：自播)")
    private Integer mechanismType;

    /** 平台字典key */
    @Excel(name = "平台字典key")
    private String platformKey;

    /** 平台name */
    @Excel(name = "平台name")
    private String platformName;

    /** 大促等级字典key */
    @Excel(name = "大促等级字典key")
    private String promotionLevelKey;

    /** 大促等级name */
    @Excel(name = "大促等级name")
    private String promotionLevelName;

    /** 达人名称 */
    @Excel(name = "达人名称")
    private String expertName;

    /** 达人等级字典key */
    @Excel(name = "达人等级字典key")
    private String expertLevelKey;

    /** 达人等级name */
    @Excel(name = "达人等级name")
    private String expertLevelName;

    /** 合作频次字典key */
    @Excel(name = "合作频次字典key")
    private String cooperationFrequencyKey;

    /** 合作频次name */
    @Excel(name = "合作频次name")
    private String cooperationFrequencyName;

    /** 优惠方式字典key */
    @Excel(name = "优惠方式字典key")
    private String discountMethodsKey;

    /** 优惠方式name */
    @Excel(name = "优惠方式name")
    private String discountMethodsName;

    /** 品牌字典key */
    @Excel(name = "品牌字典key")
    private String brandDictionaryKey;

    /** 品牌name */
    @Excel(name = "品牌name")
    private String brandDictionaryName;

    /** 机制状态 */
    private int mechanismStatus;

    /** 坑位费 */
    @Excel(name = "坑位费")
    private BigDecimal pitFee;

    /** 直播时间 */
    @Excel(name = "直播时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    private Date liveTime;

    /** 佣金比例(%) */
    @Excel(name = "佣金比例(%)")
    private BigDecimal commissionRate;

    /** 直播间名称 */
    @Excel(name = "直播间名称")
    private String liveRoomName;

    /** 坑产预估 */
    @Excel(name = "坑产预估")
    private BigDecimal pitProductionEstimation;

    /** Roi */
    @Excel(name = "Roi")
    private BigDecimal roi;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 审批结果 */
    @Excel(name = "审批结果")
    private String approvalResult;

    private String approvalProcessId;

    /** 机制活动列表 */
    private List<PriceMechanismActivityDto> activities;
}
