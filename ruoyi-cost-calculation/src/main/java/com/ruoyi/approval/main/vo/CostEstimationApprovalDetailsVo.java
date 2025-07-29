package com.ruoyi.approval.main.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CostEstimationApprovalDetailsVo {

    /** 主键ID */
    private Long id;

    /** 审批主表主键ID（外键） */
    @Excel(name = "审批主表主键ID", readConverterExp = "外=键")
    private Long approvalId;

    /** 产品信息表ID（外键） */
    @Excel(name = "产品信息表ID", readConverterExp = "外=键")
    private Long productId;

    /** 产品编码 */
    @Excel(name = "产品编码")
    private String productCode;

    /** 产品简称 */
    @Excel(name = "产品简称")
    private String productShotName;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 规格 */
    @Excel(name = "规格")
    private String specs;

    /** 建议零售价 */
    @Excel(name = "建议零售价")
    private BigDecimal msrp;

    /** 产品等级 */
    @Excel(name = "产品等级")
    private String productGrade;

    /** 主控渠道 */
    @Excel(name = "主控渠道")
    private String mainControlChannel;

    /** 预计上市时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "预计上市时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date expectedTime;

    /** 预估成本 */
    @Excel(name = "预估成本")
    private BigDecimal estimatedCost;

    /** 主体（陕巨,西巨） */
    @Excel(name = "主体", readConverterExp = "0=西巨,1=陕巨")
    private String subject;

    /** 测算场景（老品升级、新品开发） */
    @Excel(name = "测算场景", readConverterExp = "0=老品升级,1=新品开发")
    private String scene;

    /** 产品审批状态(0:审批结束或未发起，1:审批中) */
    private Long approveStatus;


}
