package com.ruoyi.productinfo.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 成本估算产品信息对象 cost_estimation_product_info
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
public class CostEstimationProductInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 产品品类 */
    private String productCategory;

    /** 原材料成本占比 */
    @Excel(name = "原材料成本占比")
    private BigDecimal materialCostRatio;

    /** 包材成本占比 */
    @Excel(name = "包材成本占比")
    private BigDecimal packagingCostRatio;

    /** 工费成本占比 */
    @Excel(name = "工费成本占比")
    private BigDecimal laborCostRatio;

    /** 合计 */
    @Excel(name = "合计")
    private BigDecimal totalRatio;

    /** 创建人 */
    @Excel(name = "创建人")
    private String createdBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date createdTime;

    /** 更新人 */
    @Excel(name = "更新人")
    private String updatedBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date updatedTime;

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

    /** 预留字段6 */
    @Excel(name = "预留字段6")
    private BigDecimal def6;

    /** 预留字段7 */
    @Excel(name = "预留字段7")
    private BigDecimal def7;

    /** 预留字段8 */
    @Excel(name = "预留字段8")
    private BigDecimal def8;

    /** 预留字段9 */
    @Excel(name = "预留字段9")
    private Long def9;

    /** 预留字段10 */
    @Excel(name = "预留字段10")
    private Long def10;

    public void setProductCategory(String productCategory) 
    {
        this.productCategory = productCategory;
    }

    public String getProductCategory() 
    {
        return productCategory;
    }

    public void setMaterialCostRatio(BigDecimal materialCostRatio) 
    {
        this.materialCostRatio = materialCostRatio;
    }

    public BigDecimal getMaterialCostRatio() 
    {
        return materialCostRatio;
    }

    public void setPackagingCostRatio(BigDecimal packagingCostRatio) 
    {
        this.packagingCostRatio = packagingCostRatio;
    }

    public BigDecimal getPackagingCostRatio() 
    {
        return packagingCostRatio;
    }

    public void setLaborCostRatio(BigDecimal laborCostRatio) 
    {
        this.laborCostRatio = laborCostRatio;
    }

    public BigDecimal getLaborCostRatio() 
    {
        return laborCostRatio;
    }

    public void setTotalRatio(BigDecimal totalRatio) 
    {
        this.totalRatio = totalRatio;
    }

    public BigDecimal getTotalRatio() 
    {
        return totalRatio;
    }

    public void setCreatedBy(String createdBy) 
    {
        this.createdBy = createdBy;
    }

    public String getCreatedBy() 
    {
        return createdBy;
    }

    public void setCreatedTime(Date createdTime) 
    {
        this.createdTime = createdTime;
    }

    public Date getCreatedTime() 
    {
        return createdTime;
    }

    public void setUpdatedBy(String updatedBy) 
    {
        this.updatedBy = updatedBy;
    }

    public String getUpdatedBy() 
    {
        return updatedBy;
    }

    public void setUpdatedTime(Date updatedTime) 
    {
        this.updatedTime = updatedTime;
    }

    public Date getUpdatedTime() 
    {
        return updatedTime;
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

    public void setDef6(BigDecimal def6) 
    {
        this.def6 = def6;
    }

    public BigDecimal getDef6() 
    {
        return def6;
    }

    public void setDef7(BigDecimal def7) 
    {
        this.def7 = def7;
    }

    public BigDecimal getDef7() 
    {
        return def7;
    }

    public void setDef8(BigDecimal def8) 
    {
        this.def8 = def8;
    }

    public BigDecimal getDef8() 
    {
        return def8;
    }

    public void setDef9(Long def9) 
    {
        this.def9 = def9;
    }

    public Long getDef9() 
    {
        return def9;
    }

    public void setDef10(Long def10) 
    {
        this.def10 = def10;
    }

    public Long getDef10() 
    {
        return def10;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("productCategory", getProductCategory())
            .append("materialCostRatio", getMaterialCostRatio())
            .append("packagingCostRatio", getPackagingCostRatio())
            .append("laborCostRatio", getLaborCostRatio())
            .append("totalRatio", getTotalRatio())
            .append("createdBy", getCreatedBy())
            .append("createdTime", getCreatedTime())
            .append("updatedBy", getUpdatedBy())
            .append("updatedTime", getUpdatedTime())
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
