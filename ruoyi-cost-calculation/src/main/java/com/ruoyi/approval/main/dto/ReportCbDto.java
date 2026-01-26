package com.ruoyi.approval.main.dto;

import com.ruoyi.common.annotation.Excel;

public class ReportCbDto {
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

    @Excel(name = "预估成本")
    private String def13;

    @Excel(name = "原料成本上限")
    private String materialCostUp;
    @Excel(name = "原料成本占比")
    private String materialCostUpRatio;


    @Excel(name = "包材成本上限")
    private String packagingCostUp;
    @Excel(name = "包材成本占比")
    private String packagingCostUpRatio;

    @Excel(name = "工费成本上限")
    private String laborCostUp;
    @Excel(name = "工费成本占比")
    private String laborCostUpRatio;

//    @Excel(name = "包装结构图")
//    private String def14;

    @Excel(name = "测算场景" ,dictType = "scene")
    private String def15;

    @Excel(name = "产品PM")
    private String def16;

    @Excel(name = "配方确认结果")
    private String def17;

    @Excel(name = "配方维护员")
    private String def18;

    @Excel(name = "内包材是否报价")
    private String def19;

    @Excel(name = "内包材采购员")
    private String def20;

    @Excel(name = "外包材是否报价")
    private String def21;

    @Excel(name = "外包材采购员")
    private String def22;

    @Excel(name = "生产工时是否上报")
    private String def23;

    @Excel(name = "工时上报员")
    private String def24;

    @Excel(name = "原料成本")
    private String def25;

    @Excel(name = "包材成本")
    private String def26;

    @Excel(name = "内包材成本")
    private String def27;

    @Excel(name = "外包材成本")
    private String def28;

    @Excel(name = "直接人工")
    private String def29;

    @Excel(name = "制造费用")
    private String def30;

    @Excel(name = "成本合计")
    private String def31;

    @Excel(name = "原料占比")
    private String def32;

    @Excel(name = "包材成本占比")
    private String def33;

    @Excel(name = "直接人工占比")
    private String def34;

    @Excel(name = "制造费用占比")
    private String def35;

    @Excel(name = "原料占零售价比例")
    private String def36;

    @Excel(name = "包材占零售价比例")
    private String def37;

    @Excel(name = "直接材料占零售价比例")
    private String def38;


   /* *//** 预估成本（开发阶段） *//*
    @Excel(name = "预估成本（开发阶段）")
    private String estimatedCostDev;
    *//** 预估成本（开发阶段）备注 *//*
    @Excel(name = "预估成本（开发阶段）备注")
    private String estimatedCostDevRemark;*/


    @Excel(name = "备注")
    private String def39;

    /** 审批编号 */
    private String approvalId;


    public String getApprovalId() {
        return approvalId;
    }

    public void setApprovalId(String approvalId) {
        this.approvalId = approvalId;
    }

/*    public String getEstimatedCostDev() {
        return estimatedCostDev;
    }

    public void setEstimatedCostDev(String estimatedCostDev) {
        this.estimatedCostDev = estimatedCostDev;
    }

    public String getEstimatedCostDevRemark() {
        return estimatedCostDevRemark;
    }

    public void setEstimatedCostDevRemark(String estimatedCostDevRemark) {
        this.estimatedCostDevRemark = estimatedCostDevRemark;
    }*/

    public String getDef1() {
        return def1;
    }

    public void setDef1(String def1) {
        this.def1 = def1;
    }

    public String getDef2() {
        return def2;
    }

    public void setDef2(String def2) {
        this.def2 = def2;
    }

    public String getDef3() {
        return def3;
    }

    public void setDef3(String def3) {
        this.def3 = def3;
    }

    public String getDef4() {
        return def4;
    }

    public void setDef4(String def4) {
        this.def4 = def4;
    }

    public String getDef5() {
        return def5;
    }

    public void setDef5(String def5) {
        this.def5 = def5;
    }

    public String getDef6() {
        return def6;
    }

    public void setDef6(String def6) {
        this.def6 = def6;
    }

    public String getDef7() {
        return def7;
    }

    public void setDef7(String def7) {
        this.def7 = def7;
    }

    public String getDef8() {
        return def8;
    }

    public void setDef8(String def8) {
        this.def8 = def8;
    }

    public String getDef9() {
        return def9;
    }

    public void setDef9(String def9) {
        this.def9 = def9;
    }

    public String getDef40() {
        return def40;
    }

    public void setDef40(String def40) {
        this.def40 = def40;
    }

    public String getDef10() {
        return def10;
    }

    public void setDef10(String def10) {
        this.def10 = def10;
    }

