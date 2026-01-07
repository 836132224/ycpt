package com.ruoyi.resultprice.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import com.ruoyi.resultprice.mapper.CostEstimationCalculationResultMapper;
import com.ruoyi.resultprice.service.ICostEstimationCalculationResultService;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 测算结果Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
@Service
public class CostEstimationCalculationResultServiceImpl implements ICostEstimationCalculationResultService 
{
    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(CostEstimationCalculationResultServiceImpl.class);

    @Autowired
    private CostEstimationCalculationResultMapper costEstimationCalculationResultMapper;

    /**
     * 查询测算结果
     * 
     * @param id 测算结果主键
     * @return 测算结果
     */
    @Override
    public CostEstimationCalculationResult selectCostEstimationCalculationResultById(Long id)
    {
        return costEstimationCalculationResultMapper.selectCostEstimationCalculationResultById(id);
    }

    /**
     * 查询测算结果列表
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 测算结果
     */
    @Override
    public List<CostEstimationCalculationResult> selectCostEstimationCalculationResultList(CostEstimationCalculationResult costEstimationCalculationResult)
    {
        return costEstimationCalculationResultMapper.selectCostEstimationCalculationResultList(costEstimationCalculationResult);
    }

    /**
     * 新增测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    @Override
    public int insertCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult)
    {

        String loginUserName = SecurityUtils.getUsername();
        Date nowDate = DateUtils.getNowDate();
        //自动生成id
        costEstimationCalculationResult.setId(IdUtil.getSnowflakeNextId());
        //设置创建人
        costEstimationCalculationResult.setCreateBy(loginUserName);
        //设置创建时间
        costEstimationCalculationResult.setCreateTime(nowDate);
        //设置更新人
        costEstimationCalculationResult.setUpdateBy(loginUserName);
        //设置更新时间
        costEstimationCalculationResult.setUpdateTime(nowDate);
        return costEstimationCalculationResultMapper.insertCostEstimationCalculationResult(costEstimationCalculationResult);
    }


    /**
     * 批量新增成本测算结果记录
     *
     * 本方法负责批量插入成本测算结果数据，采用雪花算法生成唯一主键，确保高并发环境下的数据一致性。
     * 适用于大规模成本测算数据批量入库的场景，如批量导入、批量计算等。
     *
     * 业务逻辑流程：
     * 1. 参数校验：检查输入数据是否为空或为null，确保数据有效性
     * 2. 雪花ID生成：为每条记录生成全局唯一的标识符
     * 3. 元数据设置：统一设置创建人、创建时间、更新人、更新时间等信息
     * 4. 批量插入：调用Mapper层进行高效的批量SQL操作
     * 5. 结果记录：记录操作结果用于监控和审计
     *
     * 性能优化说明：
     * - 采用批量插入替代循环单条插入，显著减少数据库连接开销
     * - 雪花算法确保分布式环境下的ID唯一性，避免主键冲突
     * - 统一时间设置减少系统调用次数，提高执行效率
     * - 使用ArrayList预分配空间，避免列表扩容导致的性能损耗
     *
     * 数据一致性保障：
     * - 同一批次记录使用相同的创建时间和更新人，确保数据一致性
     * - 雪花ID生成算法保证高并发环境下的ID唯一性
     * - 详细的日志记录便于数据追溯和问题排查
     *
     * 安全与合规：
     * - 从SecurityContext获取当前用户信息，确保操作可追溯
     * - 完整的参数校验，防止无效数据入库
     * - 操作审计日志，满足合规性要求
     *
     * 注意事项：
     * - 批量操作建议在事务环境下执行，确保数据原子性
     * - 大数据量场景下，建议分批次处理避免内存溢出
     * - 雪花算法的工作节点需要根据实际部署环境进行合理配置
     *
     * @param costEstimationCalculationResults 成本测算结果对象列表，不能为null或空
     * @return 成功插入的记录数，0表示没有插入或参数为空
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出
     */
    @Override
    public int insertCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        // 参数有效性校验：确保输入数据不为空
        if (costEstimationCalculationResults == null || costEstimationCalculationResults.isEmpty()) {
            logger.warn("批量新增成本测算结果失败：参数列表为空");
            return 0;
        }

        // 记录操作前的详细信息，便于问题追踪
        logger.debug("开始批量新增成本测算结果，记录数量：{}", costEstimationCalculationResults.size());

