package com.ruoyi.common.core.domain.entity;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 规则详情对象 sys_rule_detail
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
public class SysRuleDetail extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键id */
    private Long id;

    /** 规则id（外键） */
    @Excel(name = "规则id", readConverterExp = "外键")
    private String ruleId;

    /** 字段（数据字段） */
    @Excel(name = "字段", readConverterExp = "数据字段")
    private String field;

    /** 字段名称 */
    @Excel(name = "字段名称")
    private String fieldName;

    /** 操作符 */
    @Excel(name = "操作符")
    private String operator;

    /** 字段值 */
    @Excel(name = "字段值")
    private String fieldValue;

    /** 逻辑关系符 */
    @Excel(name = "逻辑关系符")
    private String logic;

    public void setId(Long id) 
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setRuleId(String ruleId)
    {
        this.ruleId = ruleId;
    }

    public String getRuleId()
    {
        return ruleId;
    }

    public void setField(String field) 
    {
        this.field = field;
    }

    public String getField() 
    {
        return field;
    }

    public void setFieldName(String fieldName) 
    {
        this.fieldName = fieldName;
    }

    public String getFieldName() 
    {
        return fieldName;
    }

    public void setOperator(String operator) 
    {
        this.operator = operator;
    }

    public String getOperator() 
    {
        return operator;
    }

    public void setFieldValue(String fieldValue) 
    {
        this.fieldValue = fieldValue;
    }

    public String getFieldValue() 
    {
        return fieldValue;
    }

    public void setLogic(String logic) 
    {
        this.logic = logic;
    }

    public String getLogic() 
    {
        return logic;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("ruleId", getRuleId())
            .append("field", getField())
            .append("fieldName", getFieldName())
            .append("operator", getOperator())
            .append("fieldValue", getFieldValue())
            .append("logic", getLogic())
            .append("createTime", getCreateTime())
            .append("createBy", getCreateBy())
            .append("updateTime", getUpdateTime())
            .append("updateBy", getUpdateBy())
            .toString();
    }
}
