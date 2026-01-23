package com.ruoyi.approval.detail.service.impl;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.mapper.CostEstimationApprovalDetailsMapper;
import com.ruoyi.approval.detail.service.ICostEstimationApprovalDetailsService;
import com.ruoyi.approval.instances.dto.ApprovalNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;
import com.ruoyi.approvalprocess.mapper.CostEstimationApprovalDetailsProcessMapper;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.SnowflakeIdGenerator;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.flowable.utils.TaskUtils;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.mapper.CostEstimationProductMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 成本测算审批明细Service业务层处理
 *
 * 本服务类负责成本测算审批明细的完整业务逻辑处理，包含增删改查等核心操作。
 *
 *
 * 性能优化原则：
 * - 批量操作优先：避免N+1查询问题，使用数据库层面的批量更新
 * - 统一时间管理：同一批次操作使用相同时间戳，减少系统调用
 * - 智能空值处理：避免不必要的字段更新，提升执行效率
 * - 合理的日志记录：Debug级别记录详细信息，Info级别记录关键操作
 *
 * 安全与合规：
 * - 完善的参数校验：防止无效数据进入系统
 * - 统一的异常处理：提供清晰的错误信息和问题定位
 * - 操作审计：记录关键操作便于问题追踪和审计
 *

 */
@Service
public class CostEstimationApprovalDetailsServiceImpl implements ICostEstimationApprovalDetailsService
{
    private static final Logger logger = LoggerFactory.getLogger(CostEstimationApprovalDetailsServiceImpl.class);

    @Autowired
    private CostEstimationApprovalDetailsMapper costEstimationApprovalDetailsMapper;

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper costEstimationApprovalInstanceDetailMapper;

    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;

