package com.ruoyi.approval.detail.domain;

import com.alibaba.fastjson2.JSONArray;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.product.domain.CostEstimationProductFile;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 成本测算审批明细对象 cost_estimation_approval_details
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@Data
public class CostEstimationApprovalDetails extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 审批主表主键ID（外键）
     */
    @Excel(name = "审批主表主键ID", readConverterExp = "外=键")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long approvalId;

    /**
     * 产品信息表ID（外键）
     */
    @Excel(name = "产品信息表ID", readConverterExp = "外=键")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long productId;

    private String productIds;

    /**
     * 产品编码
     */
    @Excel(name = "产品编码")
    private String productCode;

    /**
     * 删除标识（0:正常 1：删除）
     */
    private Long delFlag;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2(包材分摊比例) */
    @Excel(name = "预留字段2(包材分摊比例)")
    private String def2;

    /** 预留字段3(工时分摊比例) */
    @Excel(name = "预留字段3(工时分摊比例)")
    private String def3;

    /** 预留字段4(费用分摊比例) */
    @Excel(name = "预留字段4(费用分摊比例)")
    private String def4;

    /** 预留字段5(预估成本) */
    @Excel(name = "预留字段5(预估成本)")
    private String def5;

    /** 预估成本(开发阶段) */
    @Excel(name = "预估成本(开发阶段)")
    private String estimatedCostDev;

    /** 预估成本(开发阶段)_备注 */
    @Excel(name = "预估成本(开发阶段)_备注")
    private String estimatedCostDevRemark;

    /** 配方确认是否确认（0：是 1:否） */
    @Excel(name = "配方确认是否确认", readConverterExp = "0=：是,1=:否")
    private Long recipeStatus;

    /** 配方确认原因 */
    @Excel(name = "配方确认原因")
    private String recipeReason;

    /** 生产工时是否确认（0：是 1:否） */
    @Excel(name = "生产工时是否确认", readConverterExp = "0=：是,1=:否")
    private Long productionHoursStatus;

    /** 生产工时原因 */
    @Excel(name = "生产工时原因")
    private String productionHoursReason;

    /** 产品简称 */
    @Excel(name = "产品简称")
    private String productShotName;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 规格 */
    @Excel(name = "规格")
    private String specs;

    /** 计量单位 */
    @Excel(name = "计量单位")
    private String baseUnit;

    /** 建议零售价 */
    @Excel(name = "建议零售价")
    private BigDecimal msrp;

    /** 零售价区间 */
    @Excel(name = "零售价区间")
    private String msrpRange;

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
    @Excel(name = "主体", readConverterExp = "陕=巨,西巨")
    private String subject;

    /** 测算场景（老品升级、新品开发） */
    @Excel(name = "测算场景", readConverterExp = "老=品升级、新品开发")
    private String scene;

    /** 预计C端销售折扣率*/
    private String estimatedCendSalesDiscountRate;

    /** 测算基本假设 */
    private String basicAssumptionsEstimation;
    /** 财务测算指导价 */
    private String fiCalculationGuidancePrice;


    //用于接收前端传参
    /** 是否自供原料（0：是 1:否） */
    private Long ylStatus;
    /**生产用量是否同步成本会计*/
    private Long scStatus;
    /**加工费（含运费）报价*/
    private String processingFee;
    /**明细是否已下发成本会计*/
    private Long mxStatus;

    /**
     * 产品附件列表
     */
    private List<CostEstimationProductFile> costEstimationProductFileList;

    /**
     *  产品父级ID
     */
    private String parentId;

    /**
     * 预估原料成本上限
     */
    private String materialCostUp;

    /**
     * 预估包材成本上限
     */
    private String packagingCostUp;

    /**
     * 预估工费成本上限
     */
    private String laborCostUp;

    /** 预估原料成本上限占比*/
    private String materialCostUpRatio;

    /** 预估包材成本上限占比*/
    private String packagingCostUpRatio;

    /** 预估工费成本上限占比*/
    private String laborCostUpRatio;

    /** 流程确认信息 */
    private List<CostEstimationApprovalDetailsProcess> costEstimationApprovalDetailsProcessList = new ArrayList<>();

    /** 测算结果列表 */
    private CostEstimationCalculationResult calculationResult;

    /** 审批类型列表 */
    private JSONArray approvalArray;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("createTime", getCreateTime())
                .append("approvalId", getApprovalId())
                .append("productId", getProductId())
                .append("productCode", getProductCode())
                .append("createBy", getCreateBy())
                .append("updateBy", getUpdateBy())
                .append("updateTime", getUpdateTime())
                .append("delFlag", getDelFlag())
                .append("def1", getDef1())
                .append("def2", getDef2())
                .append("def3", getDef3())
                .append("def4", getDef4())
                .append("def5", getDef5())
                .append("estimatedCostDev", getEstimatedCostDev())
                .append("estimatedCostDevRemark", getEstimatedCostDevRemark())
                .append("recipeStatus", getRecipeStatus())
                .append("recipeResion", getRecipeReason())
                .append("productionHoursStatus", getProductionHoursStatus())
                .append("rproductionHoursReson", getProductionHoursReason())
                .append("productShotName", getProductShotName())
                .append("productName", getProductName())
                .append("specs", getSpecs())
                .append("baseUnit", getBaseUnit())
                .append("msrp", getMsrp())
                .append("msrpRange", getMsrpRange())
                .append("productGrade", getProductGrade())
                .append("mainControlChannel", getMainControlChannel())
                .append("expectedTime", getExpectedTime())
                .append("subject", getSubject())
                .append("scene", getScene())
                .toString();
    }
}
