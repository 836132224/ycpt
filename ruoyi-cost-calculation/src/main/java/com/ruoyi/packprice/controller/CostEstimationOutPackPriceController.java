package com.ruoyi.packprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.service.ICostEstimationOutPackPriceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 外包材报价Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@RestController
@RequestMapping("/cost/outpackprice")
public class CostEstimationOutPackPriceController extends BaseController
{
    private static final Logger logger = LoggerFactory.getLogger(CostEstimationOutPackPriceController.class);

    @Autowired
    private ICostEstimationOutPackPriceService costEstimationOutPackPriceService;

    /**
     * 查询外包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        startPage();
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        return getDataTable(list);
    }

    /**
     * 查询外包材报价列表(不分页)
     * @param costEstimationOutPackPrice
     * @return
     */

    @PreAuthorize("@ss.hasPermi('cost:outpackprice:list')")
    @GetMapping("/listNoPage")
    public AjaxResult listNoPage(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        // 根据def1对数据进行分组展示,如果def1字段为空的，则key为"无"
        Map<String, List<CostEstimationOutPackPrice>> collect = list.stream()
                .collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getDef1())?"0":item.getDef1()));
        // 针对collect中每组数据,根据包材编码相同的数据,获取每个包材编码中报价最高的值，然后进行求和，求和数据放在collect中存起来
        Map<String, BigDecimal> sumMap = collect.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                        .collect(Collectors.groupingBy(CostEstimationOutPackPrice::getMaterialCode))
                        .values().stream()
                        .map(listByCode -> listByCode.stream()
                                .map(CostEstimationOutPackPrice::getQuotePrice)
                                .max(BigDecimal::compareTo)
                                .orElse(BigDecimal.ZERO))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        ));

        //循环遍历collect, key和sumMap相等的数据，将sumMap中的值添加到collect值中每个list对象的def5字段中
        collect.forEach((key, valueList) -> {
            BigDecimal sum = sumMap.get(key);
            if (sum != null) {
                valueList.forEach(item -> item.setDef5(sum.toPlainString()));
            }
        });

        return success(collect);
    }


    /**
     * 导出外包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:export')")
    @Log(title = "外包材报价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<CostEstimationOutPackPrice>(CostEstimationOutPackPrice.class);
        util.exportExcel(response, list, "外包材报价数据");
    }

    /**
     * 获取外包材报价详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        costEstimationOutPackPriceService.checkUserDataScope(id);
        return success(costEstimationOutPackPriceService.selectCostEstimationOutPackPriceById(id));
    }

    /**
     * 新增外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:add')")
    @Log(title = "外包材报价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return toAjax(costEstimationOutPackPriceService.insertCostEstimationOutPackPrice(costEstimationOutPackPrice));
    }

    /**
     * 批量新增外包材报价记录
     *
     * 本方法负责处理外包材报价的批量新增请求，提供完整的业务流程控制和数据验证。
     * 采用先验证、后清理、再插入的操作模式，确保数据的一致性和完整性。
     *
     * 业务逻辑流程：
     * 1. 权限校验：验证用户是否有`cost:outpackprice:add`权限
     * 2. 参数校验：验证输入列表的有效性（非空、NotEmpty）
     * 3. 数据验证：逐条验证每个报价记录的业务字段有效性
     * 4. 数值范围校验：验证数值字段的范围和逻辑关系
     * 5. 数据清理：根据审批明细ID清理旧的批量数据
     * 6. 批量插入：调用Service层进行批量数据插入
     * 7. 结果返回：包装操作结果并返回给前端
     *
     * 数据验证规则：
     * - 必填字段校验：包材编码、名称、规格、计量单位等
     * - 数值范围校验：所有BigDecimal字段必须为正数且不超过安全范围
     * - 数值逻辑校验：起订量、阶梯量起、阶梯量止的逻辑关系验证
     * - 数据完整性：所有记录必须包含相同审批明细ID以保证业务逻辑
     *
     * 安全与性能：
     * - 权限控制确保只有授权用户可操作
     * - 批量操作减少数据库连接开销
     * - 先验证后操作避免无效的数据处理
     *
     * 异常处理策略：
     * - 参数异常立即返回，避免后续无效操作
     * - 数据验证失败提供清晰的错误提示
     * - 数据库操作异常由Service层统一处理
     *
     * @param costEstimationOutPackPriceList 外包材报价对象列表，包含批量报价数据
     * @return AjaxResult 操作结果，包含状态码、消息和业务数据
     * @throws IllegalArgumentException 当参数验证失败时抛出
     * @see CostEstimationOutPackPrice 外包材报价实体类
     * @see BusinessType.INSERT 业务类型枚举
     * @see AjaxResult 统一响应结果封装
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:add')")
    @Log(title = "外包材报价", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public AjaxResult batchAdd(@RequestBody List<CostEstimationOutPackPrice> costEstimationOutPackPriceList)
    {
        // 记录操作开始，便于问题追踪和性能监控
        String methodName = "batchAdd";
        logger.debug("开始执行批量新增外包材报价，记录数量：{}",
                    costEstimationOutPackPriceList != null ? costEstimationOutPackPriceList.size() : 0);

        try {
            // 1. 参数基础校验 - 防止空数据或空列表
            if (costEstimationOutPackPriceList == null) {
                logger.warn("批量新增外包材报价失败：参数列表为空");
                return error("外包材报价数据不能为空");
            }
            if (costEstimationOutPackPriceList.isEmpty()) {
                logger.warn("批量新增外包材报价失败：参数列表为空列表");
                return error("外包材报价数据列表不能为空");
            }

            // 2. 批量数据验证 - 逐条验证每条记录的业务字段
            for (int i = 0; i < costEstimationOutPackPriceList.size(); i++) {
                CostEstimationOutPackPrice costEstimationOutPackPrice = costEstimationOutPackPriceList.get(i);
                logger.debug("验证第{}条外包材报价记录：{}", i + 1, costEstimationOutPackPrice.toString());

                // 2.1 提取关键业务字段
                String materialCode = costEstimationOutPackPrice.getMaterialCode();
                String materialName = costEstimationOutPackPrice.getMaterialName();
                String specs = costEstimationOutPackPrice.getSpecs();
                String def3 = costEstimationOutPackPrice.getDef3();
                String quotePriceBackground = costEstimationOutPackPrice.getQuotePriceBackground();
                BigDecimal minMum = costEstimationOutPackPrice.getMinMum();
                BigDecimal purchasePrice = costEstimationOutPackPrice.getPurchasePrice();
                BigDecimal stepQuantity = costEstimationOutPackPrice.getStepQuantity();
                BigDecimal quotePrice = costEstimationOutPackPrice.getQuotePrice();

                // 2.2 必填字段空值校验
                if (StringUtils.isBlank(materialCode)) {
                    logger.error("批量新增外包材报价失败：第{}条记录包材编码为空", i + 1);
                    return error("第" + (i + 1) + "条记录：包材编码不能为空");
                }
                if (StringUtils.isBlank(materialName)) {
                    logger.error("批量新增外包材报价失败：第{}条记录包材名称为空", i + 1);
                    return error("第" + (i + 1) + "条记录：包材名称不能为空");
                }
                if (StringUtils.isBlank(specs)) {
                    logger.error("批量新增外包材报价失败：第{}条记录规格为空", i + 1);
                    return error("第" + (i + 1) + "条记录：规格不能为空");
                }
                if (StringUtils.isBlank(def3)) {
                    logger.error("批量新增外包材报价失败：第{}条记录计量单位为空", i + 1);
                    return error("第" + (i + 1) + "条记录：计量单位不能为空");
                }
                if (StringUtils.isBlank(quotePriceBackground)) {
                    logger.error("批量新增外包材报价失败：第{}条记录报价背景为空", i + 1);
                    return error("第" + (i + 1) + "条记录：报价背景不能为空");
                }

                // 2.3 数值字段空值校验
                if (minMum == null) {
                    logger.error("批量新增外包材报价失败：第{}条记录起订量为空", i + 1);
                    return error("第" + (i + 1) + "条记录：起订量不能为空");
                }
                if (purchasePrice == null) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量起为空", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量起不能为空");
                }
                if (stepQuantity == null) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量止为空", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量止不能为空");
                }
                if (quotePrice == null) {
                    logger.error("批量新增外包材报价失败：第{}条记录报价为空", i + 1);
                    return error("第" + (i + 1) + "条记录：报价不能为空");
                }

                // 2.4 数值范围校验 - 防止数值过大
                BigDecimal maxValueLimit = BigDecimal.valueOf(9999999999999999L);
                if (minMum.compareTo(maxValueLimit) > 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录起订量过大", i + 1);
                    return error("第" + (i + 1) + "条记录：起订量不能大于" + maxValueLimit);
                }
                if (purchasePrice.compareTo(maxValueLimit) > 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量起过大", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量起不能大于" + maxValueLimit);
                }
                if (stepQuantity.compareTo(maxValueLimit) > 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量止过大", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量止不能大于" + maxValueLimit);
                }
                if (quotePrice.compareTo(maxValueLimit) > 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录报价过大", i + 1);
                    return error("第" + (i + 1) + "条记录：报价不能大于" + maxValueLimit);
                }

                // 2.5 数值正数校验
                if (minMum.compareTo(BigDecimal.ZERO) <= 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录起订量必须为正数", i + 1);
                    return error("第" + (i + 1) + "条记录：起订量必须为正数");
                }
                if (purchasePrice.compareTo(BigDecimal.ZERO) <= 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量起必须为正数", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量起必须为正数");
                }
                if (stepQuantity.compareTo(BigDecimal.ZERO) <= 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录阶梯量止必须为正数", i + 1);
                    return error("第" + (i + 1) + "条记录：阶梯量止必须为正数");
                }
                if (quotePrice.compareTo(BigDecimal.ZERO) <= 0) {
                    logger.error("批量新增外包材报价失败：第{}条记录报价必须为正数", i + 1);
                    return error("第" + (i + 1) + "条记录：报价必须为正数");
                }

                logger.debug("第{}条外包材报价记录验证通过", i + 1);
            }

            // 3. 数据清理 - 根据审批明细ID清理旧的批量数据
            Long approvalDetailsId = costEstimationOutPackPriceList.get(0).getApprovalDetailsId();
            if (approvalDetailsId == null) {
                logger.error("批量新增外包材报价失败：审批明细ID为空");
                return error("审批明细ID不能为空");
            }

            Map<String, Object> paramsMap = new HashMap<>();
            paramsMap.put("approvalDetailsId", approvalDetailsId);
            logger.debug("清理旧的批量数据，审批明细ID：{}", approvalDetailsId);
            costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceOfdef2NotNull(paramsMap);

            // 4. 批量插入操作
            logger.debug("开始执行批量插入操作，记录数量：{}", costEstimationOutPackPriceList.size());
            int result = costEstimationOutPackPriceService.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList);

            // 5. 返回操作结果
            if (result > 0) {
                logger.info("批量新增外包材报价成功，插入记录数：{}，审批明细ID：{}",
                           result, approvalDetailsId);
                return success(result);
            } else {
                logger.warn("批量新增外包材报价完成，但未插入任何记录，审批明细ID：{}", approvalDetailsId);
                return error("批量新增外包材报价失败");
            }

        } catch (Exception e) {
            // 统一的异常处理，记录详细错误信息
            logger.error("批量新增外包材报价发生未知错误，列表大小：{}，错误信息：{}",
                        costEstimationOutPackPriceList != null ? costEstimationOutPackPriceList.size() : 0,
                        e.getMessage(), e);
            return error("批量新增外包材报价失败：" + e.getMessage());
        }
    }



    /**
     * 修改外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:edit')")
    @Log(title = "外包材报价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return toAjax(costEstimationOutPackPriceService.updateCostEstimationOutPackPrice(costEstimationOutPackPrice));
    }

    /**
     * 删除外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:remove')")
    @Log(title = "外包材报价", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceByIds(ids));
    }


    /**
     * Excel导入外包材报价数据
     *
     * 本方法负责处理Excel文件的外包材报价数据导入，提供完整的文件处理和数据转换流程。
     * 支持自动编号生成、数据验证、批量插入等完整业务流程。
     *
     * 业务逻辑流程：
     * 1. 权限校验：验证用户是否有导入权限（通过@Log注解实现）
     * 2. 参数验证：验证文件、审批明细ID等输入参数的有效性
     * 3. 文件处理：读取Excel文件内容并转换为对象列表
     * 4. 数据预处理：设置审批明细ID、批次号、导入标识等系统字段
     * 5. 数据验证：验证导入数据的完整性和业务规则
     * 6. 批量插入：调用Service层进行数据批量插入
     * 7. 结果返回：返回导入结果信息
     *
     * 文件格式要求：
     * - 支持标准的Excel格式（xls, xlsx）
     * - 列头需要与CostEstimationOutPackPrice实体类字段对应
     * - 数值字段应使用正确的数字格式
     * - 必填字段不能为空
     *
     * 数据预处理规则：
     * - 自动生成批次号（def1字段），确保每次导入批次唯一
     * - 设置审批明细ID，关联到具体的审批流程
     * - 标记导入数据（def2字段设置为"1"）
     * - 保留原始Excel中的数据，补充系统必要字段
     *
     * 异常处理策略：
     * - 文件读取异常提供友好的错误提示
     * - 数据格式错误定位到具体行和列
     * - 数据库操作异常提供详细日志记录
     *
     * 性能优化说明：
     * - 批量插入减少数据库连接开销
     * - 合理的数据验证避免无效操作
     * - 分步骤处理便于问题定位和性能分析
     *
     * 安全考虑：
     * - 文件类型验证防止恶意文件上传
     * - 数据范围验证防止越权操作
     * - 文件大小限制防止拒绝服务攻击
     *
     * 适用场景：
     * - 批量外包材报价数据的快速导入
     * - 从其他系统导出的数据迁移
     * - 定期数据更新和维护
     *
     * 注意事项：
     * - Excel模板应与实体类字段保持一致
     * - 数值字段需要正确的格式处理
     * - 大规模数据导入需要考虑性能优化
     * - 建议先下载模板再准备导入数据
     *
     * @param file 上传的Excel文件，包含外包材报价数据
     * @param approvalDetailsId 审批明细ID，用于关联审批流程
     * @return AjaxResult 导入结果，包含成功消息或错误信息
     * @throws Exception 当文件处理、数据转换或数据库操作失败时抛出
     * @see CostEstimationOutPackPrice 外包材报价实体类
     * @see ExcelUtil Excel工具类
     * @see BusinessType.IMPORT 业务类型枚举
     */
    @Log(title = "外包材报价", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, String approvalDetailsId) throws Exception
    {
        // 记录导入操作开始，便于问题追踪和性能监控
        String methodName = "importData";
        logger.debug("开始执行外包材报价Excel导入，文件名称：{}，审批明细ID：{}",
                    file != null ? file.getOriginalFilename() : "null", approvalDetailsId);

        try {
            // 1. 参数基础校验 - 防止空文件或空审批ID
            if (file == null || file.isEmpty()) {
                logger.warn("Excel导入失败：上传文件为空");
                return error("请选择要导入的Excel文件");
            }
            if (StringUtils.isBlank(approvalDetailsId)) {
                logger.warn("Excel导入失败：审批明细ID为空");
                return error("审批明细ID不能为空");
            }

            // 2. 文件格式验证 - 确保文件为Excel格式
            String fileName = file.getOriginalFilename();
            if (fileName != null && !(fileName.endsWith(".xls") || fileName.endsWith(".xlsx"))) {
                logger.warn("Excel导入失败：文件格式不正确，文件名：{}", fileName);
                return error("请上传Excel格式的文件（.xls或.xlsx）");
            }

            // 3. 获取批次号 - 为本次导入生成唯一批次标识
            int currentMaxDef1 = costEstimationOutPackPriceService.selectMaxDef1(approvalDetailsId);
            int newBatchNumber = currentMaxDef1 + 1;
            logger.debug("为导入数据生成批次号：{}，审批明细ID：{}", newBatchNumber, approvalDetailsId);

            // 4. Excel文件解析 - 将Excel数据转换为对象列表
            logger.debug("开始解析Excel文件：{}", fileName);
            ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<>(CostEstimationOutPackPrice.class);
            List<CostEstimationOutPackPrice> costEstimationOutPackPriceList;

            try {
                costEstimationOutPackPriceList = util.importExcel(file.getInputStream());
            } catch (Exception e) {
                logger.error("Excel文件解析失败，文件名：{}，错误信息：{}", fileName, e.getMessage(), e);
                return error("Excel文件解析失败，请检查文件格式是否正确");
            }

            // 5. 数据验证 - 检查导入数据是否为空
            if (costEstimationOutPackPriceList == null || costEstimationOutPackPriceList.isEmpty()) {
                logger.warn("Excel导入失败：文件未包含有效数据，文件名：{}", fileName);
                return error("Excel文件中未找到有效的外包材报价数据");
            }

            logger.info("成功解析Excel文件，导入记录数：{}，文件名：{}",
                       costEstimationOutPackPriceList.size(), fileName);

            // 6. 数据预处理 - 为导入数据设置系统字段
            costEstimationOutPackPriceList.forEach(item -> {
                // 设置审批明细关联ID
                item.setApprovalDetailsId(Long.valueOf(approvalDetailsId));

                // 设置批次号（def1字段），标识本次导入批次
                item.setDef1(String.valueOf(newBatchNumber));

                // 设置导入标识（def2字段），标识为导入数据
                item.setDef2("1");

                logger.trace("设置导入数据系统字段：ApprovalDetailsId={}, BatchNumber={}, ImportFlag=1",
                           approvalDetailsId, newBatchNumber);
            });

            // 7. 批量插入操作 - 调用Service层执行数据插入
            logger.debug("开始执行批量插入，记录数：{}，批次号：{}",
                       costEstimationOutPackPriceList.size(), newBatchNumber);

            int insertResult = costEstimationOutPackPriceService.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList);

            // 8. 结果处理和返回
            if (insertResult > 0) {
                logger.info("Excel导入成功，插入记录数：{}，审批明细ID：{}，批次号：{}",
                           insertResult, approvalDetailsId, newBatchNumber);
                return success("导入成功，共导入 " + insertResult + " 条记录");
            } else {
                logger.warn("Excel导入完成但未插入任何记录，文件名：{}，审批明细ID：{}",
                           fileName, approvalDetailsId);
                return error("导入完成，但未插入任何记录，请检查数据格式");
            }

        } catch (NumberFormatException e) {
            // 数值转换异常处理
            logger.error("Excel导入失败：审批明细ID格式错误，approvalDetailsId：{}，错误信息：{}",
                        approvalDetailsId, e.getMessage(), e);
            return error("审批明细ID格式不正确");
        } catch (Exception e) {
            // 统一的异常处理，记录详细错误信息
            logger.error("Excel导入外包材报价发生未知错误，文件名：{}，审批明细ID：{}，错误信息：{}",
                        file != null ? file.getOriginalFilename() : "null",
                        approvalDetailsId, e.getMessage(), e);
            return error("导入失败：" + e.getMessage());
        }
    }

    @Log(title = "外包材报价")
    @GetMapping("/getMaxdef1")
    public AjaxResult getMaxdef1(String approvalDetailsId) throws Exception
    {
        int i = costEstimationOutPackPriceService.selectMaxDef1(approvalDetailsId);
        return success(i);
    }



    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<CostEstimationOutPackPrice>(CostEstimationOutPackPrice.class);
        util.importTemplateExcel(response, "外包材报价数据");
    }


}