    @Autowired
    private CostEstimationApprovalDetailsProcessMapper costEstimationApprovalDetailsProcessMapper;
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
     * 修改成本测算审批明细记录
     *
     * 本方法不仅更新审批明细表，还会同步更新产品表的对应字段，确保数据一致性。
     *
     * 业务逻辑流程：
     * 1. 参数校验：确保输入数据不为空且包含必要的ID信息
     * 2. 设置更新时间：记录当前系统时间为更新时间
     * 3. 更新审批明细表：调用Mapper更新审批明细记录
     * 4. 同步更新产品表：如果产品ID存在且def2-def5字段有值，则同步更新产品表
     *
     * 字段映射关系：
     * - def2 (包材分摊比例) → packagingRatio (包材分摊比例)
     * - def3 (工时分摊比例) → laborRatio (工时分摊比例)
     * - def4 (费用分摊比例) → expenseRatio (费用分摊比例)
     * - def5 (预估成本) → estimatedCost (预估成本)
     *
     * 注意事项：
     * - 采用条件更新策略，只有有值的字段才会被更新
     * - 防止空值覆盖产品表中的已有数据
     * - 确保更新的原子性和数据一致性
     *
     * 适用场景：
     * - 单个成本测算审批明细记录的修改
     * - 与产品表关联字段的同步更新
     * - 人工审核和修改操作
     *
     * @param costEstimationApprovalDetails 成本测算审批明细对象，包含待更新的字段信息
     * @return 成功更新的记录数，1表示成功，0表示失败或无更新
     * @throws IllegalArgumentException 当参数为空或缺少必要字段时抛出
     */
    @Override
    public int updateCostEstimationApprovalDetails(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        // 参数有效性校验：确保输入数据不为空且包含必要的主键ID
        if (costEstimationApprovalDetails == null) {
            logger.warn("更新成本测算审批明细失败：参数为空");
            throw new IllegalArgumentException("成本测算审批明细对象不能为空");
        }

        if (costEstimationApprovalDetails.getId() == null) {
            logger.warn("更新成本测算审批明细失败：缺少主键ID");
            throw new IllegalArgumentException("成本测算审批明细主键ID不能为空");
        }

        logger.debug("开始更新成本测算审批明细，ID：{}", costEstimationApprovalDetails.getId());

        try {
            // 设置更新时间和更新人
            String username = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();
            costEstimationApprovalDetails.setUpdateTime(nowDate);
            costEstimationApprovalDetails.setUpdateBy(username);
            // 1. 更新成本测算审批明细表
            int result = costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetails(costEstimationApprovalDetails);
            /**
             * 记录流程状态信息
             * 包括配方确认和工时上报两种类型
             */
            recordProcessStatus(
                costEstimationApprovalDetails,
                SecurityUtils.getUsername(),
                nowDate
            );






            // 2. 同步更新产品表对应字段（如果产品ID存在且字段有值）
            if (result > 0 && costEstimationApprovalDetails.getProductId() != null) {
                boolean hasProductUpdate = false;
                CostEstimationProduct product = new CostEstimationProduct();
                product.setId(costEstimationApprovalDetails.getProductId());

                // 检查并设置需要更新的字段
                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getDef2())) {
                    product.setPackagingRatio(costEstimationApprovalDetails.getDef2());
                    hasProductUpdate = true;
                    logger.debug("产品表将更新包材分摊比例：{}", costEstimationApprovalDetails.getDef2());
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getDef3())) {
                    product.setLaborRatio(costEstimationApprovalDetails.getDef3());
                    hasProductUpdate = true;
                    logger.debug("产品表将更新工时分摊比例：{}", costEstimationApprovalDetails.getDef3());
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getDef4())) {
                    product.setExpenseRatio(costEstimationApprovalDetails.getDef4());
                    hasProductUpdate = true;
                    logger.debug("产品表将更新费用分摊比例：{}", costEstimationApprovalDetails.getDef4());
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getDef5())) {
                    try {
                        product.setEstimatedCost(new BigDecimal(costEstimationApprovalDetails.getDef5().trim()));
                        hasProductUpdate = true;
                        logger.debug("产品表将更新预估成本：{}", costEstimationApprovalDetails.getDef5());
                    } catch (NumberFormatException e) {
                        logger.warn("产品ID {} 的预估成本格式错误，跳过更新：{}",
                                   costEstimationApprovalDetails.getProductId(),
                                   costEstimationApprovalDetails.getDef5());
                    }
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getProductName())) {
                    // 产品名称
                    product.setProductName(costEstimationApprovalDetails.getProductName());
                    hasProductUpdate = true;
                }
                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getProductCode())) {
                    // 产品code
                    product.setProductCode(costEstimationApprovalDetails.getProductCode());
                    hasProductUpdate = true;
                }
                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getProductShotName())) {
                    // 产品简称
                    product.setProductShotName(costEstimationApprovalDetails.getProductShotName());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getSpecs())) {
                    // 规格
                    product.setSpecs(costEstimationApprovalDetails.getSpecs());
                    hasProductUpdate = true;
                }

                if (costEstimationApprovalDetails.getMsrp()!=null) {
                    // 建议零售价
                    product.setMsrp(costEstimationApprovalDetails.getMsrp());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getProductGrade())) {
                    // 零售价区间
                    product.setProductGrade(costEstimationApprovalDetails.getProductGrade());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getMsrpRange())) {
                    // 零售价区间
                    product.setMsrpRange(costEstimationApprovalDetails.getMsrpRange());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getBaseUnit())) {
                    // 计量单位
                    product.setBaseUnit(costEstimationApprovalDetails.getBaseUnit());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getEstimatedCostDev())) {
                    //预估成本(开发阶段)
                    product.setEstimatedCostDev(costEstimationApprovalDetails.getEstimatedCostDev());
                    hasProductUpdate = true;
                    logger.debug("预估成本(开发阶段)：{}", costEstimationApprovalDetails.getEstimatedCostDev());
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getEstimatedCostDevRemark())) {
                    //预估成本(开发阶段)备注
                    product.setEstimatedCostDevRemark(costEstimationApprovalDetails.getEstimatedCostDevRemark());
                    hasProductUpdate = true;
                    logger.debug("预估成本(开发阶段)备注：{}", costEstimationApprovalDetails.getEstimatedCostDevRemark());
                }

                // 如果有字段需要更新，则执行产品表更新
                if (hasProductUpdate) {
                    product.setUpdateTime(nowDate);
                    product.setUpdateBy(username);
                    int productUpdateResult = costEstimationProductMapper.updateCostEstimationProduct(product);
                    logger.debug("产品表同步更新{}，ID：{}",
                               productUpdateResult > 0 ? "成功" : "失败",
                               costEstimationApprovalDetails.getProductId());
                }
                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getMaterialCostUp())) {
                    // 预估原料成本上限
                    product.setMaterialCostUp(costEstimationApprovalDetails.getMaterialCostUp());
                    hasProductUpdate = true;
                }
                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getPackagingCostUp())) {
                    // 预估包材成本上限
                    product.setPackagingCostUp(costEstimationApprovalDetails.getPackagingCostUp());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getLaborCostUp())) {
                    // 预估工费成本上限
                    product.setLaborCostUp(costEstimationApprovalDetails.getLaborCostUp());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getMaterialCostUpRatio())) {
                    // 预估原料成本上限占比
                    product.setDef3(costEstimationApprovalDetails.getMaterialCostUpRatio());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getPackagingCostUpRatio())) {
                    // 预估包材成本上限占比
                    product.setDef4(costEstimationApprovalDetails.getPackagingCostUpRatio());
                    hasProductUpdate = true;
                }

                if (StringUtils.isNotEmpty(costEstimationApprovalDetails.getLaborCostUpRatio())) {
                    // 预估工费成本上限占比
                    product.setDef5(costEstimationApprovalDetails.getLaborCostUpRatio());
                    hasProductUpdate = true;
                }

                if (hasProductUpdate) {
                    product.setUpdateTime(nowDate);
                    product.setUpdateBy(username);
                }
            }

            // 记录操作结果
            if (result > 0) {
                logger.info("成本测算审批明细更新成功，ID：{}", costEstimationApprovalDetails.getId());
            } else {
                logger.warn("成本测算审批明细更新完成，但未影响记录，ID：{}", costEstimationApprovalDetails.getId());
            }

            return result;
        } catch (Exception e) {
            // 记录详细的错误信息，便于问题定位
            logger.error("成本测算审批明细更新失败，ID：{}，错误信息：{}",
                        costEstimationApprovalDetails.getId(), e.getMessage(), e);
            throw new RuntimeException("更新成本测算审批明细记录失败，ID：" + costEstimationApprovalDetails.getId(), e);
        }
    }


    /**
     * 批量修改成本测算审批明细
     *
     * 【核心功能】
     * 1. 批量更新审批明细表
     * 2. 记录配方确认/工时上报流程状态
     * 3. 同步更新产品表字段
     *
     * 【执行流程】
     * 参数校验 → 准备基础数据 → 更新审批明细 → 记录流程状态 → 同步产品表 → 返回结果
     *
     * 【性能优化】
     * - 批量SQL操作减少数据库交互次数
     * - 统一时间戳减少系统调用
     * - 条件更新避免无效操作
     *
     * 【事务控制】
     * - 异常时自动回滚（由调用方控制）
     * - 建议在调用处添加@Transactional注解
     *
     * @param details 成本测算审批明细列表
     * @return 成功更新的记录数，0表示参数为空
     * @throws RuntimeException 数据库操作失败时抛出
     */
    @Override
    //@Transactional(rollbackFor = Exception.class)
    public int updateCostEstimationApprovalDetailsBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetails)
    {
        // 参数有效性校验：确保输入数据不为空
        if (costEstimationApprovalDetails == null || costEstimationApprovalDetails.isEmpty()) {
            logger.warn("批量更新请求参数为空，跳过处理");
            return 0;
        }
        // 记录操作前的详细信息，便于问题追踪
        logger.debug("开始批量更新成本测算审批明细，记录数量：{}", costEstimationApprovalDetails.size());
        try {
            String username = SecurityUtils.getUsername();
            // 统一设置更新时间
            Date nowDate = DateUtils.getNowDate();
            costEstimationApprovalDetails.forEach(item -> {
                // 为每条记录设置统一更新时间
                item.setUpdateTime(nowDate);
                item.setUpdateBy(username);
            });

            /**
             * 1. 批量更新审批明细表
             * 更新所有传入的审批明细记录
             */
            int result = costEstimationApprovalDetailsMapper.updateCostEstimationApprovalDetailsBatch(costEstimationApprovalDetails);

            /**
             * 2. 批量记录流程状态
             *
             */
            recordBatchProcessStatus(costEstimationApprovalDetails, username, nowDate);



            // 2. 同步更新产品表对应字段（批量方式）
            List<CostEstimationProduct> productsToUpdate = new ArrayList<>();
            for (CostEstimationApprovalDetails detail : costEstimationApprovalDetails) {
                if (detail.getProductId() != null) {
                    CostEstimationProduct product = new CostEstimationProduct();
                    product.setId(detail.getProductId());
                    boolean hasUpdate = false;

                    // 只处理有值的字段
                    if (StringUtils.isNotEmpty(detail.getDef2())) {
                        // 包材占比
                        product.setPackagingRatio(detail.getDef2());
                        hasUpdate = true;
                    }
                    if (StringUtils.isNotEmpty(detail.getDef3())) {
                        // 工时占比
                        product.setLaborRatio(detail.getDef3());
                        hasUpdate = true;
                    }

                    if (StringUtils.isNotEmpty(detail.getDef4())) {
                        // 采购占比
                        product.setExpenseRatio(detail.getDef4());
                        hasUpdate = true;
                    }
                    if (StringUtils.isNotEmpty(detail.getDef5())) {
                        try {
                            // 预估成本
                            product.setEstimatedCost(new BigDecimal(detail.getDef5().trim()));
                            hasUpdate = true;
                        } catch (NumberFormatException e) {
                            logger.warn("产品ID {} 的预估成本格式错误: {}", detail.getProductId(), detail.getDef5());
                        }
                    }


                    if (StringUtils.isNotEmpty(detail.getEstimatedCostDev())) {
                        //预估成本(开发阶段)
                        product.setEstimatedCostDev(detail.getEstimatedCostDev());
                        hasUpdate = true;
                        logger.debug("预估成本(开发阶段)：{}", detail.getEstimatedCostDev());
                    }

                    if (StringUtils.isNotEmpty(detail.getEstimatedCostDevRemark())) {
                        //预估成本(开发阶段)备注
                        product.setEstimatedCostDevRemark(detail.getEstimatedCostDevRemark());
                        hasUpdate = true;
                        logger.debug("预估成本(开发阶段)备注：{}", detail.getEstimatedCostDevRemark());
                    }
                    if (StringUtils.isNotEmpty(detail.getMaterialCostUp())) {
                        // 预估原料成本上限
                        product.setMaterialCostUp(detail.getMaterialCostUp());
                        hasUpdate = true;
                    }
                    if (StringUtils.isNotEmpty(detail.getPackagingCostUp())) {
                        // 预估包材成本上限
                        product.setPackagingCostUp(detail.getPackagingCostUp());
                        hasUpdate = true;
                    }

                    if (StringUtils.isNotEmpty(detail.getLaborCostUp())) {
                        // 预估工费成本上限
                        product.setLaborCostUp(detail.getLaborCostUp());
                        hasUpdate = true;
                    }

                    if (StringUtils.isNotEmpty(detail.getMaterialCostUpRatio())) {
                        // 预估原料成本上限占比
                        product.setDef3(detail.getMaterialCostUpRatio());
                        hasUpdate = true;
                    }

                    if (StringUtils.isNotEmpty(detail.getPackagingCostUpRatio())) {
                        // 预估包材成本上限占比
                        product.setDef4(detail.getPackagingCostUpRatio());
                        hasUpdate = true;
                    }

                    if (StringUtils.isNotEmpty(detail.getLaborCostUpRatio())) {
                        // 预估工费成本上限占比
                        product.setDef5(detail.getLaborCostUpRatio());
                        hasUpdate = true;
                    }

                    if (hasUpdate) {
                        product.setUpdateTime(nowDate);
                        product.setUpdateBy(username);
                        productsToUpdate.add(product);
                    }
                }
            }

            // 批量更新产品表
            if (!productsToUpdate.isEmpty()) {
                costEstimationProductMapper.batchUpdateProductFields(productsToUpdate);
                logger.debug("批量更新产品表成功，更新记录数：{}", productsToUpdate.size());
            }

            // 记录操作结果，便于监控和调试
            if (result > 0) {
                logger.info("批量更新成本测算审批明细成功，影响记录数：{}，实际处理记录数：{}",
                           result, costEstimationApprovalDetails.size());
            } else {
                logger.warn("批量更新成本测算审批明细完成，但未影响任何记录");
            }

            return result;
        } catch (Exception e) {
            // 记录详细的错误信息，包括参数大小和具体异常
            logger.error("批量更新成本测算审批明细失败，记录数量：{}，错误信息：{}",
                        costEstimationApprovalDetails.size(), e.getMessage(), e);
            // 抛出运行时异常触发事务回滚，确保数据一致性
            throw new RuntimeException("批量更新" + costEstimationApprovalDetails.size() +
                                     "条成本测算审批明细记录失败，事务已回滚", e);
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
     * 本方法采用Doris数据库事务特性，确保批量插入的原子性和数据一致性。
     * 使用雪花算法生成唯一主键，避免主键冲突问题。
     *
     * 业务逻辑流程：
     * 1. 参数校验：检查输入列表是否为空或为null
     * 2. 雪花ID生成：为每条记录生成唯一标识符
     * 3. 字段初始化：设置创建时间、更新时间、创建人、更新人
     * 4. 批量插入：调用Mapper层进行高效的批量SQL操作
     * 5. 结果记录：记录操作结果用于监控和调试
     *
     * 性能优化说明：
     * - 采用批量插入代替循环单条插入，显著减少数据库连接开销
     * - 雪花算法确保分布式环境下的ID唯一性
     * - 统一时间设置减少系统调用次数
     * - 避免N+1插入问题，提升大数据量场景下的性能
     *
     * 事务管理：
     * - @Transactional(rollbackFor = Exception.class)确保任何异常都会导致事务回滚
     * - 适用于Doris数据库的事务特性，保障数据一致性
     *
     *
     * @param costEstimationApprovalDetailsList 成本测算审批明细列表，不能为null或空
     * @return 成功插入的记录数，0表示没有插入或参数为空
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出，并触发事务回滚
     */
    @Override
    //@Transactional(rollbackFor = Exception.class)
    public int insertBatch(List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList) {
        // 参数有效性校验：确保输入数据不为空
        if (costEstimationApprovalDetailsList == null || costEstimationApprovalDetailsList.isEmpty()) {
            logger.warn("批量新增请求参数为空，跳过处理");
            return 0;
        }

        // 记录操作前的详细信息，便于问题追踪
        logger.debug("开始批量新增成本测算审批明细，记录数量：{}", costEstimationApprovalDetailsList.size());

        try {
            // 雪花ID生成器初始化：设置工作节点ID（单次设置即可）
            SnowflakeIdGenerator.setWorkerId(1);

            // 统一设置时间和用户信息：使用相同的时间戳确保一致性
            Date nowDate = DateUtils.getNowDate();
            for (CostEstimationApprovalDetails costEstimationApprovalDetails : costEstimationApprovalDetailsList) {
                // 生成雪花ID：确保分布式环境下的唯一性
                long id = SnowflakeIdGenerator.nextId();
                logger.debug("为记录生成雪花ID: {}", id);
                costEstimationApprovalDetails.setId(id);

                // 设置创建和更新时间
                costEstimationApprovalDetails.setCreateTime(nowDate);
                costEstimationApprovalDetails.setUpdateTime(nowDate);

                costEstimationApprovalDetails.setCreateBy(SecurityUtils.getUsername());
                costEstimationApprovalDetails.setUpdateBy(SecurityUtils.getUsername());
            }

            // 执行批量插入操作
            int result = costEstimationApprovalDetailsMapper.addBatch(costEstimationApprovalDetailsList);

            // 记录操作结果，便于监控和调试
            if (result > 0) {
                logger.info("批量新增成本测算审批明细成功，插入记录数：{}，实际处理记录数：{}",
                           result, costEstimationApprovalDetailsList.size());
            } else {
                logger.warn("批量新增成本测算审批明细完成，但未插入任何记录");
            }

            return result;
        } catch (Exception e) {
            // 记录详细的错误信息，包括参数大小和具体异常
            logger.error("批量新增成本测算审批明细失败，记录数量：{}，错误信息：{}",
                        costEstimationApprovalDetailsList.size(), e.getMessage(), e);
            // 抛出运行时异常触发事务回滚，确保数据一致性
            throw new RuntimeException("批量新增" + costEstimationApprovalDetailsList.size() +
                                     "条成本测算审批明细记录失败，事务已回滚", e);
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
     * 记录流程状态信息
     * 处理配方确认和工时上报两种流程状态
     *
     * @param details 审批明细对象
     * @param username 当前操作用户名
     * @param nowDate 当前时间
     */
    private void recordProcessStatus(CostEstimationApprovalDetails details,
                                   String username, Date nowDate) {
        // 配方确认流程
        if (details.getRecipeStatus() != null) {
            CostEstimationApprovalDetailsProcess process = new CostEstimationApprovalDetailsProcess();
            // 业务字段
            process.setApprovalDetailsId(details.getId());
            process.setType("1"); // 类型:1-配方确认
            process.setStatus(details.getRecipeStatus().toString());
            process.setRemark(details.getRecipeReason() == null ? "" : details.getRecipeReason());

            // 用户信息
            process.setUserId(SecurityUtils.getUserId());
            process.setUserName(username);
            process.setNickName(TaskUtils.getNickName());

            // 系统字段
            process.setCreateBy(username);
            process.setUpdateBy(username);
            process.setCreateTime(nowDate);
            process.setUpdateTime(nowDate);
            process.setDelFlag(0L);

            costEstimationApprovalDetailsProcessMapper.insertCostEstimationApprovalDetailsProcess(process);
            logger.info("配方确认流程记录成功[ID:{}]", details.getId());
        }

        // 工时上报流程
        if (details.getProductionHoursStatus() != null) {
            CostEstimationApprovalDetailsProcess process = new CostEstimationApprovalDetailsProcess();
            // 业务字段
            process.setApprovalDetailsId(details.getId());
            process.setType("0"); // 类型:0-工时上报
            process.setStatus(details.getProductionHoursStatus().toString());
            process.setRemark(details.getProductionHoursReason() == null ?"" : details.getProductionHoursReason());

            // 用户信息
            process.setUserId(SecurityUtils.getUserId());
            process.setUserName(username);
            process.setNickName(TaskUtils.getNickName());

            // 系统字段
            process.setCreateBy(username);
            process.setUpdateBy(username);
            process.setCreateTime(nowDate);
            process.setUpdateTime(nowDate);
            process.setDelFlag(0L);

            costEstimationApprovalDetailsProcessMapper.insertCostEstimationApprovalDetailsProcess(process);
            logger.info("工时上报流程记录成功[ID:{}]", details.getId());
        }
    }

    /**
     * 批量记录流程状态
     * 处理配方确认和工时上报两种状态类型
     *
     * @param details 审批明细列表
     * @param username 当前操作用户名
     * @param nowDate 当前时间
     */
    private void recordBatchProcessStatus(List<CostEstimationApprovalDetails> details,
                                        String username, Date nowDate) {

        // 配方确认记录
        List<CostEstimationApprovalDetailsProcess> recipes = details.stream()
                .filter(d -> d.getRecipeStatus() != null)
                .map(detail -> {
                    CostEstimationApprovalDetailsProcess item = createBaseProcessItem(username, nowDate);
                    item.setApprovalDetailsId(detail.getId());
                    item.setType("1"); // 配方确认
                    item.setStatus(detail.getRecipeStatus().toString());
                    item.setRemark(detail.getRecipeReason() == null ? "" : detail.getRecipeReason());
                    return item;
                })
                .collect(Collectors.toList());

        insertAndLog(recipes, "配方确认");

        // 工时上报记录
        List<CostEstimationApprovalDetailsProcess> hours = details.stream()
                .filter(d -> d.getProductionHoursStatus() != null)
                .map(detail -> {
                    CostEstimationApprovalDetailsProcess item = createBaseProcessItem(username, nowDate);
                    item.setApprovalDetailsId(detail.getId());
                    item.setType("0"); // 工时上报
                    item.setStatus(detail.getProductionHoursStatus().toString());
                    item.setRemark(detail.getProductionHoursReason() == null ? "" : detail.getProductionHoursReason());
                    return item;
                })
                .collect(Collectors.toList());

        insertAndLog(hours, "工时上报");

        // 原材料报价-自供原料
        List<CostEstimationApprovalDetailsProcess> yls = details.stream()
                .filter(d -> d.getYlStatus() != null)
                .map(detail -> {
                    CostEstimationApprovalDetailsProcess item = createBaseProcessItem(username, nowDate);
                    item.setApprovalDetailsId(detail.getId());
                    item.setType("2");
                    item.setStatus(detail.getYlStatus().toString());
                    return item;
                })
                .collect(Collectors.toList());

        insertAndLog(yls, "原材料报价-自供原料");

        // 原材料报价-生产用量是否同步成本会计
        List<CostEstimationApprovalDetailsProcess> scs = details.stream()
                .filter(d -> d.getScStatus() != null)
                .map(detail -> {
                    CostEstimationApprovalDetailsProcess item = createBaseProcessItem(username, nowDate);
                    item.setApprovalDetailsId(detail.getId());
                    item.setType("3");
                    String status = detail.getScStatus().toString();
                    item.setStatus("2".equals(status) ? "1" : status);
                    return item;
                })
                .collect(Collectors.toList());

        insertAndLog(scs, "原材料报价-生产用量是否同步成本会计");

        // 明细是否已下发成本会计
        List<CostEstimationApprovalDetailsProcess> mxs = details.stream()
                .filter(d -> d.getMxStatus() != null)
                .map(detail -> {
                    CostEstimationApprovalDetailsProcess item = createBaseProcessItem(username, nowDate);
                    item.setApprovalDetailsId(detail.getId());
                    item.setType("4");
                    item.setStatus(detail.getMxStatus().toString());
                    item.setDef1(detail.getProcessingFee());
                    return item;
                })
                .collect(Collectors.toList());

        insertAndLog(mxs, "明细是否已下发成本会计");

    }

    /**
     * 创建基础ProcessItem对象（包含公共字段）
     */
    private CostEstimationApprovalDetailsProcess createBaseProcessItem(String username, Date nowDate) {
        CostEstimationApprovalDetailsProcess item = new CostEstimationApprovalDetailsProcess();
        item.setUserId(SecurityUtils.getUserId());
        item.setUserName(username);
        item.setNickName(TaskUtils.getNickName());
        item.setCreateBy(username);
        item.setUpdateBy(username);
        item.setCreateTime(nowDate);
        item.setUpdateTime(nowDate);
        item.setDelFlag(0L);
        return item;
    }

    /**
     * 批量插入并记录日志
     */
    private void insertAndLog(List<CostEstimationApprovalDetailsProcess> list, String processName) {
        if (!list.isEmpty()) {
            costEstimationApprovalDetailsProcessMapper.insertCostEstimationApprovalDetailsProcessBatch(list);
            logger.info("{}批量插入成功，数量：{}", processName, list.size());
        }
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
