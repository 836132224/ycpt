package com.ruoyi.org.feishuemployee.domain;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 员工信息对象 feishu_employee
 * 
 * @author ruoyi
 * @date 2025-05-16
 */
public class FeishuEmployee extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 员工ID（飞书的user_id） */
    private String id;

    /** 员工姓名 */
    @Excel(name = "员工姓名")
    private String name;

    /** 上级领导ID(飞书的leader_user_id) */
    @Excel(name = "上级领导ID(飞书的leader_user_id)")
    private String leaderId;

    /** 城市 */
    @Excel(name = "城市")
    private String city;

    /** 国家 */
    @Excel(name = "国家")
    private String country;

    /** 自定义属性 */
    @Excel(name = "自定义属性")
    private String customAttrs;

    /** 所属部门列表 */
    @Excel(name = "所属部门列表")
    private String departmentIds;

    /** 描述 */
    @Excel(name = "描述")
    private String description;

    /** 邮箱 */
    @Excel(name = "邮箱")
    private String email;

    /** 员工编号 */
    @Excel(name = "员工编号")
    private String employeeNo;

    /** 员工类型 */
    @Excel(name = "员工类型")
    private Long employeeType;

    /** 性别 */
    @Excel(name = "性别")
    private Long gender;

    /** 是否租户管理员 */
    @Excel(name = "是否租户管理员")
    private String isTenantManager;

    /** 职位 */
    @Excel(name = "职位")
    private String jobTitle;

    /** 入职时间（时间戳） */
    @Excel(name = "入职时间", readConverterExp = "时=间戳")
    private String joinTime;

    /** 手机号 */
    @Excel(name = "手机号")
    private String mobile;

    /** 部门排序信息 */
    @Excel(name = "部门排序信息")
    private String deptId;

    /** 人员状态 */
    @Excel(name = "人员状态")
    private String status;

    /** unionId */
    @Excel(name = "unionId")
    private String unionId;

    /** 工位 */
    @Excel(name = "工位")
    private String workStation;

    /** 手机号是否可见 */
    @Excel(name = "手机号是否可见")
    private String mobileVisible;

    /** openId */
    @Excel(name = "openId")
    private String openId;

    public void setId(String id) 
    {
        this.id = id;
    }

    public String getId() 
    {
        return id;
    }

    public void setName(String name) 
    {
        this.name = name;
    }

    public String getName() 
    {
        return name;
    }

    public void setLeaderId(String leaderId) 
    {
        this.leaderId = leaderId;
    }

    public String getLeaderId() 
    {
        return leaderId;
    }

    public void setCity(String city) 
    {
        this.city = city;
    }

    public String getCity() 
    {
        return city;
    }

    public void setCountry(String country) 
    {
        this.country = country;
    }

    public String getCountry() 
    {
        return country;
    }

    public void setCustomAttrs(String customAttrs) 
    {
        this.customAttrs = customAttrs;
    }

    public String getCustomAttrs() 
    {
        return customAttrs;
    }

    public void setDepartmentIds(String departmentIds) 
    {
        this.departmentIds = departmentIds;
    }

    public String getDepartmentIds() 
    {
        return departmentIds;
    }

    public void setDescription(String description) 
    {
        this.description = description;
    }

    public String getDescription() 
    {
        return description;
    }

    public void setEmail(String email) 
    {
        this.email = email;
    }

    public String getEmail() 
    {
        return email;
    }

    public void setEmployeeNo(String employeeNo) 
    {
        this.employeeNo = employeeNo;
    }

    public String getEmployeeNo() 
    {
        return employeeNo;
    }

    public void setEmployeeType(Long employeeType) 
    {
        this.employeeType = employeeType;
    }

    public Long getEmployeeType() 
    {
        return employeeType;
    }

    public void setGender(Long gender) 
    {
        this.gender = gender;
    }

    public Long getGender() 
    {
        return gender;
    }

    public void setIsTenantManager(String isTenantManager) 
    {
        this.isTenantManager = isTenantManager;
    }

    public String getIsTenantManager() 
    {
        return isTenantManager;
    }

    public void setJobTitle(String jobTitle) 
    {
        this.jobTitle = jobTitle;
    }

    public String getJobTitle() 
    {
        return jobTitle;
    }

    public void setJoinTime(String joinTime) 
    {
        this.joinTime = joinTime;
    }

    public String getJoinTime() 
    {
        return joinTime;
    }

    public void setMobile(String mobile) 
    {
        this.mobile = mobile;
    }

    public String getMobile() 
    {
        return mobile;
    }

    public void setDeptId(String deptId) 
    {
        this.deptId = deptId;
    }

    public String getDeptId() 
    {
        return deptId;
    }

    public void setStatus(String status) 
    {
        this.status = status;
    }

    public String getStatus() 
    {
        return status;
    }

    public void setUnionId(String unionId) 
    {
        this.unionId = unionId;
    }

    public String getUnionId() 
    {
        return unionId;
    }

    public void setWorkStation(String workStation) 
    {
        this.workStation = workStation;
    }

    public String getWorkStation() 
    {
        return workStation;
    }

    public void setMobileVisible(String mobileVisible) 
    {
        this.mobileVisible = mobileVisible;
    }

    public String getMobileVisible() 
    {
        return mobileVisible;
    }

    public void setOpenId(String openId) 
    {
        this.openId = openId;
    }

    public String getOpenId() 
    {
        return openId;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("id", getId())
            .append("name", getName())
            .append("leaderId", getLeaderId())
            .append("city", getCity())
            .append("country", getCountry())
            .append("customAttrs", getCustomAttrs())
            .append("departmentIds", getDepartmentIds())
            .append("description", getDescription())
            .append("email", getEmail())
            .append("employeeNo", getEmployeeNo())
            .append("employeeType", getEmployeeType())
            .append("gender", getGender())
            .append("isTenantManager", getIsTenantManager())
            .append("jobTitle", getJobTitle())
            .append("joinTime", getJoinTime())
            .append("mobile", getMobile())
            .append("deptId", getDeptId())
            .append("status", getStatus())
            .append("unionId", getUnionId())
            .append("workStation", getWorkStation())
            .append("mobileVisible", getMobileVisible())
            .append("openId", getOpenId())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .toString();
    }
}
