package com.ruoyi.pricemechanismfillingmain.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class PriceMechanismFillingMain extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private String id;

    /** 填报人ID */
    @Excel(name = "填报人ID")
    private String userId;

    /**
     * 部门ID
     */
    private String deptId;

    /** 电话号码 */
    @Excel(name = "电话号码")
    private String userPhone;

    /** 填报人姓名 */
    @Excel(name = "填报人姓名")
    private String userName;

    /** 平台字典key */
//    @Excel(name = "平台字典key")
    private String platformKey;

    /** 平台字典type */
//    @Excel(name = "平台字典type")
    private String platformType;

    /** 平台name */
    @Excel(name = "平台name")
    private String platformName;

    /** 大促等级字典key */
//    @Excel(name = "大促等级字典key")
    private String promotionLevelKey;

    /** 大促等级字典type */
//    @Excel(name = "大促等级字典type")
    private String promotionLevelValue;

    /** 大促等级name */
    @Excel(name = "大促等级name")
    private String promotionLevelName;

    /** 达人名称 */
    @Excel(name = "达人名称")
    private String expertName;

    /** 达人等级字典key */
//    @Excel(name = "达人等级字典key")
    private String expertLevelKey;

    /** 达人等级字典type */
//    @Excel(name = "达人等级字典type")
    private String expertLevelType;

    /** 达人等级name */
    @Excel(name = "达人等级name")
    private String expertLevelName;

    /** 合作频次字典key */
//    @Excel(name = "合作频次字典key")
    private String cooperationFrequencyKey;

    /** 合作频次字典type */
//    @Excel(name = "合作频次字典type")
    private String cooperationFrequencyType;

    /** 合作频次name */
    @Excel(name = "合作频次name")
    private String cooperationFrequencyName;

    /** 优惠方式字典key */
//    @Excel(name = "优惠方式字典key")
    private String discountMethodsKey;

    /** 优惠方式字典type */
//    @Excel(name = "优惠方式字典type")
    private String discountMethodsType;

    /** 优惠方式name */
    @Excel(name = "优惠方式name")
    private String discountMethodsName;

    /** 品牌字典key */
//    @Excel(name = "品牌字典key")
    private String brandDictionaryKey;

    /** 品牌字典type */
