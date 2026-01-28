package com.ruoyi.approval.detail.service;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.instances.dto.ApprovalNode;

import java.util.List;

/**
 * 成本测算审批明细Service接口
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
public interface ICostEstimationApprovalDetailsService 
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
     * 批量修改成本测算审批明细
     *
     * 本方法使用Doris数据库事务特性，确保批量更新的原子性和一致性。
     * 采用高效的数据层批量更新策略，相比单条循环更新显著提升性能。
     *
     * 核心特性：
     * - 事务保证：所有更新操作作为一个原子事务执行
     * - 高效性能：使用数据库层面的CASE WHEN语句实现批量更新
     * - 智能处理：统一更新时间设置，避免多次系统调用
     * - 完备校验：参数空值检查和异常处理机制
     *
     * @param costEstimationApprovalDetails 成本测算审批明细列表，不能为null或空
     * @return 成功更新的记录数，0表示没有更新或参数为空
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出，并触发事务回滚
     */
    public int updateCostEstimationApprovalDetailsBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetails);

    /**
     * 批量删除成本测算审批明细
     *
     * @param ids 需要删除的成本测算审批明细主键集合
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsByIds(Long[] ids);

    /**
     * 删除成本测算审批明细信息
     *
     * @param id 成本测算审批明细主键
     * @return 结果
     */
    public int deleteCostEstimationApprovalDetailsById(Long id);

    /**
     * 批量新增成本测算审批明细
     *
     * 本方法采用Doris数据库事务特性进行批量插入操作，使用雪花算法生成唯一主键。
     * 确保在分布式环境下的数据一致性和主键唯一性。
     *
     * 核心特性：
     * - 事务保证：所有插入操作作为一个原子事务执行
     * - 主键生成：雪花算法确保分布式环境下的ID唯一性
     * - 高效性能：批量插入替代单条循环插入
     * - 完备校验：参数空值检查和异常处理机制
     *
     * @param costEstimationApprovalDetailsList 成本测算审批明细列表，不能为null或空
     * @return 成功插入的记录数，0表示没有插入或参数为空
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出，并触发事务回滚
     */
    int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList);

    /**
     * 根据主表id获取明细数据
     *
     * @param id 主表ID
     * @return 成本测算审批明细列表
     */
    List<CostEstimationApprovalDetails> selectByMainId(Long id);

    /**
     * 根据节点ID查询审批节点信息
     *
     * @param nodeId 节点ID
     * @return 审批节点信息
     */
    ApprovalNode selectWorkhorseByLeader(String nodeId);
}
