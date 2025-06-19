package com.ruoyi.system.domain.vo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class TableVo {

    @Excel(name = "表名称")
    private String tableName;
    @Excel(name = "表描述")
    private String tableComment;
    @Excel(name = "类型")
    private String type;
}
