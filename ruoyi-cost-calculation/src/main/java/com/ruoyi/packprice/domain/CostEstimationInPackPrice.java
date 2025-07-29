package com.ruoyi.packprice.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;

/**
 * 内包材报价对象 cost_estimation_in_pack_price
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
public class CostEstimationInPackPrice extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批明细表ID */
    @Excel(name = "审批明细表ID" ,type = Excel.Type.EXPORT)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long approvalDetailsId;

    /** 包材编码 */
    @Excel(name = "包材编码 *",sort = 10)
    private String materialCode;

    /** 包材名称 */
    @Excel(name = "包材名称 *",sort = 20)
    private String materialName;

    /** 规格 */
    @Excel(name = "规格 *",sort = 30)
    private String specs;

    /** 起订量 */
    @Excel(name = "起订量 *",sort = 50)
    private BigDecimal minMum;

    /** 采购报价 */
    @Excel(name = "阶梯量起 *",sort = 60)
    private BigDecimal purchasePrice;

    /** 阶梯量 */
    @Excel(name = "阶梯量止 *",sort = 70)
    private BigDecimal stepQuantity;

    /** 报价 */
    @Excel(name = "报价 *",sort = 80)
    private BigDecimal quotePrice;

    /** 报价背景 */
    @Excel(name = "报价背景 *",sort = 90)
    private String quotePriceBackground;


    @Excel(name = "备注",sort = 100)
    private String remark;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    private String def1;

    /** 预留字段2 */
    private String def2;

    /** 预留字段3 */
    @Excel(name = "计量单位 *",sort = 40)
    private String def3;

    /** 预留字段4 */
    private String def4;

    /** 预留字段5 */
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

    public void setMaterialCode(String materialCode) 
    {
        this.materialCode = materialCode;
    }

    public String getMaterialCode() 
    {
        return materialCode;
    }

    public void setMaterialName(String materialName) 
    {
        this.materialName = materialName;
    }

    public String getMaterialName() 
    {
        return materialName;
    }

    public void setSpecs(String specs) 
    {
        this.specs = specs;
    }

    public String getSpecs() 
    {
        return specs;
    }

    public void setMinMum(BigDecimal minMum) 
    {
        this.minMum = minMum;
    }

    public BigDecimal getMinMum() 
    {
        return minMum;
    }

    public void setPurchasePrice(BigDecimal purchasePrice) 
    {
        this.purchasePrice = purchasePrice;
    }

    public BigDecimal getPurchasePrice() 
    {
        return purchasePrice;
    }

    public void setStepQuantity(BigDecimal stepQuantity) 
    {
        this.stepQuantity = stepQuantity;
    }

    public BigDecimal getStepQuantity() 
    {
        return stepQuantity;
    }

    public void setQuotePrice(BigDecimal quotePrice) 
    {
        this.quotePrice = quotePrice;
    }

    public BigDecimal getQuotePrice() 
    {
        return quotePrice;
    }

    public void setQuotePriceBackground(String quotePriceBackground) 
    {
        this.quotePriceBackground = quotePriceBackground;
    }

    public String getQuotePriceBackground() 
    {
        return quotePriceBackground;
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
    public String getRemark() {
        return remark;
    }

    @Override
    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("createTime", getCreateTime())
            .append("approvalDetailsId", getApprovalDetailsId())
            .append("materialCode", getMaterialCode())
            .append("materialName", getMaterialName())
            .append("specs", getSpecs())
            .append("minMum", getMinMum())
            .append("purchasePrice", getPurchasePrice())
            .append("stepQuantity", getStepQuantity())
            .append("quotePrice", getQuotePrice())
            .append("quotePriceBackground", getQuotePriceBackground())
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
