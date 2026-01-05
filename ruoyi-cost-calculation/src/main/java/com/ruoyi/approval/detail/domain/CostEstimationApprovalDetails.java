package com.ruoyi.approval.detail.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.List;

/**
 * 成本测算审批明细对象 cost_estimation_approval_details
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
public class CostEstimationApprovalDetails extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批主表主键ID（外键） */
    @Excel(name = "审批主表主键ID", readConverterExp = "外=键")
    private Long approvalId;

    /** 产品信息表ID（外键） */
    @Excel(name = "产品信息表ID", readConverterExp = "外=键")
    private Long productId;

    private String productIds;

    /** 产品编码 */
    @Excel(name = "产品编码")
    private String productCode;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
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

    /** 预估成本（开发阶段） */
    private String estimatedCostDev;
    /** 预估成本（开发阶段）备注 */
    private String estimatedCostDevRemark;

/*    配方确认是否确认（0：是 1:否）*/
    private Long recipeStatus;

    /** 配方确认原因 */
    private String recipeReason;

    /** 生产工时是否确认（0：是 1:否） */
    private Long productionHoursStatus;

    /** 生产工时原因 */
    private String productionHoursReason;


    private List<CostEstimationApprovalDetailsFlow> flowList;

    public List<CostEstimationApprovalDetailsFlow> getFlowList() {
        return flowList;
    }

    public void setFlowList(List<CostEstimationApprovalDetailsFlow> flowList) {
        this.flowList = flowList;
    }

    public Long getRecipeStatus() {
        return recipeStatus;
    }

    public void setRecipeStatus(Long recipeStatus) {
        this.recipeStatus = recipeStatus;
    }
    public String getRecipeReason() {
        return recipeReason;
    }

    public void setRecipeReason(String recipeReason) {
        this.recipeReason = recipeReason;
    }

    public Long getProductionHoursStatus() {
        return productionHoursStatus;
    }

    public void setProductionHoursStatus(Long productionHoursStatus) {
        this.productionHoursStatus = productionHoursStatus;
    }

    public String getProductionHoursReason() {
        return productionHoursReason;
    }

    public void setProductionHoursReason(String productionHoursReason) {
        this.productionHoursReason = productionHoursReason;
    }

    public String getProductIds() {
        return productIds;
    }



    public void setProductIds(String productIds) {
        this.productIds = productIds;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setApprovalId(Long approvalId) 
    {
        this.approvalId = approvalId;
    }

    public Long getApprovalId() 
    {
        return approvalId;
    }

    public void setProductId(Long productId) 
    {
        this.productId = productId;
    }

    public Long getProductId() 
    {
        return productId;
    }

    public void setProductCode(String productCode) 
    {
        this.productCode = productCode;
    }

    public String getProductCode() 
    {
        return productCode;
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

    public String getEstimatedCostDev() {
        return estimatedCostDev;
    }

    public void setEstimatedCostDev(String estimatedCostDev) {
        this.estimatedCostDev = estimatedCostDev;
    }

    public String getEstimatedCostDevRemark() {
        return estimatedCostDevRemark;
    }

    public void setEstimatedCostDevRemark(String estimatedCostDevRemark) {
        this.estimatedCostDevRemark = estimatedCostDevRemark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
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
            .toString();
    }
}