//    @Excel(name = "品牌字典type")
    private String brandDictionaryType;

    /** 品牌name */
    @Excel(name = "品牌name")
    private String brandDictionaryName;

    /** 坑位费 */
    @Excel(name = "坑位费")
    private BigDecimal pitFee;

    /** 直播时间 */
    @Excel(name = "直播时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date liveTime;

    /** 佣金比例(%) */
    @Excel(name = "佣金比例(%)")
    private BigDecimal commissionRate;

    /** 直播间名称 */
    @Excel(name = "直播间名称")
    private String liveRoomName;

    /** 坑产预估 */
    @Excel(name = "坑产预估")
    private BigDecimal pitProductionEstimation;

    /** Roi */
    @Excel(name = "Roi")
    private BigDecimal roi;

    /** 机制类型(0：达播；1：自营) */
    @Excel(name = "机制类型",readConverterExp = "0=达播,1=自营")
    private Integer mechanismType;

    /** 审批流ID */
    @Excel(name = "审批流ID")
    private String approvalProcessId;

    /** 机制状态（0:未发起 1:已取消 2:审批中 3:已通过 4:已拒绝） */
    @Excel(name = "机制状态",readConverterExp = "0=未发起,1=已取消,2=审批中,3=已通过,4=已拒绝")
    private Integer mechanismStatus;

    /** 审批结果 */
    @Excel(name = "审批结果")
    private String approvalResult;

    /** 备注 */
    @Excel(name = "备注")
    private String remark;

    /** 审批创建时间 */
    @Excel(name = "审批创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date approvalCreationTime;

    /** 创建人 */
    @Excel(name = "创建人")
    private String createBy;

    /** 更新人 */
    @Excel(name = "更新人")
    private String updateBy;

    /** 更新时间 */
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    /** 删除标识（0:正常 1：删除） */
    @Excel(name = "删除标识（0:正常 1：删除）")
    private Integer delFlag;

    /** 预留字段1 */
//    @Excel(name = "预留字段1")
    private String def1;

    /** 预留字段2 */
//    @Excel(name = "预留字段2")
    private String def2;

    /** 预留字段3 */
//    @Excel(name = "预留字段3")
    private String def3;

    /** 预留字段4 */
//    @Excel(name = "预留字段4")
    private String def4;

    /** 预留字段5 */
//    @Excel(name = "预留字段5")
    private String def5;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @Excel(name = "机制名称")
    private String activityName;

    @Excel(name = "机制直播价")
    private BigDecimal livePrice;

    private String nickName;

    public String getNickName() {
        return nickName;
    }

    public void setNickName(String nickName) {
        this.nickName = nickName;
    }

    public String getActivityName() {
        return activityName;
    }

    public void setActivityName(String activityName) {
        this.activityName = activityName;
    }

    public BigDecimal getLivePrice() {
        return livePrice;
    }

    public void setLivePrice(BigDecimal livePrice) {
        this.livePrice = livePrice;
    }

    private List<String> deptIds;

    public List<String> getDeptIds() {
        return deptIds;
    }

    public void setDeptIds(List<String> deptIds) {
        this.deptIds = deptIds;
    }

    @Excel(name = "机制活动数据")
    private List<PriceMechanismActivity> activities;

    public List<PriceMechanismActivity> getActivities() {
        return activities;
    }

    public void setActivities(List<PriceMechanismActivity> activities) {
        this.activities = activities;
    }

    public String getDeptId() {
        return deptId;
    }

    public void setDeptId(String deptId) {
        this.deptId = deptId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPlatformKey() {
        return platformKey;
    }

    public void setPlatformKey(String platformKey) {
        this.platformKey = platformKey;
    }

    public String getPlatformType() {
        return platformType;
    }

    public void setPlatformType(String platformType) {
        this.platformType = platformType;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public String getPromotionLevelKey() {
        return promotionLevelKey;
    }

    public void setPromotionLevelKey(String promotionLevelKey) {
        this.promotionLevelKey = promotionLevelKey;
    }

    public String getPromotionLevelValue() {
        return promotionLevelValue;
    }

    public void setPromotionLevelValue(String promotionLevelValue) {
        this.promotionLevelValue = promotionLevelValue;
    }

    public String getPromotionLevelName() {
        return promotionLevelName;
    }

    public void setPromotionLevelName(String promotionLevelName) {
        this.promotionLevelName = promotionLevelName;
    }

    public String getExpertName() {
        return expertName;
    }

    public void setExpertName(String expertName) {
        this.expertName = expertName;
    }

    public String getExpertLevelKey() {
        return expertLevelKey;
    }

    public void setExpertLevelKey(String expertLevelKey) {
        this.expertLevelKey = expertLevelKey;
    }

    public String getExpertLevelType() {
        return expertLevelType;
    }

    public void setExpertLevelType(String expertLevelType) {
        this.expertLevelType = expertLevelType;
    }

    public String getExpertLevelName() {
        return expertLevelName;
    }

    public void setExpertLevelName(String expertLevelName) {
        this.expertLevelName = expertLevelName;
    }

    public String getCooperationFrequencyKey() {
        return cooperationFrequencyKey;
    }

    public void setCooperationFrequencyKey(String cooperationFrequencyKey) {
        this.cooperationFrequencyKey = cooperationFrequencyKey;
    }

    public String getCooperationFrequencyType() {
        return cooperationFrequencyType;
    }

    public void setCooperationFrequencyType(String cooperationFrequencyType) {
        this.cooperationFrequencyType = cooperationFrequencyType;
    }

    public String getCooperationFrequencyName() {
        return cooperationFrequencyName;
    }

    public void setCooperationFrequencyName(String cooperationFrequencyName) {
        this.cooperationFrequencyName = cooperationFrequencyName;
    }

    public String getDiscountMethodsKey() {
        return discountMethodsKey;
    }

    public void setDiscountMethodsKey(String discountMethodsKey) {
        this.discountMethodsKey = discountMethodsKey;
    }

    public String getDiscountMethodsType() {
        return discountMethodsType;
    }

    public void setDiscountMethodsType(String discountMethodsType) {
        this.discountMethodsType = discountMethodsType;
    }

    public String getDiscountMethodsName() {
        return discountMethodsName;
    }

    public void setDiscountMethodsName(String discountMethodsName) {
        this.discountMethodsName = discountMethodsName;
    }

    public String getBrandDictionaryKey() {
        return brandDictionaryKey;
    }

    public void setBrandDictionaryKey(String brandDictionaryKey) {
        this.brandDictionaryKey = brandDictionaryKey;
    }

    public String getBrandDictionaryType() {
        return brandDictionaryType;
    }

    public void setBrandDictionaryType(String brandDictionaryType) {
        this.brandDictionaryType = brandDictionaryType;
    }

    public String getBrandDictionaryName() {
        return brandDictionaryName;
    }

    public void setBrandDictionaryName(String brandDictionaryName) {
        this.brandDictionaryName = brandDictionaryName;
    }

    public BigDecimal getPitFee() {
        return pitFee;
    }

    public void setPitFee(BigDecimal pitFee) {
        this.pitFee = pitFee;
    }

    public Date getLiveTime() {
        return liveTime;
    }

    public void setLiveTime(Date liveTime) {
        this.liveTime = liveTime;
    }

    public BigDecimal getCommissionRate() {
        return commissionRate;
    }

    public void setCommissionRate(BigDecimal commissionRate) {
        this.commissionRate = commissionRate;
    }

    public String getLiveRoomName() {
        return liveRoomName;
    }

    public void setLiveRoomName(String liveRoomName) {
        this.liveRoomName = liveRoomName;
    }

    public BigDecimal getPitProductionEstimation() {
        return pitProductionEstimation;
    }

    public void setPitProductionEstimation(BigDecimal pitProductionEstimation) {
        this.pitProductionEstimation = pitProductionEstimation;
    }

    public BigDecimal getRoi() {
        return roi;
    }

    public void setRoi(BigDecimal roi) {
        this.roi = roi;
    }

    public Integer getMechanismType() {
        return mechanismType;
    }

    public void setMechanismType(Integer mechanismType) {
        this.mechanismType = mechanismType;
    }

    public String getApprovalProcessId() {
        return approvalProcessId;
    }

    public void setApprovalProcessId(String approvalProcessId) {
        this.approvalProcessId = approvalProcessId;
    }

    public Integer getMechanismStatus() {
        return mechanismStatus;
    }

    public void setMechanismStatus(Integer mechanismStatus) {
        this.mechanismStatus = mechanismStatus;
    }

    public String getApprovalResult() {
        return approvalResult;
    }

    public void setApprovalResult(String approvalResult) {
        this.approvalResult = approvalResult;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getApprovalCreationTime() {
        return approvalCreationTime;
    }

    public void setApprovalCreationTime(Date approvalCreationTime) {
        this.approvalCreationTime = approvalCreationTime;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getDelFlag() {
        return delFlag;
    }

    public void setDelFlag(Integer delFlag) {
        this.delFlag = delFlag;
    }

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
}
