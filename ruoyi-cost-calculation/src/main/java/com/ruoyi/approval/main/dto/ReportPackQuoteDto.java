package com.ruoyi.approval.main.dto;

import com.ruoyi.common.annotation.Excel;

public class ReportPackQuoteDto {

    @Excel(name = "审批编号")
    private String mainApprovalNo;

    @Excel(name = "测算时间")
    private String createTimeMain;

    @Excel(name = "生产企业" ,dictType = "subject")
    private String SUBJECT;

    @Excel(name = "产品编码")
    private String productCode;

    @Excel(name = "产品名称")
    private String productName;

    @Excel(name = "产品简称")
    private String productShotName;

    @Excel(name = "规格")
    private String specs;

    @Excel(name = "计量单位")
    private String baseUnit;

    @Excel(name = "建议零售价")
    private String msrp;

    @Excel(name = "建议零售价区间")
    private String msrpRange;

    @Excel(name = "产品级别")
    private String productGrade;

    @Excel(name = "主控渠道")
    private String mainControlChannel;

    @Excel(name = "预计上市时间")
    private String expectedTime;

    //@Excel(name = "包装结构图")
    //private String fileList;

    @Excel(name = "测算场景" ,dictType = "scene")
    private String scene;

    @Excel(name = "产品PM")
    private String createByMainName;

    @Excel(name = "包材分类")
    private String type;

    @Excel(name = "包材编码")
    private String materialCode;

    @Excel(name = "包材名称")
    private String materialName;

    @Excel(name = "包材规格")
    private String materialSpecs;

    @Excel(name = "包材计量单位")
    private String def3;

    @Excel(name = "起订量")
    private String minMum;

    @Excel(name = "阶梯量起")
    private String purchasePrice;

    @Excel(name = "阶梯量止")
    private String stepQuantity;

    @Excel(name = "报价")
    private String quotePrice;

    @Excel(name = "报价背景")
    private String quotePriceBackground;

    @Excel(name = "报价时间")
    private String flowUpdateTime;


    /** 预估成本（开发阶段） */
    @Excel(name = "预估成本（开发阶段）")
    private String estimatedCostDev;
    /** 预估成本（开发阶段）备注 */
    @Excel(name = "预估成本（开发阶段）备注")
    private String estimatedCostDevRemark;


    public String getEstimatedCostDev() {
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
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getMainApprovalNo() {
        return mainApprovalNo;
    }

    public void setMainApprovalNo(String mainApprovalNo) {
        this.mainApprovalNo = mainApprovalNo;
    }

    public String getCreateTimeMain() {
        return createTimeMain;
    }

    public void setCreateTimeMain(String createTimeMain) {
        this.createTimeMain = createTimeMain;
    }

    public String getSUBJECT() {
        return SUBJECT;
    }

    public void setSUBJECT(String SUBJECT) {
        this.SUBJECT = SUBJECT;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductShotName() {
        return productShotName;
    }

    public void setProductShotName(String productShotName) {
        this.productShotName = productShotName;
    }

    public String getSpecs() {
        return specs;
    }

    public void setSpecs(String specs) {
        this.specs = specs;
    }

    public String getBaseUnit() {
        return baseUnit;
    }

    public void setBaseUnit(String baseUnit) {
        this.baseUnit = baseUnit;
    }

    public String getMsrp() {
        return msrp;
    }

    public void setMsrp(String msrp) {
        this.msrp = msrp;
    }

    public String getMsrpRange() {
        return msrpRange;
    }

    public void setMsrpRange(String msrpRange) {
        this.msrpRange = msrpRange;
    }

    public String getProductGrade() {
        return productGrade;
    }

    public void setProductGrade(String productGrade) {
        this.productGrade = productGrade;
    }

    public String getMainControlChannel() {
        return mainControlChannel;
    }

    public void setMainControlChannel(String mainControlChannel) {
        this.mainControlChannel = mainControlChannel;
    }

    public String getExpectedTime() {
        return expectedTime;
    }

    public void setExpectedTime(String expectedTime) {
        this.expectedTime = expectedTime;
    }

    public String getScene() {
        return scene;
    }

    public void setScene(String scene) {
        this.scene = scene;
    }

    public String getCreateByMainName() {
        return createByMainName;
    }

    public void setCreateByMainName(String createByMainName) {
        this.createByMainName = createByMainName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getMaterialCode() {
        return materialCode;
    }

    public void setMaterialCode(String materialCode) {
        this.materialCode = materialCode;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public String getMaterialSpecs() {
        return materialSpecs;
    }

    public void setMaterialSpecs(String materialSpecs) {
        this.materialSpecs = materialSpecs;
    }

    public String getDef3() {
        return def3;
    }

    public void setDef3(String def3) {
        this.def3 = def3;
    }

    public String getMinMum() {
        return minMum;
    }

    public void setMinMum(String minMum) {
        this.minMum = minMum;
    }

    public String getPurchasePrice() {
        return purchasePrice;
    }

    public void setPurchasePrice(String purchasePrice) {
        this.purchasePrice = purchasePrice;
    }

    public String getStepQuantity() {
        return stepQuantity;
    }

    public void setStepQuantity(String stepQuantity) {
        this.stepQuantity = stepQuantity;
    }

    public String getQuotePrice() {
        return quotePrice;
    }

    public void setQuotePrice(String quotePrice) {
        this.quotePrice = quotePrice;
    }

    public String getQuotePriceBackground() {
        return quotePriceBackground;
    }

    public void setQuotePriceBackground(String quotePriceBackground) {
        this.quotePriceBackground = quotePriceBackground;
    }

    public String getFlowUpdateTime() {
        return flowUpdateTime;
    }

    public void setFlowUpdateTime(String flowUpdateTime) {
        this.flowUpdateTime = flowUpdateTime;
    }
}
