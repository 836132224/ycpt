package com.ruoyi.approval.main.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.product.domain.CostEstimationProduct;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.List;

/**
 * 成本测算审批主对象 cost_estimation_approval_main
 *
 */
public class CostEstimationApprovalMain extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 审批主键ID */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /** 审批实例审批id */
    @Excel(name = "审批实例审批id")
    private String approvalId;

    /** 任务id */
    private String taskId;

    /** 审批单号 */
    @Excel(name = "审批单号")
    private String approvalNo;

    /** 主体（陕巨,西巨） */
    @Excel(name = "主体", readConverterExp = "陕巨,西巨")
    private String subject;

    /** 测算场景（老品升级、新品开发） */
    @Excel(name = "测算场景", readConverterExp = "老品升级、新品开发")
    private String scene;

    /** 二次测算（1:是 0：否） */
    @Excel(name = "二次测算", readConverterExp = "1:是,0：否")
    private String hasSecond;

    /** 审批状态（0:审批中,1:审批通过,2:审批驳回） */
    @Excel(name = "审批状态", readConverterExp = "0=:审批中,1:审批通过,2:审批驳回,3:审批撤销")
    private String approvalStatus;

    /** 删除标识（0:正常 1：删除） */
    private Long delFlag;

    /** 预留字段1 */
    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
    @Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
    @Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
    @Excel(name = "预留字段5")
    private String def5;

    private String approvalCode;

    private String flag;

    private String nickName;

    private String productName;

    //审批类型（0-通过，1-拒绝）
    private String type;

    private String detailId;

    public String getDetailId() {
        return detailId;
    }

    public void setDetailId(String detailId) {
        this.detailId = detailId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }


    private String openIds;

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getApprovalCode() {
        return approvalCode;
    }

    public void setApprovalCode(String approvalCode) {
        this.approvalCode = approvalCode;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    private List<CostEstimationApprovalDetails>  costEstimationApprovalDetailsList;

    private List<CostEstimationProduct> costEstimationProductList;

    private List<CostEstimationApprovalDetailsFlow> flowList;

    private List<InstanceNode> instanceDetails;

    public List<CostEstimationApprovalDetailsFlow> getFlowList() {
        return flowList;
    }

    public void setFlowList(List<CostEstimationApprovalDetailsFlow> flowList) {
        this.flowList = flowList;
    }

    public List<InstanceNode> getInstanceDetails() {
        return instanceDetails;
    }

    public void setInstanceDetails(List<InstanceNode> instanceDetails) {
        this.instanceDetails = instanceDetails;
    }

    public List<CostEstimationProduct> getCostEstimationProductList() {
        return costEstimationProductList;
    }

    public void setCostEstimationProductList(List<CostEstimationProduct> costEstimationProductList) {
        this.costEstimationProductList = costEstimationProductList;
    }

    public List<CostEstimationApprovalDetails> getCostEstimationApprovalDetailsList() {
        return costEstimationApprovalDetailsList;
    }

    public void setCostEstimationApprovalDetailsList(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList) {
        this.costEstimationApprovalDetailsList = costEstimationApprovalDetailsList;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public void setId(Long id)
    {
        this.id = id;
    }

    public Long getId() 
    {
        return id;
    }

    public void setApprovalId(String approvalId) 
    {
        this.approvalId = approvalId;
    }

    public String getApprovalId() 
    {
        return approvalId;
    }

    public void setApprovalNo(String approvalNo) 
    {
        this.approvalNo = approvalNo;
    }

    public String getApprovalNo() 
    {
        return approvalNo;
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

    public void setHasSecond(String hasSecond) 
    {
        this.hasSecond = hasSecond;
    }

    public String getHasSecond() 
    {
        return hasSecond;
    }

    public void setApprovalStatus(String approvalStatus) 
    {
        this.approvalStatus = approvalStatus;
    }

    public String getApprovalStatus() 
    {
        return approvalStatus;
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


    public String getOpenIds() {
        return openIds;
    }

    public void setOpenIds(String openIds) {
        this.openIds = openIds;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("createTime", getCreateTime())
            .append("approvalId", getApprovalId())
            .append("approvalNo", getApprovalNo())
            .append("subject", getSubject())
            .append("scene", getScene())
            .append("hasSecond", getHasSecond())
            .append("approvalStatus", getApprovalStatus())
            .append("createBy", getCreateBy())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("delFlag", getDelFlag())
            .append("def1", getDef1())
            .append("def2", getDef2())
            .append("def3", getDef3())
            .append("def4", getDef4())
            .append("def5", getDef5())
            .toString();
    }
}
