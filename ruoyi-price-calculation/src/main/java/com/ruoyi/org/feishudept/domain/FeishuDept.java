package com.ruoyi.org.feishudept.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 部门信息对象 feishu_dept
 * 
 * @author ruoyi
 * @date 2025-05-14
 */
public class FeishuDept extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 部门ID */
    private String id;

    /** 部门名称 */
    @Excel(name = "部门名称")
    private String name;

    /** 父部门ID */
    @Excel(name = "父部门ID")
    private String parentId;

    public void setId(String id)
    {
        this.id = id;
    }

    public String getId()
    {
        return id;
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
            .append("name", getName())
            .append("parentId", getParentId())
            .append("createTime", getCreateTime())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
