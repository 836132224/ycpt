package com.ruoyi.approval.detail.mapper;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.vo.SysUserDetails;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 成本测算审批明细Mapper接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalDetailsMapper 
{
    /**
     * 查询成本测算审批明细
     * 
     * @param id 成本测算审批明细主键
     * @return 成本测算审批明细
     */
    public CostEstimationApprovalDetails selectCostEstimationApprovalDetailsById(Long id);

    /**
     * 查询成本测算审批明细列表
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 成本测算审批明细集合
     */
    public List<CostEstimationApprovalDetails> selectCostEstimationApprovalDetailsList(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 新增成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    public int insertCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 修改成本测算审批明细
     * 
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    public int updateCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails);

    /**
     * 删除成本测算审批明细
     * 
     * @param id 成本测算审批明细主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsById(Long id);

    /**
     * 批量删除成本测算审批明细
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsByIds(Long[] ids);

    /**
     * 根据审批编号查询详情列表
     * @param approvalId
     * @return
     */
    List<CostEstimationApprovalDetails> selectDetailsListByApprovalNo(String approvalId);

    /**
     * 批量新增产品到测算基础信息列表
     * @param costEstimationApprovalDetailsList
     * @return
     */
    int addBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList);

    @DataSource(DataSourceType.MASTER)
    int countNumber();

    /**
     * 西巨审批人详情
     * @param userId
     * @return
     */
    @DataSource(DataSourceType.MASTER)
    List<SysUserDetails> selectUserDetails();



    /**
     * 陕巨数量
     * @return
     */
    @DataSource(DataSourceType.MASTER)
    int countSJNumber();

    /**
     * 陕巨审批人详情
     * @param userId
     * @return
     */
    @DataSource(DataSourceType.MASTER)
    List<SysUserDetails> selectSJUserDetails();

    int deleteBatchByApprovalNo(String approvalNo);

    /**
     * 根据主表ID查询子表数据
     *
     * @param id 主表ID
     * @return List<CostEstimationApprovalDetails>
     */
    List<CostEstimationApprovalDetails> selectByMainId(Long approvalId);

    /**
     * 更新预估成本开发阶段和备注字段
     * @param details
     * @return
     */
    int updateDevAndRemark(CostEstimationApprovalDetails details);

    List<CostEstimationApprovalDetails> selectByMainIds(@Param("mainIds") List<Long> mainIds);
}
