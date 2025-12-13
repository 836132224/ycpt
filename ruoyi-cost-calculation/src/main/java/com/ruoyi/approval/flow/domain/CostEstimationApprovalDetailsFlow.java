package com.ruoyi.approval.flow.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 人员确认对象 cost_estimation_approval_details_flow
 * 
 * @author 殷瑜泰
 * @date 2025-07-03
 */
public class CostEstimationApprovalDetailsFlow extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批明细表ID */
    @Excel(name = "审批明细表ID")
    private Long approvalDetailsId;

    /** 审批节点（1:配方确认,2:内包材报价,3:外包材报价,4:生产工时上传,5:结果反馈） */
    @Excel(name = "审批节点", readConverterExp = "1=:配方确认,2:内包材报价,3:外包材报价,4:生产工时上传,5:结果反馈")
    private Long approvalNode;

    /** 审批人账号 */
    @Excel(name = "审批人账号")
    private String loginName;

    /** 是否确认（0：是 1:否） */
    @Excel(name = "是否确认", readConverterExp = "0=：是,1=:否")
    private Long hasSure;

    /** 原因 */
    @Excel(name = "原因")
    private String reason;

    /** 审批状态（0：待审批；1：审批通过；2：审批驳回） */
    @Excel(name = "审批状态", readConverterExp = "0=：待审批；1：审批通过；2：审批驳回")
    private Long approvalStatus;

    /** 审批备注 */
    @Excel(name = "审批备注")
    private String approvalRemark;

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

    /** 填写状态 */
    private String fillStatus;

    public String getFillStatus() {
        return fillStatus;
    }

    public void setFillStatus(String fillStatus) {
        this.fillStatus = fillStatus;
    }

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

    public void setApprovalNode(Long approvalNode) 
    {
        this.approvalNode = approvalNode;
    }

    public Long getApprovalNode() 
    {
        return approvalNode;
    }

    public void setLoginName(String loginName) 
    {
        this.loginName = loginName;
    }

    public String getLoginName() 
    {
        return loginName;
    }

    public void setHasSure(Long hasSure) 
    {
        this.hasSure = hasSure;
    }

    public Long getHasSure() 
    {
        return hasSure;
    }

    public void setReason(String reason) 
    {
        this.reason = reason;
    }

    public String getReason() 
    {
        return reason;
    }

    public void setApprovalStatus(Long approvalStatus) 
    {
        this.approvalStatus = approvalStatus;
    }

    public Long getApprovalStatus() 
    {
        return approvalStatus;
    }

    public void setApprovalRemark(String approvalRemark) 
    {
        this.approvalRemark = approvalRemark;
    }

    public String getApprovalRemark() 
    {
        return approvalRemark;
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
            .append("approvalNode", getApprovalNode())
            .append("loginName", getLoginName())
            .append("hasSure", getHasSure())
            .append("reason", getReason())
            .append("approvalStatus", getApprovalStatus())
            .append("approvalRemark", getApprovalRemark())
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
