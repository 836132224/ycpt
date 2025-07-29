package com.ruoyi.org.feishudept.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 部门信息对象 feishu_dept
 * 
 * @author ruoyi
 * @date 2025-05-16
 */
public class FeishuDept extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 部门ID(飞书的open_department_id) */
    private String id;

    /** 部门负责人id */
    @Excel(name = "部门负责人id")
    private String leaderUserId;

    /** 部门领导列表（领导id和领导类型） */
    @Excel(name = "部门领导列表", readConverterExp = "领=导id和领导类型")
    private String leaders;

    /** 部门人数 */
    @Excel(name = "部门人数")
    private Long memberCount;

    /** 排序字段 */
    @Excel(name = "排序字段")
    private String order;

    /** 主要成员数量 */
    @Excel(name = "主要成员数量")
    private Long primaryMemberCount;

    /** 是否被删除 */
    @Excel(name = "是否被删除")
    private String status;

    /** 部门名称 */
    @Excel(name = "部门名称")
    private String name;

    /** 父部门ID(飞书的parent_department_id) */
    @Excel(name = "父部门ID(飞书的parent_department_id)")
    private String parentId;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setLeaderUserId(String leaderUserId) 
    {
        this.leaderUserId = leaderUserId;
    }

    public String getLeaderUserId() 
    {
        return leaderUserId;
    }

    public void setLeaders(String leaders) 
    {
        this.leaders = leaders;
    }

    public String getLeaders() 
    {
        return leaders;
    }

    public void setMemberCount(Long memberCount) 
    {
        this.memberCount = memberCount;
    }

    public Long getMemberCount() 
    {
        return memberCount;
    }

    public void setOrder(String order) 
    {
        this.order = order;
    }

    public String getOrder() 
    {
        return order;
    }

    public void setPrimaryMemberCount(Long primaryMemberCount) 
    {
        this.primaryMemberCount = primaryMemberCount;
    }

    public Long getPrimaryMemberCount() 
    {
        return primaryMemberCount;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setName(String name) 
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }

    public void setParentId(String parentId) 
    {
        this.parentId = parentId;
    }

    public String getParentId() 
    {
        return parentId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("leaderUserId", getLeaderUserId())
            .append("leaders", getLeaders())
            .append("memberCount", getMemberCount())
            .append("order", getOrder())
            .append("primaryMemberCount", getPrimaryMemberCount())
            .append("status", getStatus())
            .append("name", getName())
            .append("parentId", getParentId())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("createBy", getCreateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
