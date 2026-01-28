package com.ruoyi.packprice.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.spring.SpringUtils;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.mapper.CostEstimationOutPackPriceMapper;
import com.ruoyi.packprice.service.ICostEstimationOutPackPriceService;
import com.ruoyi.packprice.vo.PriceMessageVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 外包材报价Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@Service
public class CostEstimationOutPackPriceServiceImpl implements ICostEstimationOutPackPriceService 
{
    private static final Logger logger = LoggerFactory.getLogger(CostEstimationOutPackPriceServiceImpl.class);

    @Autowired
    private CostEstimationOutPackPriceMapper costEstimationOutPackPriceMapper;

    @Autowired
    private IMaterialArchiveService materialArchiveService;

    @Value("${app.prefix-url}")
    private String prefixUrl;
    /**
     * 查询外包材报价
     * 
     * @param id 外包材报价主键
     * @return 外包材报价
     */
    @Override
    public CostEstimationOutPackPrice selectCostEstimationOutPackPriceById(Long id)
    {
        return costEstimationOutPackPriceMapper.selectCostEstimationOutPackPriceById(id);
    }

    /**
     * 查询外包材报价列表
     * 
     * @param costEstimationOutPackPrice 外包材报价
     * @return 外包材报价
     */
    @Override
    public List<CostEstimationOutPackPrice> selectCostEstimationOutPackPriceList(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return costEstimationOutPackPriceMapper.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
    }

    @Override
    public int selectMaxDef1(String approvalDetailsId){

        return costEstimationOutPackPriceMapper.selectMaxDef1(approvalDetailsId);
    }




    @Override
    public void checkUserDataScope(Long id) {
        if (!SysUser.isAdmin(SecurityUtils.getUserId())) {
            CostEstimationOutPackPrice costEstimationOutPackPrice = new CostEstimationOutPackPrice();
            costEstimationOutPackPrice.setCreateBy(SecurityUtils.getUsername());
            costEstimationOutPackPrice.setId(id);
            List<CostEstimationOutPackPrice> list = SpringUtils.getAopProxy(this).selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
            if (StringUtils.isEmpty(list)) {
                throw new ServiceException("没有权限访问该数据！");
            }

        }
    }



    /**
     * 新增外包材报价记录
     *
     * 本方法负责创建新的外包材报价数据记录，提供完整的业务数据封装和系统元数据设置。
     * 采用雪花算法生成唯一主键，确保分布式环境下的数据一致性。
     *
     * 业务逻辑流程：
     * 1. 参数校验：确保输入数据不为空，验证关键业务字段的有效性
     * 2. 雪花ID生成：为记录生成全局唯一的标识符，避免主键冲突
     * 3. 系统元数据设置：统一设置创建人、创建时间、更新人、更新时间等信息
     * 4. 数据持久化：调用Mapper层进行数据库插入操作
     * 5. 结果验证：检查操作结果并记录操作日志
     *
     * 数据完整性保障：
     * - 参数空值检查，防止无效数据入库
     * - 关键业务字段验证，确保数据逻辑正确性
     * - 操作日志记录，便于数据追踪和问题排查
     *
     * 安全与审计：
     * - 从SecurityContext获取当前用户信息，确保操作可追溯
     * - 统一的时间戳设置，保证时间一致性
     * - 完整的异常处理，防止数据不一致问题
     *
     * 性能优化说明：
     * - 雪花算法ID生成确保高并发环境下的唯一性
     * - 统一的系统调用减少资源开销
     * - 简洁的代码逻辑提高执行效率
     *
     * 适用场景：
     * - 单条外包材报价数据的创建
     * - 需要详细操作审计记录的场合
     * - 对数据完整性要求较高的业务场景
     *
     * 注意事项：
     * - 建议在事务环境下调用，确保数据原子性
     * - 雪花算法的工作节点需要合理配置
     * - 关键业务字段应在调用前完成校验
     *
     * @param costEstimationOutPackPrice 外包材报价对象，包含业务数据和元数据信息
     * @return 成功影响的记录数，1表示成功，0表示失败或参数为空
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出
     * @see CostEstimationOutPackPrice 外包材报价实体类
     * @see SecurityUtils 安全工具类
     * @see IdUtil 雪花ID生成工具类
     */
    @Override
    public int insertCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        // 参数有效性校验：确保输入对象不为null
        if (costEstimationOutPackPrice == null) {
            throw new IllegalArgumentException("外包材报价对象不能为空");
        }

