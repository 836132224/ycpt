package com.ruoyi.approvalprocess.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 流程确认对象 cost_estimation_approval_details_process
 * 
 * @author 殷瑜泰
 *
 */
public class CostEstimationApprovalDetailsProcess extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 审批明细表ID */
    @Excel(name = "审批明细表ID")
    private Long approvalDetailsId;

    /** 用户id */
    @Excel(name = "用户id")
    private String userId;

    /** 类型 (0:工时确认 1:配方确认) */
    @Excel(name = "类型 (0:工时确认 1:配方确认)")
    private String type;

    /** 确认状态（0:是 1：否） */
    @Excel(name = "确认状态", readConverterExp = "0=:是,1=：否")
    private String status;

    /** 用户名 */
    @Excel(name = "用户名")
    private String userName;

    /** 用户昵称 */
    @Excel(name = "用户昵称")
    private String nickName;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1(加工费（含运费）报价：总金额（元）[保留两位小数]) */
    @Excel(name = "加工费（含运费）报价")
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

    public void setApprovalDetailsId(Long approvalDetailsId) 
    {
        this.approvalDetailsId = approvalDetailsId;
    }

    public Long getApprovalDetailsId() 
    {
        return approvalDetailsId;
    }

    public void setUserId(String userId) 
    {
        this.userId = userId;
    }

    public String getUserId() 
    {
        return userId;
    }

    public void setType(String type) 
    {
        this.type = type;
    }

    public String getType() 
    {
        return type;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getStatus()
    {
        return status;
    }

    public void setUserName(String userName) 
    {
        this.userName = userName;
    }

    public String getUserName() 
    {
        return userName;
    }

    public void setNickName(String nickName) 
    {
        this.nickName = nickName;
    }

    public String getNickName() 
    {
        return nickName;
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
            .append("approvalDetailsId", getApprovalDetailsId())
            .append("userId", getUserId())
            .append("type", getType())
            .append("status", getStatus())
            .append("remark", getRemark())
            .append("userName", getUserName())
            .append("nickName", getNickName())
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
