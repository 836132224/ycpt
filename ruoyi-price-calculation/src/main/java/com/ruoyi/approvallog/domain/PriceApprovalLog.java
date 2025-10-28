package com.ruoyi.approvallog.domain;

import com.alibaba.fastjson2.JSONObject;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import org.w3c.dom.stylesheets.LinkStyle;

import java.util.List;

/**
 * 流程审批日志对象 price_approval_log
 * 
 * @author ruoyi
 * @date 2025-10-21
 */
public class PriceApprovalLog extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    /** 审批编号 */
    @Excel(name = "审批编号")
    private String approvalNo;

    /** 合同价格明细表id */
    @Excel(name = "合同价格明细表id")
    private Long detailId;


    /** 用户id */
    @Excel(name = "用户id")
    private String userId;

    /** 判定结果 */
    @Excel(name = "判定结果")
    private String judgmentResult;

    /** 审批意见 */
    @Excel(name = "审批意见")
    private String approvalComments;

    /** 飞书审批id */
    @Excel(name = "飞书审批id")
    private String approvalId;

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

    /** 预留字段6 */
    @Excel(name = "预留字段6")
    private String def6;

    /** 预留字段7 */
    @Excel(name = "预留字段7")
    private String def7;

    /** 预留字段8 */
    @Excel(name = "预留字段8")
    private String def8;

    /** 预留字段9 */
    @Excel(name = "预留字段9")
    private String def9;

    /** 预留字段10 */
    @Excel(name = "预留字段10")
    private String def10;

    /** 任务id */
    private String taskId;

    private String grossMargin;

    private String grossMarginEvaluation;

    public String getGrossMargin() {
        return grossMargin;
    }

    public void setGrossMargin(String grossMargin) {
        this.grossMargin = grossMargin;
    }

    public String getGrossMarginEvaluation() {
        return grossMarginEvaluation;
    }

    public void setGrossMarginEvaluation(String grossMarginEvaluation) {
        this.grossMarginEvaluation = grossMarginEvaluation;
    }

    private List<JSONObject> detailIdList;

    private List<String> commentList;

    public List<JSONObject> getDetailIdList() {
        return detailIdList;
    }

    public void setDetailIdList(List<JSONObject> detailIdList) {
        this.detailIdList = detailIdList;
    }

    public List<String> getCommentList() {
        return commentList;
    }

    public void setCommentList(List<String> commentList) {
        this.commentList = commentList;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public void setApprovalNo(String approvalNo) 
    {
        this.approvalNo = approvalNo;
    }

    public String getApprovalNo() 
    {
        return approvalNo;
    }

    public void setDetailId(Long detailId) 
    {
        this.detailId = detailId;
    }

    public Long getDetailId() 
    {
        return detailId;
    }

    public void setUserId(String userId)
    {
        this.userId = userId;
    }

    public String getUserId()
    {
        return userId;
    }

    public void setJudgmentResult(String judgmentResult) 
    {
        this.judgmentResult = judgmentResult;
    }

    public String getJudgmentResult() 
    {
        return judgmentResult;
    }

    public void setApprovalComments(String approvalComments) 
    {
        this.approvalComments = approvalComments;
    }

    public String getApprovalComments() 
    {
        return approvalComments;
    }

    public void setApprovalId(String approvalId) 
    {
        this.approvalId = approvalId;
    }

    public String getApprovalId() 
    {
        return approvalId;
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

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("approvalNo", getApprovalNo())
                .append("detailId", getDetailId())
                .append("userId", getUserId())
                .append("judgmentResult", getJudgmentResult())
                .append("approvalComments", getApprovalComments())
                .append("approvalId", getApprovalId())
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
