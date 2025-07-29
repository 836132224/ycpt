package com.ruoyi.common.core.domain.entity;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.List;

/**
 * 规则明细对象 sys_role_rule
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
public class SysRoleRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 角色id(外键) */
    @Excel(name = "角色id(外键)")
    private Long roleId;

    /** 规则id(主键) */
    @Excel(name = "规则id(主键)")
    private String ruleMainId;

    private int type;

    /** 资源（实体）描述 */
    @Excel(name = "实体描述", readConverterExp = "实=体")
    private String resourceComment;

    /** 资源（实体）名称 */
    @Excel(name = "实体名称", readConverterExp = "实=体")
    private String resourceName;

    /** 操作名称 */
    @Excel(name = "操作名称")
    private String actionName;

    /** 规则类型 */
    @Excel(name = "规则类型")
    private String ruleType;

    /** 描述 */
    @Excel(name = "描述")
    private String description;

    @Excel(name = "规则详情")
    private List<SysRuleDetail> ruleDetailList;

    /** 删除状态(0-未删除,1-已删除) */
    @Excel(name = "删除状态(0-未删除,1-已删除)")
    private Long deleteFlag;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public List<SysRuleDetail> getRuleDetailList() {
        return ruleDetailList;
    }

    public void setRuleDetailList(List<SysRuleDetail> ruleDetailList) {
        this.ruleDetailList = ruleDetailList;
    }

    public void setRoleId(Long roleId)
    {
        this.roleId = roleId;
    }

    public Long getRoleId() 
    {
        return roleId;
    }

    public void setRuleMainId(String ruleMainId)
    {
        this.ruleMainId = ruleMainId;
    }

    public String getRuleMainId()
    {
        return ruleMainId;
    }

    public void setResourceComment(String resourceComment) 
    {
        this.resourceComment = resourceComment;
    }

    public String getResourceComment() 
    {
        return resourceComment;
    }

    public void setResourceName(String resourceName) 
    {
        this.resourceName = resourceName;
    }

    public String getResourceName() 
    {
        return resourceName;
    }

    public void setActionName(String actionName) 
    {
        this.actionName = actionName;
    }

    public String getActionName() 
    {
        return actionName;
    }

    public void setRuleType(String ruleType) 
    {
        this.ruleType = ruleType;
    }

    public String getRuleType() 
    {
        return ruleType;
    }

    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    public void setDeleteFlag(Long deleteFlag) 
    {
        this.deleteFlag = deleteFlag;
    }

    public Long getDeleteFlag() 
    {
        return deleteFlag;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("roleId", getRoleId())
            .append("ruleMainId", getRuleMainId())
            .append("resourceComment", getResourceComment())
            .append("resourceName", getResourceName())
            .append("actionName", getActionName())
            .append("ruleType", getRuleType())
            .append("description", getDescription())
            .append("remark", getRemark())
            .append("createTime", getCreateTime())
            .append("createBy", getCreateBy())
            .append("updateTime", getUpdateTime())
            .append("updateBy", getUpdateBy())
            .append("deleteFlag", getDeleteFlag())
            .toString();
    }
}
