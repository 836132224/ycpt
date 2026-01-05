package com.ruoyi.approval.detail.service.impl;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.detail.service.ICostEstimationApprovalDetailsService;
import com.ruoyi.approval.instances.dto.ApprovalNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 成本测算审批明细Service业务层处理
 *
 * @author ruoyi
 * @date 2025-07-02
 */
@Service
public class CostEstimationApprovalDetailsServiceImpl implements ICostEstimationApprovalDetailsService
{
    private static final Logger logger = LoggerFactory.getLogger(CostEstimationApprovalDetailsServiceImpl.class);

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper costEstimationApprovalInstanceDetailMapper;

    /**
     * 查询成本测算审批明细
     *
     * @param id 成本测算审批明细主键
     * @return 成本测算审批明细
     */
    @Override
    public CostEstimationApprovalDetails selectCostEstimationApprovalDetailsById(Long id)
    {
        return costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsById(id);
    }

    /**
     * 查询成本测算审批明细列表
     *
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 成本测算审批明细
     */
    @Override
    public List<CostEstimationApprovalDetails> selectCostEstimationApprovalDetailsList(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        return costEstimationApprovalDetailsMapper.selectCostEstimationApprovalDetailsList(costEstimationApprovalDetails);
    }

    /**
     * 新增成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    @Override
    public int insertCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        costEstimationApprovalDetails.setCreateTime(DateUtils.getNowDate());
        return costEstimationApprovalDetailsMapper.insertCostEstimationApprovalDetails(costEstimationApprovalDetails);
    }

    /**
     * 修改成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细
     * @return 结果
     */
    @Override
    public int updateCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        costEstimationApprovalDetails.setUpdateTime(DateUtils.getNowDate());
        return costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetails(costEstimationApprovalDetails);
    }


    /**
     * 批量修改成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细列表
     * @return 成功更新的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCostEstimationApprovalDetailsBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetails)
    {
        if (costEstimationApprovalDetails == null || costEstimationApprovalDetails.isEmpty()) {
            logger.warn("批量更新请求参数为空，跳过处理");
            return 0;
        }
        try {
            Date nowDate = DateUtils.getNowDate();
            costEstimationApprovalDetails.forEach(item -> item.setUpdateTime(nowDate));
            int result = costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetailsBatch(costEstimationApprovalDetails);
            logger.info("批量更新成本测算审批明细成功，影响记录数：{}", result);
            return result;
        } catch (Exception e) {
            logger.error("批量更新成本测算审批明细失败", e);
            throw new RuntimeException("批量更新成本测算审批明细失败", e);
        }
    }




    /**
     * 批量删除成本测算审批明细
     *
     * @param ids 需要删除的成本测算审批明细主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsByIds(Long[] ids)
    {
        return costEstimationApprovalDetailsMapper.deleteCostEstimationApprovalDetailsByIds(ids);
    }

    /**
     * 删除成本测算审批明细信息
     *
     * @param id 成本测算审批明细主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationApprovalDetailsById(Long id)
    {
        return costEstimationApprovalDetailsMapper.deleteCostEstimationApprovalDetailsById(id);
    }

    /**
     * 批量新增成本测算审批明细
     *
     * @param costEstimationApprovalDetailsList 成本测算审批明细列表
     * @return 成功插入的记录数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList) {
        if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.isEmpty()) {
            logger.warn("批量新增请求参数为空，跳过处理");
            return 0;
        }

        try {
            // 设置工作节点ID（单次设置即可）
            SnowflakeIdGenerator.setWorkerId(1);

            Date nowDate = DateUtils.getNowDate();
            for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                // 生成雪花ID
                long id = SnowflakeIdGenerator.nextId();
                logger.debug("生成的雪花ID: {}", id);
                costEstimationApprovalDetails.setId(id);
                costEstimationApprovalDetails.setCreateTime(nowDate);
                costEstimationApprovalDetails.setCreateBy("admin"); // TODO: 建议从SecurityContext获取当前用户
                costEstimationApprovalDetails.setUpdateTime(nowDate);
                costEstimationApprovalDetails.setUpdateBy("admin"); // TODO: 建议从SecurityContext获取当前用户
            }

            int result = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);
            logger.info("批量新增成本测算审批明细成功，插入记录数：{}", result);
            return result;
        } catch (Exception e) {
            logger.error("批量新增成本测算审批明细失败", e);
            throw new RuntimeException("批量新增成本测算审批明细失败", e);
        }
    }

    /**
     * 根据主表id查询子表数据
     *
     * @param id 主表ID
     * @return 成本测算审批明细列表
     */
    @Override
    public List<CostEstimationApprovalDetails> selectByMainId(Long id) {
        if (id == null) {
            logger.warn("根据主表ID查询时参数为空");
            throw new IllegalArgumentException("主表ID不能为空");
        }
        return costEstimationApprovalDetailsMapper.selectByMainId(id);
    }

    /**
     * 根据节点ID查询审批节点信息
     *
     * @param nodeId 节点ID
     * @return 审批节点信息
     */
    @Override
    public ApprovalNode selectWorkhorseByLeader(String nodeId) {
        if (nodeId == null || nodeId.trim().isEmpty()) {
            logger.warn("查询审批节点信息时节点ID为空");
            throw new IllegalArgumentException("节点ID不能为空");
        }
        return costEstimationApprovalInstanceDetailMapper.getWorkhorseByLeader(nodeId);
    }
}