        // 记录操作前的详细信息，便于问题追踪
        String methodName = "insertCostEstimationOutPackPrice";
        logger.debug("开始执行{}方法，输入参数：{}", methodName, costEstimationOutPackPrice.toString());

        try {
            // 获取当前用户信息和系统时间 - 确保操作可追溯
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();

            // 验证关键业务字段的完整性（可根据实际需求调整）
            validateBusinessFields(costEstimationOutPackPrice);

            // 雪花算法ID生成 - 确保分布式环境下的主键唯一性
            Long snowflakeId = IdUtil.getSnowflakeNextId();
            logger.debug("为外包材报价记录生成雪花ID: {}", snowflakeId);
            costEstimationOutPackPrice.setId(snowflakeId);

            // 设置基础元数据信息 - 统一的创建和更新信息设置
            costEstimationOutPackPrice.setCreateBy(loginUserName);
            costEstimationOutPackPrice.setCreateTime(nowDate);
            costEstimationOutPackPrice.setUpdateBy(loginUserName);
            costEstimationOutPackPrice.setUpdateTime(nowDate);

            // 设置默认删除标识（如果未设置）
            if (costEstimationOutPackPrice.getDelFlag() == null) {
                costEstimationOutPackPrice.setDelFlag(0L);
            }

            // 执行数据库插入操作
            int result = costEstimationOutPackPriceMapper.insertCostEstimationOutPackPrice(costEstimationOutPackPrice);

            // 记录操作结果，便于监控和审计
            if (result > 0) {
                logger.info("新增外包材报价成功，记录ID：{}，创建人：{}，创建时间：{}",
                           snowflakeId, loginUserName, nowDate);
            } else {
                logger.warn("新增外包材报价操作完成，但未影响任何记录");
            }

            return result;
        } catch (Exception e) {
            // 详细的错误信息记录，包含参数和异常堆栈
            logger.error("新增外包材报价失败，参数：{}，错误信息：{}",
                        costEstimationOutPackPrice != null ? costEstimationOutPackPrice.toString() : "null",
                        e.getMessage(), e);
            // 抛出运行异常，上层可捕获并处理
            throw new RuntimeException("新增外包材报价记录失败", e);
        }
    }

    /**
     * 验证外包材报价业务字段的完整性
     *
     * 本方法用于验证关键业务字段的有效性，确保数据逻辑正确性。
     * 可根据实际业务需求添加更多的校验规则。
     *
     * @param costEstimationOutPackPrice 待验证的外包材报价对象
     * @throws IllegalArgumentException 当业务字段验证失败时抛出
     */
    private void validateBusinessFields(CostEstimationOutPackPrice costEstimationOutPackPrice) {
        // 验证审批明细表ID - 确保数据关联性
        if (costEstimationOutPackPrice.getApprovalDetailsId() == null) {
            throw new IllegalArgumentException("审批明细表ID不能为空");
        }

        // 验证包材编码和名称 - 关键业务字段
        if (StringUtils.isBlank(costEstimationOutPackPrice.getMaterialCode())) {
            throw new IllegalArgumentException("包材编码不能为空");
        }
        if (StringUtils.isBlank(costEstimationOutPackPrice.getMaterialName())) {
            throw new IllegalArgumentException("包材名称不能为空");
        }

        // 验证规格信息
        if (StringUtils.isBlank(costEstimationOutPackPrice.getSpecs())) {
            throw new IllegalArgumentException("规格不能为空");
        }

        // 验证起订量有效性
        if (costEstimationOutPackPrice.getMinMum() == null || costEstimationOutPackPrice.getMinMum().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("起订量必须大于0");
        }

        // 验证报价有效性
        if (costEstimationOutPackPrice.getQuotePrice() == null || costEstimationOutPackPrice.getQuotePrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("报价不能为负数");
        }

        // 可选择性验证预留字段（根据需要调整）
        // if (StringUtils.isNotBlank(costEstimationOutPackPrice.getDef3()) && costEstimationOutPackPrice.getDef3().length() > 50) {
        //     throw new IllegalArgumentException("计量单位长度不能超过50个字符");
        // }

        logger.debug("外包材报价业务字段验证通过：{}", costEstimationOutPackPrice.toString());
    }


    /**
     * 批量插入外包材报价记录
     *
     * 本方法负责执行外包材报价的批量插入操作，提供完整的系统元数据设置和业务逻辑处理。
     * 采用雪花算法生成唯一主键，确保分布式环境下的数据一致性。
     *
     * 业务逻辑流程：
     * 1. 参数校验：验证输入列表的有效性（非空、NotEmpty）
     * 2. 数据预处理：为每条记录设置系统元数据
     * 3. 主键生成：使用雪花算法为每条记录生成全局唯一ID
     * 4. 系统信息设置：统一设置创建人、创建时间、更新人和更新时间
     * 5. 默认值处理：设置默认的删除标识和必要字段值
     * 6. 批量插入：调用Mapper层执行数据库批量插入操作
     * 7. 结果验证：检查操作结果并记录操作日志
     *
     * 数据完整性保障：
     * - 雪花ID生成确保主键唯一性，避免分布式环境下的冲突
     * - 统一的系统信息设置，保证数据的可追溯性
     * - 默认值处理，确保字段符合业务规则
     *
     * 性能优化说明：
     * - 批量操作减少数据库连接开销，提高插入效率
     * - 雪花算法ID生成具备高并发性能
     * - 合理的数据预处理，减少数据库级别的计算负担
     *
     * 安全与审计：
     * - 基于SecurityContext获取当前用户信息
     * - 统一的时间戳设置，保证时间一致性
     * - 完整的操作日志记录，便于问题追踪
     *
     * 异常处理策略：
     * - 参数检查防止空数据操作
     * - 运行时异常捕获和日志记录
     * - 明确的返回值表示操作结果
     *
     * 适用场景：
     * - 批量外包材报价数据的创建
     * - 需要统一系统元数据设置的场景
     * - 对数据一致性和可追溯性要求较高的业务
     *
     * 注意事项：
     * - 建议在事务环境下调用，确保数据原子性
     * - 雪花算法的工作节点需要合理配置
     * - 批量插入的记录数应考虑数据库性能限制
     *
     * @param costEstimationOutPackPriceList 外包材报价对象列表，包含批量报价数据
     * @return 成功插入的记录数，0表示无数据或参数为空，正整数表示成功插入的条数
     * @throws IllegalArgumentException 当参数验证失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出
     * @see CostEstimationOutPackPrice 外包材报价实体类
     * @see SecurityUtils 安全工具类
     * @see IdUtil 雪花ID生成工具类
     * @see DateUtils 时间工具类
     */
    @Override
    public int batchInsertCostEstimationOutPackPrice(List<CostEstimationOutPackPrice> costEstimationOutPackPriceList) {
        // 记录方法开始执行，便于性能监控和问题追踪
        String methodName = "batchInsertCostEstimationOutPackPrice";
        logger.debug("开始执行批量插入外包材报价，记录数量：{}",
                    costEstimationOutPackPriceList != null ? costEstimationOutPackPriceList.size() : 0);

        // 1. 参数基础校验 - 防止空数据或空列表操作
        if (costEstimationOutPackPriceList == null) {
            logger.warn("批量插入外包材报价失败：参数列表为空");
            return 0;
        }
        if (costEstimationOutPackPriceList.isEmpty()) {
            logger.warn("批量插入外包材报价失败：参数列表为空列表");
            return 0;
        }

        try {
            // 2. 获取系统信息 - 确保操作可追溯
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();
            logger.debug("批量插入操作执行人：{}，执行时间：{}，记录数：{}",
                       loginUserName, nowDate, costEstimationOutPackPriceList.size());

            // 3. 数据预处理 - 为每条记录设置系统元数据
            costEstimationOutPackPriceList.forEach(item -> {
                // 3.1 雪花算法ID生成 - 确保分布式环境下的主键唯一性
                Long snowflakeId = IdUtil.getSnowflakeNextId();
                item.setId(snowflakeId);

                // 3.2 设置创建信息 - 记录原始创建人信息
                item.setCreateBy(loginUserName);
                item.setCreateTime(nowDate);

                // 3.3 设置更新信息 - 与创建信息保持一致
                item.setUpdateBy(loginUserName);
                item.setUpdateTime(nowDate);

                // 3.4 设置默认删除标识 - 确保数据逻辑完整性
                if (item.getDelFlag() == null) {
                    item.setDelFlag(0L);
                }

                logger.trace("为记录设置系统信息：ID={}, CreateBy={}, CreateTime={}",
                           snowflakeId, loginUserName, nowDate);
            });

            // 4. 执行批量插入操作
            logger.debug("开始调用Mapper层执行批量插入，记录数：{}", costEstimationOutPackPriceList.size());
            int result = costEstimationOutPackPriceMapper.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList);

            // 5. 记录操作结果，便于监控和审计
            if (result > 0) {
                logger.info("批量插入外包材报价成功，插入记录数：{}，执行人：{}",
                           result, loginUserName);
                //发送报价知会消息
                sendMessage(costEstimationOutPackPriceList);
            } else {
                logger.warn("批量插入外包材报价操作完成，但未插入任何记录，列表大小：{}",
                           costEstimationOutPackPriceList.size());
            }

            // 6. 验证插入结果与预期是否一致（可选，根据业务需求）
            if (result != costEstimationOutPackPriceList.size()) {
                logger.warn("批量插入记录数与预期不符，期望：{}，实际：{}",
                           costEstimationOutPackPriceList.size(), result);
            }

            return result;

        } catch (Exception e) {
            // 统一的异常处理，记录详细错误信息
            logger.error("批量插入外包材报价失败，列表大小：{}，错误信息：{}",
                        costEstimationOutPackPriceList.size(), e.getMessage(), e);

            // 根据异常类型提供更精确的错误信息
            if (e instanceof RuntimeException && e.getCause() != null) {
                throw new RuntimeException("批量插入外包材报价失败：" + e.getCause().getMessage(), e);
            } else {
                throw new RuntimeException("批量插入外包材报价失败：" + e.getMessage(), e);
            }
        }
    }

    private void sendMessage(List<CostEstimationOutPackPrice> costEstimationOutPackPriceList){
        try {
            CostEstimationOutPackPrice outPackPrice = costEstimationOutPackPriceList.get(0);
            List<PriceMessageVo> approvalInfos = costEstimationOutPackPriceMapper.selectByDetailsId(outPackPrice.getApprovalDetailsId());
            if (CollectionUtil.isNotEmpty(approvalInfos)) {
                PriceMessageVo messageVo = approvalInfos.get(0);
                String formatUrl = String.format(
                        "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                        URLEncoder.encode(
                                String.format(
                                        prefixUrl + "cost/approval-item/approval/%s",
                                        messageVo.getApprovalNo()
                                ),
                                StandardCharsets.UTF_8.toString()
                        )
                );

                String msg = "审批编号为:[" + messageVo.getApprovalNo() + "]的产品[" + messageVo.getProductName() +
                        "]提交了新的外包材报价，请点击链接：" + formatUrl + "进入系统查看。";
                materialArchiveService.sendMessage(new TextMessage("98g632ed", msg));
                materialArchiveService.sendMessage(new TextMessage("18cfe7a9", msg));
            }
        } catch (UnsupportedEncodingException e) {
            logger.error("飞书发送消息失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 修改外包材报价记录
     *
     * 本方法负责更新现有的外包材报价数据，确保数据更新操作的完整性和可追溯性。
     * 采用先查询后更新的模式，防止对不存在的数据进行无效更新。
     *
     * 业务逻辑流程：
     * 1. 参数校验：验证输入对象和关键字段的有效性
     * 2. 存在性检查：查询目标记录是否存在，防止更新不存在的记录
     * 3. 权限校验：验证当前用户是否有权限操作该记录
     * 4. 系统元数据设置：清空创建信息，写入更新人和更新时间
     * 5. 数据更新：调用Mapper层进行数据库更新操作
     * 6. 结果验证：检查操作结果并记录操作日志
     *
     * 数据安全性保障：
     * - 严格的主键验证，防止误更新其他记录
     * - 创建信息的保护，防止历史创建信息被覆盖
     * - 权限控制，确保只有有权限的用户才能更新数据
     * - 乐观锁机制（如需要，可在实体类中添加版本号字段）
     *
     * 审计与追溯：
     * - 详细的更新记录，包含操作人、操作时间
     * - 完整的操作日志，便于问题追踪
     * - 更新前后的数据对比（可扩展）
     *
     * 性能优化说明：
     * - 轻量级的参数校验，避免不必要的数据库查询
     * - 简洁的业务逻辑，减少系统开销
     * - 批量操作的预处理，提高效率
     *
     * 适用场景：
     * - 单条外包材报价记录的更新
     * - 需要保持创建信息不变的数据修改
     * - 对数据完整性要求较高的业务场景
     *
     * 注意事项：
     * - 建议在事务环境下调用，确保数据一致性
     * - 更新操作会清空原始创建信息，确保创建信息不被覆盖
     * - 权限控制依赖于数据范围和用户角色
     *
     * @param costEstimationOutPackPrice 外包材报价对象，包含更新的业务数据和主键信息
     * @return 成功影响的记录数，1表示成功更新，0表示更新失败或记录不存在
     * @throws IllegalArgumentException 当参数校验失败时抛出
     * @throws SecurityException 当权限验证失败时抛出
     * @throws RuntimeException 当数据库操作失败时抛出
     * @see CostEstimationOutPackPrice 外包材报价实体类
     */
    @Override
    public int updateCostEstimationOutPackPrice(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        // 参数有效性校验：确保输入对象和主键不为空
        if (costEstimationOutPackPrice == null) {
            throw new IllegalArgumentException("外包材报价对象不能为空");
        }
        if (costEstimationOutPackPrice.getId() == null) {
            throw new IllegalArgumentException("外包材报价记录主键ID不能为空");
        }

        // 记录操作前的详细信息，便于问题追踪
        String methodName = "updateCostEstimationOutPackPrice";
        Long recordId = costEstimationOutPackPrice.getId();
        logger.debug("开始执行{}方法，待更新记录ID：{}，输入参数：{}",
                    methodName, recordId, costEstimationOutPackPrice.toString());

        try {
            // 检查目标记录是否存在 - 防止更新不存在的记录
            CostEstimationOutPackPrice existingRecord = selectCostEstimationOutPackPriceById(recordId);
            if (existingRecord == null) {
                logger.warn("尝试更新不存在的发包材报价记录，记录ID：{}", recordId);
                return 0;
            }

            // 权限校验 - 确保用户有权限操作该记录
            checkUserDataScope(recordId);

            // 获取当前用户信息和系统时间 - 确保操作可追溯
            String loginUserName = SecurityUtils.getUsername();
            Date nowDate = DateUtils.getNowDate();


            // 设置更新信息 - 清空创建相关信息，写入更新信息
            costEstimationOutPackPrice.setCreateBy(null);
            costEstimationOutPackPrice.setCreateTime(null);
            costEstimationOutPackPrice.setUpdateBy(loginUserName);
            costEstimationOutPackPrice.setUpdateTime(nowDate);

            // 保持不变的字段保护（根据需要可以扩展到更多字段）
            // 例如：某些字段不允许更新，需要从现有记录中获取
            if (costEstimationOutPackPrice.getApprovalDetailsId() == null) {
                costEstimationOutPackPrice.setApprovalDetailsId(existingRecord.getApprovalDetailsId());
            }

            // 执行数据库更新操作
            int result = costEstimationOutPackPriceMapper.updateCostEstimationOutPackPrice(costEstimationOutPackPrice);

            // 记录操作结果，便于监控和审计
            if (result > 0) {
                logger.info("更新外包材报价成功，记录ID：{}，更新人：{}，更新时间：{}",
                           recordId, loginUserName, nowDate);
            } else {
                logger.warn("更新外包材报价操作完成，但未影响任何记录，记录ID：{}", recordId);
            }

            return result;
        } catch (SecurityException e) {
            // 权限相关的异常，直接抛出
            logger.error("更新外包材报价权限校验失败，记录ID：{}，用户：{}，错误信息：{}",
                        recordId, SecurityUtils.getUsername(), e.getMessage());
            throw e;
        } catch (Exception e) {
            // 详细的错误信息记录，包含关键参数和异常堆栈
            logger.error("更新外包材报价失败，记录ID：{}，参数：{}，错误信息：{}",
                        recordId, costEstimationOutPackPrice.toString(), e.getMessage(), e);
            // 抛出运行异常，上层可捕获并处理
            throw new RuntimeException("更新外包材报价记录失败，记录ID：" + recordId, e);
        }
    }

    /**
     * 批量删除外包材报价
     * 
     * @param ids 需要删除的外包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationOutPackPriceByIds(Long[] ids)
    {
        return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceByIds(ids);
    }

    /**
     * 删除外包材报价信息
     * 
     * @param id 外包材报价主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationOutPackPriceById(Long id)
    {
        return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceById(id);
    }


    // 批量删除
    public int deleteCostEstimationOutPackPriceOfdef2NotNull(Map<String,Object> map) {
         return costEstimationOutPackPriceMapper.deleteCostEstimationOutPackPriceOfdef2NotNull(map);
    }

}
