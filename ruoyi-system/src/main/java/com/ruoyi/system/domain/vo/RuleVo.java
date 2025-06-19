package com.ruoyi.system.domain.vo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

import java.util.List;

@Data
public class RuleVo {

    @Excel(name = "角色ID")
    private Long roleId;
    @Excel(name = "规则ID")
    private String ruleMainId;
    @Excel(name = "授权规则列表")
    private List<String> ruleList;
}
