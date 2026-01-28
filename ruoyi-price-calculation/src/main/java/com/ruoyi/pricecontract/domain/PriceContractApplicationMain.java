package com.ruoyi.pricecontract.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.util.List;

/**
 * 合同价格申请主表对象 price_contract_application_main
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
public class PriceContractApplicationMain extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批编号 */
    @Excel(name = "审批编号")
    private String approveNo;

    /** 申请部门ID */
    @Excel(name = "申请部门ID" )
    private String approveDeptId;

    /** 申请部门名称 */
    @Excel(name = "申请部门名称")
    private String approveDeptName;

    /** 渠道 */
    @Excel(name = "渠道")
    private String channel;

    /** 终端销售区域 */
    @Excel(name = "终端销售区域")
    private String terminalSalesArea;

    /** 业务背景 */
    @Excel(name = "业务背景")
    private String businessBackground;

    /** 最终评判结果 */
    @Excel(name = "最终评判结果")
    private String finalJudgmentResult;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    private String def1;

    /** 预留字段2 */
    private String def2;

    /** 预留字段3 */
    private String def3;

    /** 预留字段4 */
    private String def4;

    /** 预留字段5 */
    private String def5;

    /** 预留字段6 */
    private String def6;

    /** 预留字段7 */
    private String def7;

    /** 预留字段8 */
    private String def8;

    /** 预留字段9 */
    private String def9;

    /** 预留字段10 */
    private String def10;

    private String type;

    /** 创建时间 */
    private String productCode;

    private String productName;



    /** 创建人名称 */
    @Excel(name = "创建人" ,type = Excel.Type.EXPORT,sort =1)
    private String nickName;

    private String customerName;

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    /** 合同价格申请主表附件集合 */
    private List<PriceContractApplicationMainFile> priceContractApplicationMainFiles;

    /** 合同价格申请子表集合 */
    private List<PriceContractApplicationSon> priceContractApplicationSons;

    private List<CostEstimationApprovalTaskDto> taskList;

    public List<CostEstimationApprovalTaskDto> getTaskList() {
        return taskList;
    }

    public void setTaskList(List<CostEstimationApprovalTaskDto> taskList) {
        this.taskList = taskList;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId()
    {
        return id;
    }

    public void setApproveNo(String approveNo)
    {
        this.approveNo = approveNo;
    }

    public String getApproveNo()
    {
        return approveNo;
    }

    public void setApproveDeptId(String approveDeptId)
    {
        this.approveDeptId = approveDeptId;
    }

    public String getApproveDeptId()
    {
        return approveDeptId;
    }

    public void setApproveDeptName(String approveDeptName)
    {
        this.approveDeptName = approveDeptName;
    }

    public String getApproveDeptName()
    {
        return approveDeptName;
    }

    public void setChannel(String channel)
    {
        this.channel = channel;
    }

    public String getChannel()
    {
        return channel;
    }

    public void setTerminalSalesArea(String terminalSalesArea)
    {
        this.terminalSalesArea = terminalSalesArea;
    }

    public String getTerminalSalesArea()
    {
        return terminalSalesArea;
    }

    public void setBusinessBackground(String businessBackground)
    {
        this.businessBackground = businessBackground;
    }

    public String getBusinessBackground()
    {
        return businessBackground;
    }

    public void setFinalJudgmentResult(String finalJudgmentResult)
    {
        this.finalJudgmentResult = finalJudgmentResult;
    }

    public String getFinalJudgmentResult()
    {
        return finalJudgmentResult;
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

    public void setDef6(String def6)
    {
        this.def6 = def6;
    }

    public String getDef6()
    {
        return def6;
    }

    public void setDef7(String def7)
    {
        this.def7 = def7;
    }

    public String getDef7()
    {
        return def7;
    }

    public void setDef8(String def8)
    {
        this.def8 = def8;
    }

    public String getDef8()
    {
        return def8;
    }

    public void setDef9(String def9)
    {
        this.def9 = def9;
    }

    public String getDef9()
    {
        return def9;
    }

    public void setDef10(String def10)
    {
        this.def10 = def10;
    }

    public String getDef10()
    {
        return def10;
    }

    public List<PriceContractApplicationMainFile> getPriceContractApplicationMainFiles() {
        return priceContractApplicationMainFiles;
    }

    public void setPriceContractApplicationMainFiles(List<PriceContractApplicationMainFile> priceContractApplicationMainFiles) {
        this.priceContractApplicationMainFiles = priceContractApplicationMainFiles;
    }

    public List<PriceContractApplicationSon> getPriceContractApplicationSons() {
        return priceContractApplicationSons;
    }

    public void setPriceContractApplicationSons(List<PriceContractApplicationSon> priceContractApplicationSons) {
        this.priceContractApplicationSons = priceContractApplicationSons;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("approveNo", getApproveNo())
            .append("approveDeptId", getApproveDeptId())
            .append("approveDeptName", getApproveDeptName())
            .append("channel", getChannel())
            .append("terminalSalesArea", getTerminalSalesArea())
            .append("businessBackground", getBusinessBackground())
            .append("finalJudgmentResult", getFinalJudgmentResult())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("def1", getDef1())
            .append("def2", getDef2())
            .append("def3", getDef3())
            .append("def4", getDef4())
            .append("def5", getDef5())
            .append("def6", getDef6())
            .append("def7", getDef7())
            .append("def8", getDef8())
            .append("def9", getDef9())
            .append("def10", getDef10())
            .toString();
    }
}
