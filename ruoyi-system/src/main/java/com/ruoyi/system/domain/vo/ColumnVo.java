package com.ruoyi.system.domain.vo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class ColumnVo {

    private String tableName;

    private String tableComment;

    @Excel(name = "字段名称")
    private String columnName;

    @Excel(name = "字段描述")
    private String columnComment;

    @Excel(name = "字段类型")
    private String dataType;

    @Excel(name = "字段长度")
    private String characterMaximumLength;

    @Excel(name = "字段是否为空")
    private String isNullAble;

}
