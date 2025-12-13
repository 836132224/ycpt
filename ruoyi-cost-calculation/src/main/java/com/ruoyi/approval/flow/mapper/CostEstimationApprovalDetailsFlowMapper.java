package com.ruoyi.approval.flow.mapper;

import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.dto.ApprovalRequestDto;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 人员确认Mapper接口
 * 
 * @author 殷瑜泰
 * @date 2025-07-03
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalDetailsFlowMapper 
{
    /**
     * 查询人员确认
     * 
     * @param id 人员确认主键
     * @return 人员确认
     */
    public CostEstimationApprovalDetailsFlow selectCostEstimationApprovalDetailsFlowById(Long id);

    /**
     * 查询人员确认列表
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 人员确认集合
     */
    @DataScope(deptAlias = "d", userAlias = "su")
    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowList(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);
    @DataScope()
    public List<CostEstimationApprovalDetailsFlow> selectCostEstimationApprovalDetailsFlowListFor1(BaseEntity map);


     List<Map<String,String>> selectApprovalCountByLoginName(String loginName);

    /**
     * 新增人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    public int insertCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);

    /**
     * 修改人员确认
     * 
     * @param costEstimationApprovalDetailsFlow 人员确认
     * @return 结果
     */
    public int updateCostEstimationApprovalDetailsFlow(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);

    /**
     * 删除人员确认
     * 
     * @param id 人员确认主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsFlowById(Long approvalDetailsId);

    /**
     * 批量删除人员确认
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsFlowByIds(Long[] ids);

    int batchInsert(List<CostEstimationApprovalDetailsFlow> flowList);

    @DataScope()
    ApprovalRequestDto selectApprovalParams(BaseEntity map);

    List<CostEstimationApprovalDetailsFlow> selectFlowList(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow);

    CostEstimationApprovalDetailsFlow selectDetailsFlow(CostEstimationApprovalDetailsFlow flow);

    int updateStatus(CostEstimationApprovalDetailsFlow flow);

    int updateStatusByDetailIdAndLoginName(CostEstimationApprovalDetailsFlow flow);

    CostEstimationApprovalDetailsFlow selectFlowByDetailIdAndLoginName(@Param("approvalDetailsId") String approvalDetailsId,
                                                                       @Param("loginName") String loginName);

    /**
     * 批量更新填报状态
     * @param flowList 需要更新的流程列表
     * @return 更新结果
     */
    int batchUpdateFillStatusByDetailIdAndLoginName(List<CostEstimationApprovalDetailsFlow> flowList);

    List<CostEstimationApprovalDetailsFlow> selectList();
}
