package com.ruoyi.approvalprocess.mapper;

import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;

import java.util.List;

/**
 * 流程确认Mapper接口
 * 
 * @author 殷瑜泰
 *
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalDetailsProcessMapper 
{
    /**
     * 查询流程确认
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 流程确认
     */
    public CostEstimationApprovalDetailsProcess selectCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId);

    /**
     * 查询流程确认列表
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 流程确认集合
     */
    public List<CostEstimationApprovalDetailsProcess> selectCostEstimationApprovalDetailsProcessList(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);

    /**
     * 新增流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    public int insertCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);




    /**
     * 批量新增流程确认
     *
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    public int insertCostEstimationApprovalDetailsProcessBatch(List<CostEstimationApprovalDetailsProcess> costEstimationApprovalDetailsProcess);

    /**
     * 修改流程确认
     * 
     * @param costEstimationApprovalDetailsProcess 流程确认
     * @return 结果
     */
    public int updateCostEstimationApprovalDetailsProcess(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess);

    /**
     * 删除流程确认
     * 
     * @param approvalDetailsId 流程确认主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsId(Long approvalDetailsId);

    /**
     * 批量删除流程确认
     * 
     * @param approvalDetailsIds 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsProcessByApprovalDetailsIds(Long[] approvalDetailsIds);
}
