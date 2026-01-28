package com.ruoyi.approval.main.dto;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;


@Data
public class ReportCbYgDto {
    @Excel(name = "测算时间")
    private String def1;

    @Excel(name = "生产企业" ,dictType = "subject")
    private String def2;

    @Excel(name = "审批编号")
    private String def3;

    @Excel(name = "产品编码")
    private String def4;

    @Excel(name = "产品名称")
    private String def5;

    @Excel(name = "产品简称")
    private String def6;

    @Excel(name = "规格")
    private String def7;

    @Excel(name = "计量单位")
    private String def8;

    @Excel(name = "建议零售价")
    private String def9;

    @Excel(name = "建议零售价区间")
    private String def40;

    @Excel(name = "产品级别")
    private String def10;

    @Excel(name = "主控渠道")
    private String def11;

    @Excel(name = "预计上市时间")
    private String def12;

    @Excel(name = "预估成本总额")
    private String estimatedCostDev;

    /** 预估成本（开发阶段）备注 */
    @Excel(name = "预估成本备注")
    private String estimatedCostDevRemark;


    @Excel(name = "预估原料成本占比")
    private String materialCostUpRatio;

    @Excel(name = "预估包材成本占比")
    private String packagingCostUpRatio;

    @Excel(name = "预估工费成本占比")
    private String laborCostUp;

    @Excel(name = "预估原料成本上限")
    private String materialCostUp;

    @Excel(name = "预估包材成本上限")
    private String packagingCostUp;

    @Excel(name = "预估工费成本上限")
    private String laborCostUpRatio;

    @Excel(name = "测算场景" ,dictType = "scene")
    private String def15;

    @Excel(name = "产品经理")
    private String def16;

}
