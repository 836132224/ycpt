package com.ruoyi.resultprice.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;

/**
 * 测算结果对象 cost_estimation_calculation_result
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
public class CostEstimationCalculationResult extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批明细表ID */
    @Excel(name = "审批明细表ID")
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long approvalDetailsId;

    /** 零售价 */
    @Excel(name = "零售价")
    private BigDecimal msrp;

    /** 原料成本 */
    @Excel(name = "原料成本")
    private BigDecimal rawMaterialCost;

    /** 包材成本 */
    @Excel(name = "包材成本")
    private BigDecimal packMaterialCost;

    /** 内包材成本 */
    @Excel(name = "内包材成本")
    private BigDecimal inPackMaterialCost;

    /** 外包材成本 */
    @Excel(name = "外包材成本")
    private BigDecimal outPackMaterialCost;

    /** 直接人工 */
    @Excel(name = "直接人工")
    private BigDecimal directLabor;

    /** 制造费用 */
    @Excel(name = "制造费用")
    private BigDecimal manufacturingCost;

    /** 成本合计 */
    @Excel(name = "成本合计")
    private BigDecimal totalCost;

    /** 原料占比 */
    @Excel(name = "原料占比")
    private BigDecimal rawMaterialPer;

    /** 包材成本占比 */
    @Excel(name = "包材成本占比")
    private BigDecimal packMaterialPer;

    /** 直接人工占比 */
    @Excel(name = "直接人工占比")
    private BigDecimal directLaborPer;

    /** 制造费用占比 */
    @Excel(name = "制造费用占比")
    private BigDecimal manufacturingPer;

    /** 原料占零售价比例 */
    @Excel(name = "原料占零售价比例")
    private BigDecimal rawMaterialPricePer;

    /** 包材占零售价比例 */
    @Excel(name = "包材占零售价比例")
    private BigDecimal packMaterialPricePer;

    /** 直接人工占零售价比例 */
    @Excel(name = "直接人工占零售价比例")
    private BigDecimal directLaborPricePer;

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

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setApprovalDetailsId(Long approvalDetailsId) 
    {
        this.approvalDetailsId = approvalDetailsId;
    }

    public Long getApprovalDetailsId() 
    {
        return approvalDetailsId;
    }

    public void setMsrp(BigDecimal msrp) 
    {
        this.msrp = msrp;
    }

    public BigDecimal getMsrp() 
    {
        return msrp;
    }

    public void setRawMaterialCost(BigDecimal rawMaterialCost) 
    {
        this.rawMaterialCost = rawMaterialCost;
    }

    public BigDecimal getRawMaterialCost() 
    {
        return rawMaterialCost;
    }

    public void setPackMaterialCost(BigDecimal packMaterialCost) 
    {
        this.packMaterialCost = packMaterialCost;
    }

    public BigDecimal getPackMaterialCost() 
    {
        return packMaterialCost;
    }

    public void setInPackMaterialCost(BigDecimal inPackMaterialCost) 
    {
        this.inPackMaterialCost = inPackMaterialCost;
    }

    public BigDecimal getInPackMaterialCost() 
    {
        return inPackMaterialCost;
    }

    public void setOutPackMaterialCost(BigDecimal outPackMaterialCost) 
    {
        this.outPackMaterialCost = outPackMaterialCost;
    }

    public BigDecimal getOutPackMaterialCost() 
    {
        return outPackMaterialCost;
    }

    public void setDirectLabor(BigDecimal directLabor) 
    {
        this.directLabor = directLabor;
    }

    public BigDecimal getDirectLabor() 
    {
        return directLabor;
    }

    public void setManufacturingCost(BigDecimal manufacturingCost) 
    {
        this.manufacturingCost = manufacturingCost;
    }

    public BigDecimal getManufacturingCost() 
    {
        return manufacturingCost;
    }

    public void setTotalCost(BigDecimal totalCost) 
    {
        this.totalCost = totalCost;
    }

    public BigDecimal getTotalCost() 
    {
        return totalCost;
    }

    public void setRawMaterialPer(BigDecimal rawMaterialPer) 
    {
        this.rawMaterialPer = rawMaterialPer;
    }

    public BigDecimal getRawMaterialPer() 
    {
        return rawMaterialPer;
    }

    public void setPackMaterialPer(BigDecimal packMaterialPer) 
    {
        this.packMaterialPer = packMaterialPer;
    }

    public BigDecimal getPackMaterialPer() 
    {
        return packMaterialPer;
    }

    public void setDirectLaborPer(BigDecimal directLaborPer) 
    {
        this.directLaborPer = directLaborPer;
    }

    public BigDecimal getDirectLaborPer() 
    {
        return directLaborPer;
    }

    public void setManufacturingPer(BigDecimal manufacturingPer) 
    {
        this.manufacturingPer = manufacturingPer;
    }

    public BigDecimal getManufacturingPer() 
    {
        return manufacturingPer;
    }

    public void setRawMaterialPricePer(BigDecimal rawMaterialPricePer) 
    {
        this.rawMaterialPricePer = rawMaterialPricePer;
    }

    public BigDecimal getRawMaterialPricePer() 
    {
        return rawMaterialPricePer;
    }

    public void setPackMaterialPricePer(BigDecimal packMaterialPricePer) 
    {
        this.packMaterialPricePer = packMaterialPricePer;
    }

    public BigDecimal getPackMaterialPricePer() 
    {
        return packMaterialPricePer;
    }

    public void setDirectLaborPricePer(BigDecimal directLaborPricePer) 
    {
        this.directLaborPricePer = directLaborPricePer;
    }

    public BigDecimal getDirectLaborPricePer() 
    {
        return directLaborPricePer;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("createTime", getCreateTime())
            .append("approvalDetailsId", getApprovalDetailsId())
            .append("msrp", getMsrp())
            .append("rawMaterialCost", getRawMaterialCost())
            .append("packMaterialCost", getPackMaterialCost())
            .append("inPackMaterialCost", getInPackMaterialCost())
            .append("outPackMaterialCost", getOutPackMaterialCost())
            .append("directLabor", getDirectLabor())
            .append("manufacturingCost", getManufacturingCost())
            .append("totalCost", getTotalCost())
            .append("rawMaterialPer", getRawMaterialPer())
            .append("packMaterialPer", getPackMaterialPer())
            .append("directLaborPer", getDirectLaborPer())
            .append("manufacturingPer", getManufacturingPer())
            .append("rawMaterialPricePer", getRawMaterialPricePer())
            .append("packMaterialPricePer", getPackMaterialPricePer())
            .append("directLaborPricePer", getDirectLaborPricePer())
            .append("remark", getRemark())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("def1", getDef1())
            .append("def2", getDef2())
            .append("def3", getDef3())
            .append("def4", getDef4())
            .append("def5", getDef5())
            .toString();
    }
}
