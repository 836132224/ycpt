package com.ruoyi.pricemechanismfillingmain.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 机制活动详情表对象 price_mechanism_activity_details
 * 
 * @author ruoyi
 * @date 2025-04-08
 */
public class PriceMechanismActivityDetails extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 机制活动详情-主键ID */
    private String id;

    /** 机制活动表-主键ID（外键） */
    @Excel(name = "机制活动表-主键ID", readConverterExp = "外=键")
    private String activityId;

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

    /** 活动：购物金冲 */
    @Excel(name = "活动：购物金冲")
    private BigDecimal activityShoppingGoldRecharge;

    /** 活动：购物金得 */
    @Excel(name = "活动：购物金得")
    private BigDecimal activityShoppingGoldEarned;

    /** 是88vip（0: 是 1:否） */
    @Excel(name = "是88vip", readConverterExp = "0=:,是=,1=:否")
    private Long has88vip;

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

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setActivityId(String activityId) 
    {
        this.activityId = activityId;
    }

    public String getActivityId() 
    {
        return activityId;
    }

    public void setActivityCrossStoreFull(BigDecimal activityCrossStoreFull) 
    {
        this.activityCrossStoreFull = activityCrossStoreFull;
    }

    public BigDecimal getActivityCrossStoreFull() 
    {
        return activityCrossStoreFull;
    }

    public void setActivityCrossStoreReduction(BigDecimal activityCrossStoreReduction) 
    {
        this.activityCrossStoreReduction = activityCrossStoreReduction;
    }

    public BigDecimal getActivityCrossStoreReduction() 
    {
        return activityCrossStoreReduction;
    }

    public void setActivityCoupon(BigDecimal activityCoupon) 
    {
        this.activityCoupon = activityCoupon;
    }

    public BigDecimal getActivityCoupon() 
    {
        return activityCoupon;
    }

    public void setActivityRedEnvelope(BigDecimal activityRedEnvelope) 
    {
        this.activityRedEnvelope = activityRedEnvelope;
    }

    public BigDecimal getActivityRedEnvelope() 
    {
        return activityRedEnvelope;
    }

    public void setActivityShoppingGoldRecharge(BigDecimal activityShoppingGoldRecharge) 
    {
        this.activityShoppingGoldRecharge = activityShoppingGoldRecharge;
    }

    public BigDecimal getActivityShoppingGoldRecharge() 
    {
        return activityShoppingGoldRecharge;
    }

    public void setActivityShoppingGoldEarned(BigDecimal activityShoppingGoldEarned) 
    {
        this.activityShoppingGoldEarned = activityShoppingGoldEarned;
    }

    public BigDecimal getActivityShoppingGoldEarned() 
    {
        return activityShoppingGoldEarned;
    }

    public void setHas88vip(Long has88vip) 
    {
        this.has88vip = has88vip;
    }

    public Long getHas88vip() 
    {
        return has88vip;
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
            .append("activityId", getActivityId())
            .append("activityCrossStoreFull", getActivityCrossStoreFull())
            .append("activityCrossStoreReduction", getActivityCrossStoreReduction())
            .append("activityCoupon", getActivityCoupon())
            .append("activityRedEnvelope", getActivityRedEnvelope())
            .append("activityShoppingGoldRecharge", getActivityShoppingGoldRecharge())
            .append("activityShoppingGoldEarned", getActivityShoppingGoldEarned())
            .append("has88vip", getHas88vip())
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