    public String getDef11() {
        return def11;
    }

    public void setDef11(String def11) {
        this.def11 = def11;
    }

    public String getDef12() {
        return def12;
    }

    public void setDef12(String def12) {
        this.def12 = def12;
    }

    public String getDef13() {
        return def13;
    }

    public void setDef13(String def13) {
        this.def13 = def13;
    }

    public String getDef15() {
        return def15;
    }

    public void setDef15(String def15) {
        this.def15 = def15;
    }

    public String getDef16() {
        return def16;
    }

    public void setDef16(String def16) {
        this.def16 = def16;
    }

    public String getDef17() {
        return def17;
    }

    public void setDef17(String def17) {
        this.def17 = def17;
    }

    public String getDef18() {
        return def18;
    }

    public void setDef18(String def18) {
        this.def18 = def18;
    }

    public String getDef19() {
        return def19;
    }

    public void setDef19(String def19) {
        this.def19 = def19;
    }

    public String getDef20() {
        return def20;
    }

    public void setDef20(String def20) {
        this.def20 = def20;
    }

    public String getDef21() {
        return def21;
    }

    public void setDef21(String def21) {
        this.def21 = def21;
    }

    public String getDef22() {
        return def22;
    }

    public void setDef22(String def22) {
        this.def22 = def22;
    }

    public String getDef23() {
        return def23;
    }

    public void setDef23(String def23) {
        this.def23 = def23;
    }

    public String getDef24() {
        return def24;
    }

    public void setDef24(String def24) {
        this.def24 = def24;
    }

    public String getDef25() {
        return def25;
    }

    public void setDef25(String def25) {
        this.def25 = def25;
    }

    public String getDef26() {
        return def26;
    }

    public void setDef26(String def26) {
        this.def26 = def26;
    }

    public String getDef27() {
        return def27;
    }

    public void setDef27(String def27) {
        this.def27 = def27;
    }

    public String getDef28() {
        return def28;
    }

    public void setDef28(String def28) {
        this.def28 = def28;
    }

    public String getDef29() {
        return def29;
    }

    public void setDef29(String def29) {
        this.def29 = def29;
    }

    public String getDef30() {
        return def30;
    }

    public void setDef30(String def30) {
        this.def30 = def30;
    }

    public String getDef31() {
        return def31;
    }

    public void setDef31(String def31) {
        this.def31 = def31;
    }

    public String getDef32() {
        return def32;
    }

    public void setDef32(String def32) {
        this.def32 = def32;
    }

    public String getDef33() {
        return def33;
    }

    public void setDef33(String def33) {
        this.def33 = def33;
    }

    public String getDef34() {
        return def34;
    }

    public void setDef34(String def34) {
        this.def34 = def34;
    }

    public String getDef35() {
        return def35;
    }

    public void setDef35(String def35) {
        this.def35 = def35;
    }

    public String getDef36() {
        return def36;
    }

    public void setDef36(String def36) {
        this.def36 = def36;
    }

    public String getDef37() {
        return def37;
    }

    public void setDef37(String def37) {
        this.def37 = def37;
    }

    public String getDef38() {
        return def38;
    }

    public void setDef38(String def38) {
        this.def38 = def38;
    }

    public String getDef39() {
        return def39;
    }

    public void setDef39(String def39) {
        this.def39 = def39;
    }

    public String getMaterialCostUp() {
        return materialCostUp;
    }

    public void setMaterialCostUp(String materialCostUp) {
        this.materialCostUp = materialCostUp;
    }

    public String getMaterialCostUpRatio() {
        return materialCostUpRatio;
    }

    public void setMaterialCostUpRatio(String materialCostUpRatio) {
        this.materialCostUpRatio = materialCostUpRatio;
    }

    public String getPackagingCostUp() {
        return packagingCostUp;
    }

    public void setPackagingCostUp(String packagingCostUp) {
        this.packagingCostUp = packagingCostUp;
    }

    public String getPackagingCostUpRatio() {
        return packagingCostUpRatio;
    }

    public void setPackagingCostUpRatio(String packagingCostUpRatio) {
        this.packagingCostUpRatio = packagingCostUpRatio;
    }

    public String getLaborCostUp() {
        return laborCostUp;
    }

    public void setLaborCostUp(String laborCostUp) {
        this.laborCostUp = laborCostUp;
    }

    public String getLaborCostUpRatio() {
        return laborCostUpRatio;
    }

    public void setLaborCostUpRatio(String laborCostUpRatio) {
        this.laborCostUpRatio = laborCostUpRatio;
    }
}