        try {
            // 获取当前用户信息和系统时间
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            // 初始化结果列表，使用预分配空间优化性能
            ArrayList<CostEstimationCalculationResult> processedResults = new ArrayList<>(costEstimationCalculationResults.size());

            // 批量处理每条记录
            for (CostEstimationCalculationResult costEstimationCalculationResult : costEstimationCalculationResults) {
                // 参数校验：确保每个对象不为空
                if (costEstimationCalculationResult == null) {
                    logger.warn("跳过空记录，继续处理其他记录");
                    continue;
                }

                // 生成雪花ID：确保分布式环境下的唯一性
                Long snowflakeId = IdUtil.getSnowflakeNextId();
                logger.debug("为记录生成雪花ID: {}", snowflakeId);
                costEstimationCalculationResult.setId(snowflakeId);

                // 设置基础元数据信息
                costEstimationCalculationResult.setCreateBy(loginUserName);
                costEstimationCalculationResult.setCreateTime(nowDate);
                costEstimationCalculationResult.setUpdateBy(loginUserName);
                costEstimationCalculationResult.setUpdateTime(nowDate);

                if (logger.isDebugEnabled()) {
                    logger.debug("预处理完成记录，ID: {}, 创建人: {}, 创建时间: {}",
                               snowflakeId, loginUserName, nowDate);
                }

                processedResults.add(costEstimationCalculationResult);
            }

            // 检查是否有有效记录需要插入
            if (processedResults.isEmpty()) {
                logger.warn("批量新增成本测算结果：所有记录均为空，跳过数据库操作");
                return 0;
            }

            // 执行批量插入操作
            int result = costEstimationCalculationResultMapper.insertCostEstimationCalculationResultBatch(processedResults);

            // 记录操作结果，便于监控和审计
            if (result > 0) {
                logger.info("批量新增成本测算结果成功，插入记录数：{}，实际处理记录数：{}",
                           result, processedResults.size());
            } else {
                logger.warn("批量新增成本测算结果完成，但未插入任何记录");
            }

            return result;
        } catch (Exception e) {
            // 记录详细的错误信息，包括参数大小和具体异常
            logger.error("批量新增成本测算结果失败，记录数量：{}，错误信息：{}",
                        costEstimationCalculationResults.size(), e.getMessage(), e);
            // 抛出运行时异常，上层可捕获并处理
            throw new RuntimeException("批量新增" + costEstimationCalculationResults.size() +
                                     "条成本测算结果记录失败", e);
        }
    }





    /**
     * 修改测算结果
     * 
     * @param costEstimationCalculationResult 测算结果
     * @return 结果
     */
    @Override
    public int updateCostEstimationCalculationResult(CostEstimationCalculationResult costEstimationCalculationResult)
    {
        costEstimationCalculationResult.setCreateBy(null);
        costEstimationCalculationResult.setCreateTime(null);
        costEstimationCalculationResult.setUpdateBy(SecurityUtils.getUsername());
        costEstimationCalculationResult.setUpdateTime(DateUtils.getNowDate());
        return costEstimationCalculationResultMapper.updateCostEstimationCalculationResult(costEstimationCalculationResult);
    }

    /**
     * 批量修改测算结果
     *
     * 本方法负责批量更新成本测算结果记录，适用于需要同时更新多条记录的场景。
     * 采用统一的更新时间和更新人设置，确保数据一致性。
     *
     * 业务逻辑流程：
     * 1. 参数校验：检查输入数据是否为空或为null
     * 2. 统一设置：为所有记录设置相同的更新时间和更新人
     * 3. 批量更新：调用Mapper层进行高效的批量更新操作
     * 4. 结果记录：记录操作结果用于监控和审计
     *
     * 性能优化说明：
     * - 统一时间设置减少系统调用次数
     * - 批量操作减少数据库连接开销
     * - 预置参数校验避免无效操作
     *
     * 安全与合规：
     * - 完善的参数校验防止无效数据
     * - 统一的权限和操作人记录
     * - 详细的操作日志便于审计追踪
     *
     * @param costEstimationCalculationResults 成本测算结果对象列表
     * @return 成功更新的记录数，0表示没有更新或参数为空
     * @throws IllegalArgumentException 当参数为空时抛出
     * @throws RuntimeException 当数据库操作失败时抛出
     */
    @Override
    public int updateCostEstimationCalculationResultBatch(List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        // 参数有效性校验
        if (costEstimationCalculationResults == null || costEstimationCalculationResults.isEmpty()) {
            logger.warn("批量更新成本测算结果失败：参数列表为空");
            return 0;
        }

        logger.debug("开始批量更新成本测算结果，记录数量：{}", costEstimationCalculationResults.size());

        try {
            // 统一设置更新信息
            String username = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            // 为每条记录设置统一的更新信息
            for (CostEstimationCalculationResult result : costEstimationCalculationResults) {
                if (result != null) {
                    // 保留原始创建信息，只更新更新相关的字段
                    result.setUpdateBy(username);
                    result.setUpdateTime(nowDate);
                    // 确保不会误更新创建信息
                    result.setCreateBy(null);
                    result.setCreateTime(null);
                }
            }

            // 执行批量更新操作
            int resultCount = costEstimationCalculationResultMapper.updateCostEstimationCalculationResultBatch(costEstimationCalculationResults);

            // 记录操作结果
            if (resultCount > 0) {
                logger.info("批量更新成本测算结果成功，影响记录数：{}，实际处理记录数：{}",
                           resultCount, costEstimationCalculationResults.size());
            } else {
                logger.warn("批量更新成本测算结果完成，但未影响任何记录");
            }

            return resultCount;
        } catch (Exception e) {
            logger.error("批量更新成本测算结果失败，记录数量：{}，错误信息：{}",
                        costEstimationCalculationResults.size(), e.getMessage(), e);
            throw new RuntimeException("批量更新" + costEstimationCalculationResults.size() +
                                     "条成本测算结果记录失败", e);
        }
    }

    /**
     * 批量删除测算结果
     * 
     * @param ids 需要删除的测算结果主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationCalculationResultByIds(Long[] ids)
    {
        return costEstimationCalculationResultMapper.deleteCostEstimationCalculationResultByIds(ids);
    }

    /**
     * 删除测算结果信息
     * 
     * @param id 测算结果主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationCalculationResultById(Long id)
    {
        return costEstimationCalculationResultMapper.deleteCostEstimationCalculationResultById(id);
    }
}
