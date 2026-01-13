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
     * 批量更新成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细列表
     * @return 成功更新的记录数
     */
    public int updateCostEstimationApprovalDetailsBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetails);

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
     *
     * @param approvalId 审批编号
     * @return 成本测算审批明细列表
     */
    List<CostEstimationApprovalDetails> selectDetailsListByApprovalNo(String approvalId);

    /**
     * 批量新增产品到测算基础信息列表
     *
     * @param costEstimationApprovalDetailsList 成本测算审批明细列表
     * @return 成功插入的记录数
     */
    int addBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList);

    /**
     * 统计西巨审批人数量
     *
     * @return 审批人数量
     */
    @DataSource(DataSourceType.MASTER)
    int countNumber();

    /**
     * 查询西巨审批人详情
     *
     * @return 审批人详情列表
     */
    @DataSource(DataSourceType.MASTER)
    List<SysUserDetails> selectUserDetails();

    /**
     * 统计陕巨审批人数量
     *
     * @return 审批人数量
     */
    @DataSource(DataSourceType.MASTER)
    int countSJNumber();

    /**
     * 查询陕巨审批人详情
     *
     * @return 审批人详情列表
     */
    @DataSource(DataSourceType.MASTER)
    List<SysUserDetails> selectSJUserDetails();

    /**
     * 根据审批编号批量删除
     *
     * @param approvalNo 审批编号
     * @return 成功删除的记录数
     */
    int deleteBatchByApprovalNo(String approvalNo);

    /**
     * 根据主表ID查询子表数据
     *
     * @param approvalId 主表ID
     * @return 成本测算审批明细列表
     */
    List<CostEstimationApprovalDetails> selectByMainId(Long approvalId);

    /**
     * 更新预估成本开发阶段和备注字段
     *
     * @param details 成本测算审批明细
     * @return 成功更新的记录数
     */
    int updateDevAndRemark(CostEstimationApprovalDetails details);

    List<CostEstimationApprovalDetails> selectByMainIds(@Param("mainIds") List<Long> mainIds);
    /**
     * 批量插入审批明细数据
     *
     * @param list 成本测算审批明细列表
     * @return 成功插入的记录数
     */
    int insertBatch(List<CostEstimationApprovalDetails> list);
}
