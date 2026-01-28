package com.ruoyi.product.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 产品基本信息对象 cost_estimation_product
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
 */
public class CostEstimationProduct extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 产品名称 */
    @Excel(name = "产品名称")
    private String productName;

    /** 主体（陕巨,西巨） */
    @Excel(name = "生产企业", readConverterExp = "0=西巨,1=陕巨")
    private String subject;

    /** 产品编码 */
    @Excel(name = "产品编码")
    private String productCode;

    /** 产品简称 */
    @Excel(name = "产品简称")
    private String productShotName;

    /** 规格 */
    @Excel(name = "规格")
    private String specs;

    /** 单位 */
    @Excel(name = "计量单位")
    private String baseUnit;

    /** 建议零售价 */
    @Excel(name = "建议零售价")
    private BigDecimal msrp;

    /** 零售价区间 */
    @Excel(name = "建议零售价区间")
    private String msrpRange;

    /** 产品等级 */
    @Excel(name = "产品等级")
    private String productGrade;

    /** 主控渠道 */
    @Excel(name = "主控渠道")
    private String mainControlChannel;

    /** 预留字段2 (预计C端销售折扣率)*/
    @Excel(name = "预计C端销售折扣率")
    private String def2;

    /** 预计上市时间 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "预计上市时间", width = 30, dateFormat = "yyyy-MM-dd")
    private Date expectedTime;

    /** 测算场景（老品升级、新品开发） */
    @Excel(name = "测算场景", readConverterExp = "2=新品开品阶段-成本范围预估,3=新品中试阶段-完整成本测算,4=老品迭代升级-完整成本测算")
    private String scene;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    /** 预估成本 */
    private BigDecimal estimatedCost;

    /** 产品审批状态(0:审批结束或未发起，1:审批中) */
    private Long approveStatus;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    private String def1;

    /** 预留字段3 (预估原料成本上限占比)*/
    private String def3;

    /** 预留字段4 (预估包材成本上限占比)*/
    private String def4;

    /** 预留字段5 (预估工费成本上限占比)*/
    private String def5;

    /**
     * 包材分摊比例
     */
    private String packagingRatio;

    private String packagingValue;

    /**
     * 工时分摊比例
     */
    private String laborRatio;

    private String laborValue;

    /** 预估成本（开发阶段） */
    private String estimatedCostDev;
    /** 预估成本（开发阶段）备注 */
    private String estimatedCostDevRemark;

    /**
     * 备注（业务填写）
     */
    private String remark;

    /** 父id */
    private String parentId;
    /** 组层级 */
    private String ancestors;



    /**
     * 费用分摊比例
     */
    private String expenseRatio;

    private String expenseValue;


    /**
     * 预估原料成本上限
     */
    private String materialCostUp;

    /**
     * 预估包材成本上限
     */
    private String packagingCostUp;

    /**
     * 预估工费成本上限
     */
    private String laborCostUp;

    @Override
    public String getRemark() {
        return remark;
    }

    @Override
    public void setRemark(String remark) {
        this.remark = remark;
    }

    public String getMaterialCostUp() {
        return materialCostUp;
    }

    public void setMaterialCostUp(String materialCostUp) {
        this.materialCostUp = materialCostUp;
    }

    public String getPackagingCostUp() {
        return packagingCostUp;
    }

    public void setPackagingCostUp(String packagingCostUp) {
        this.packagingCostUp = packagingCostUp;
    }

    public String getLaborCostUp() {
        return laborCostUp;
    }

    public void setLaborCostUp(String laborCostUp) {
        this.laborCostUp = laborCostUp;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getAncestors() {
        return ancestors;
    }

    public void setAncestors(String ancestors) {
        this.ancestors = ancestors;
    }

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

    public String getPackagingValue() {
        return packagingValue;
    }

    public void setPackagingValue(String packagingValue) {
        this.packagingValue = packagingValue;
    }

    public String getLaborValue() {
        return laborValue;
    }

    public void setLaborValue(String laborValue) {
        this.laborValue = laborValue;
    }

    public String getExpenseValue() {
        return expenseValue;
    }

    public void setExpenseValue(String expenseValue) {
        this.expenseValue = expenseValue;
    }

    public String getPackagingRatio() {
        return packagingRatio;
    }

    public void setPackagingRatio(String packagingRatio) {
        this.packagingRatio = packagingRatio;
    }

    public String getLaborRatio() {
        return laborRatio;
    }

    public void setLaborRatio(String laborRatio) {
        this.laborRatio = laborRatio;
    }

    public String getExpenseRatio() {
        return expenseRatio;
    }

    public void setExpenseRatio(String expenseRatio) {
        this.expenseRatio = expenseRatio;
    }

    /** 产品基本信息附件信息 */
    private List<CostEstimationProductFile> costEstimationProductFileList;

    public String getMsrpRange() {
        return msrpRange;
    }

    public void setMsrpRange(String msrpRange) {
        this.msrpRange = msrpRange;
    }

    public String getBaseUnit() {
        return baseUnit;
    }

    public void setBaseUnit(String baseUnit) {
        this.baseUnit = baseUnit;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setProductCode(String productCode) 
    {
        this.productCode = productCode;
    }

    public String getProductCode() 
    {
        return productCode;
    }

    public void setProductShotName(String productShotName) 
    {
        this.productShotName = productShotName;
    }

    public String getProductShotName() 
    {
        return productShotName;
    }

    public void setProductName(String productName) 
    {
        this.productName = productName;
    }

    public String getProductName() 
    {
        return productName;
    }

    public void setSpecs(String specs) 
    {
        this.specs = specs;
    }

    public String getSpecs() 
    {
        return specs;
    }

    public void setMsrp(BigDecimal msrp) 
    {
        this.msrp = msrp;
    }

    public BigDecimal getMsrp() 
    {
        return msrp;
    }

    public void setProductGrade(String productGrade) 
    {
        this.productGrade = productGrade;
    }

    public String getProductGrade() 
    {
        return productGrade;
    }

    public void setMainControlChannel(String mainControlChannel) 
    {
        this.mainControlChannel = mainControlChannel;
    }

    public String getMainControlChannel() 
    {
        return mainControlChannel;
    }

    public void setExpectedTime(Date expectedTime) 
    {
        this.expectedTime = expectedTime;
    }

    public Date getExpectedTime() 
    {
        return expectedTime;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) 
    {
        this.estimatedCost = estimatedCost;
    }

    public BigDecimal getEstimatedCost() 
    {
        return estimatedCost;
    }

    public void setSubject(String subject) 
    {
        this.subject = subject;
    }

    public String getSubject() 
    {
        return subject;
    }

    public void setScene(String scene) 
    {
        this.scene = scene;
    }

    public String getScene() 
    {
        return scene;
    }

    public void setApproveStatus(Long approveStatus) 
    {
        this.approveStatus = approveStatus;
    }

    public Long getApproveStatus() 
    {
        return approveStatus;
    }

    public void setDelFlag(Long delFlag) 
    {
        this.delFlag = delFlag;
    }

    public Long getDelFlag() 
    {
        return delFlag;
    }

    public void setDef1(String def1) 
    {
        this.def1 = def1;
    }

    public String getDef1() 
    {
        return def1;
    }

    public void setDef2(String def2) 
    {
        this.def2 = def2;
    }

    public String getDef2() 
    {
        return def2;
    }

    public void setDef3(String def3) 
    {
        this.def3 = def3;
    }

    public String getDef3() 
    {
        return def3;
    }

    public void setDef4(String def4) 
    {
        this.def4 = def4;
    }

    public String getDef4() 
    {
        return def4;
    }

    public void setDef5(String def5) 
    {
        this.def5 = def5;
    }

    public String getDef5() 
    {
        return def5;
    }

    public List<CostEstimationProductFile> getCostEstimationProductFileList()
    {
        return costEstimationProductFileList;
    }

    public void setCostEstimationProductFileList(List<CostEstimationProductFile> costEstimationProductFileList)
    {
        this.costEstimationProductFileList = costEstimationProductFileList;
    }

    @Override
    public Date getCreateTime() {
        return createTime;
    }

    @Override
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("createTime", getCreateTime())
            .append("productCode", getProductCode())
            .append("productShotName", getProductShotName())
            .append("productName", getProductName())
            .append("specs", getSpecs())
            .append("msrp", getMsrp())
            .append("productGrade", getProductGrade())
            .append("mainControlChannel", getMainControlChannel())
            .append("expectedTime", getExpectedTime())
            .append("estimatedCost", getEstimatedCost())
            .append("subject", getSubject())
            .append("scene", getScene())
            .append("approveStatus", getApproveStatus())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("def1", getDef1())
            .append("def2", getDef2())
            .append("def3", getDef3())
            .append("def4", getDef4())
            .append("def5", getDef5())
            .append("costEstimationProductFileList", getCostEstimationProductFileList())
            .toString();
    }
}
