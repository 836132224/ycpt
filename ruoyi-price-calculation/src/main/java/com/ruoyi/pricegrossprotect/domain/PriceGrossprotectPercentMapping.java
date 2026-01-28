package com.ruoyi.pricegrossprotect.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 毛保比例映射对象 price_grossprotect_percent_mapping
 * 
 * @author ruoyi
 * @date 2025-10-17
 */
public class PriceGrossprotectPercentMapping extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 客户编码 */
    @Excel(name = "客户编码")
    private String customerCode;

    /** 客户名称 */
    @Excel(name = "客户名称")
    private String customerName;

    /** 渠道 */
    @Excel(name = "渠道")
    private String channel;

    /** 规则 */
    @Excel(name = "规则")
    private String rule;

    /** 客户简称 */
    @Excel(name = "客户简称")
    private String customerSimpleName;

    /** 经销商毛保比例 */
    @Excel(name = "经销商毛保比例")
    private BigDecimal dealerGrossPercent;

    /** 渠道商毛保比例 */
    @Excel(name = "渠道商毛保比例")
    private BigDecimal channelGrossPercent;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
//    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
//    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
//    @Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
//    @Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
//    @Excel(name = "预留字段5")
    private String def5;

    /** 预留字段6 */
//    @Excel(name = "预留字段6")
    private String def6;

    /** 预留字段7 */
//    @Excel(name = "预留字段7")
    private String def7;

    /** 预留字段8 */
//    @Excel(name = "预留字段8")
    private String def8;

    /** 预留字段9 */
//    @Excel(name = "预留字段9")
    private String def9;

    /** 预留字段10 */
//    @Excel(name = "预留字段10")
    private String def10;

    public void setCustomerCode(String customerCode) 
    {
        this.customerCode = customerCode;
    }

    public String getCustomerCode() 
    {
        return customerCode;
    }

    public void setCustomerName(String customerName) 
    {
        this.customerName = customerName;
    }

    public String getCustomerName() 
    {
        return customerName;
    }

    public void setChannel(String channel) 
    {
        this.channel = channel;
    }

    public String getChannel() 
    {
        return channel;
    }

    public void setRule(String rule) 
    {
        this.rule = rule;
    }

    public String getRule() 
    {
        return rule;
    }

    public void setCustomerSimpleName(String customerSimpleName) 
    {
        this.customerSimpleName = customerSimpleName;
    }

    public String getCustomerSimpleName() 
    {
        return customerSimpleName;
    }

    public void setDealerGrossPercent(BigDecimal dealerGrossPercent) 
    {
        this.dealerGrossPercent = dealerGrossPercent;
    }

    public BigDecimal getDealerGrossPercent() 
    {
        return dealerGrossPercent;
    }

    public void setChannelGrossPercent(BigDecimal channelGrossPercent) 
    {
        this.channelGrossPercent = channelGrossPercent;
    }

    public BigDecimal getChannelGrossPercent() 
    {
        return channelGrossPercent;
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

    public void setDef6(String def6) 
    {
        this.def6 = def6;
    }

    public String getDef6() 
    {
        return def6;
    }

    public void setDef7(String def7) 
    {
        this.def7 = def7;
    }

    public String getDef7() 
    {
        return def7;
    }

    public void setDef8(String def8) 
    {
        this.def8 = def8;
    }

    public String getDef8() 
    {
        return def8;
    }

    public void setDef9(String def9) 
    {
        this.def9 = def9;
    }

    public String getDef9() 
    {
        return def9;
    }

    public void setDef10(String def10) 
    {
        this.def10 = def10;
    }

    public String getDef10() 
    {
        return def10;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("customerCode", getCustomerCode())
            .append("customerName", getCustomerName())
            .append("channel", getChannel())
            .append("rule", getRule())
            .append("customerSimpleName", getCustomerSimpleName())
            .append("dealerGrossPercent", getDealerGrossPercent())
            .append("channelGrossPercent", getChannelGrossPercent())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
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
