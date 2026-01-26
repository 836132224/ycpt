package com.ruoyi.approval.main.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.product.domain.CostEstimationProduct;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * 成本测算审批主对象 cost_estimation_approval_main
 *
 */
@Data
public class CostEstimationApprovalMain extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 审批主键ID
     */
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Long id;

    /**
     * 审批实例审批id
     */
    @Excel(name = "审批实例审批id")
    private String approvalId;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 审批单号
     */
    @Excel(name = "审批单号")
    private String approvalNo;

    /**
     * 主体（陕巨,西巨）
     */
    @Excel(name = "主体", readConverterExp = "陕巨,西巨")
    private String subject;

    /**
     * 测算场景（老品升级、新品开发）
     */
    @Excel(name = "测算场景", readConverterExp = "老品升级、新品开发")
    private String scene;

    /**
     * 二次测算（1:是 0：否）
     */
    @Excel(name = "二次测算", readConverterExp = "1:是,0：否")
    private String hasSecond;

    /**
     * 审批状态（0:审批中,1:审批通过,2:审批驳回）
     */
    @Excel(name = "审批状态", readConverterExp = "0=:审批中,1:审批通过,2:审批驳回,3:审批撤销")
    private String approvalStatus;

    /**
     * 删除标识（0:正常 1：删除）
     */
    private Long delFlag;

    /**
     * 预留字段1
     */
    @Excel(name = "预留字段1")
    private String def1;

    /**
     * 预留字段2
     */
    @Excel(name = "预留字段2")
    private String def2;

    /**
     * 预留字段3
     */
    @Excel(name = "预留字段3")
    private String def3;

    /**
     * 预留字段4
     */
    @Excel(name = "预留字段4")
    private String def4;

    /**
     * 预留字段5
     */
    @Excel(name = "预留字段5")
    private String def5;

    private String approvalCode;

    private String flag;

    private String nickName;

    /** 产品名称 */
    private String productName;

    /** 规格 */
    private String specs;

    //审批类型（0-通过，1-拒绝）
    private String type;

    private String detailId;

    private String openIds;

    private String userId;

    private String userName;

    //用于区分新旧数据
    private String version;

    //抄送或全部  默认0全部
    private String copy;

    private List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList = new ArrayList<>();

    private List<CostEstimationProduct> costEstimationProductList;

    private List<CostEstimationApprovalDetailsFlow> flowList;

    private List<InstanceNode> instanceDetails;

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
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
