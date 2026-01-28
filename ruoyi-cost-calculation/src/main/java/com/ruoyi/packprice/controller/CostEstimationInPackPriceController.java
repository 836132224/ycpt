package com.ruoyi.packprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.service.ICostEstimationInPackPriceService;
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
 * 内包材报价Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@RestController
@RequestMapping("/cost/inpackprice")
public class CostEstimationInPackPriceController extends BaseController
{
    @Autowired
    private ICostEstimationInPackPriceService costEstimationInPackPriceService;

    /**
     * 查询内包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        startPage();
        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        return getDataTable(list);
    }


    @PreAuthorize("@ss.hasPermi('cost:inpackprice:list')")
    @GetMapping("/listNoPage")
    public AjaxResult listNoPage(CostEstimationInPackPrice costEstimationInPackPrice)
    {

        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        // 根据def1对数据进行分组展示,如果def1字段为空的，则key为"无"
        Map<String, List<CostEstimationInPackPrice>> collect = list.stream()
                .collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getDef1())?"0":item.getDef1()));
        // 针对collect中每组数据,根据包材编码相同的数据,获取每个包材编码中报价最高的值，然后进行求和，求和数据放在collect中存起来
        Map<String, BigDecimal> sumMap = collect.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                        .collect(Collectors.groupingBy(CostEstimationInPackPrice::getMaterialCode))
                        .values().stream()
                        .map(listByCode -> listByCode.stream()
                                .map(CostEstimationInPackPrice::getQuotePrice)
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
     * 导出内包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:export')")
    @Log(title = "内包材报价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationInPackPrice costEstimationInPackPrice)
    {
        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        util.exportExcel(response, list, "内包材报价数据");
    }

    /**
     * 获取内包材报价详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        costEstimationInPackPriceService.checkUserDataScope(id);
        return success(costEstimationInPackPriceService.selectCostEstimationInPackPriceById(id));
    }

    /**
     * 新增单条内包材报价
     * <p>
     * 处理单条内包材报价数据的插入操作，包含完整的权限控制和操作日志记录
     *
     * @param costEstimationInPackPrice 内包材报价对象，包含所有必要的报价信息
     * @return 操作结果，成功返回插入的记录数，失败返回错误信息
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:add')")
    @Log(title = "内包材报价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationInPackPrice costEstimationInPackPrice) {
        // 调用服务层方法执行数据插入，并返回操作结果
        return toAjax(costEstimationInPackPriceService.insertCostEstimationInPackPrice(costEstimationInPackPrice));
    }


    /**
     * 批量新增内包材报价
     * <p>
     * 1. 验证提交数据的合法性（包括非空校验、数值范围校验等）
     * 2. 删除暂存的旧数据（def2不为null的记录）
     * 3. 批量插入新的内包材报价数据
     *
     * @param costEstimationInPackPriceList 内包材报价数据列表
     * @return 批量操作结果
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:add')")
    @Log(title = "内包材报价", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public AjaxResult batchAdd(@RequestBody List<CostEstimationInPackPrice> costEstimationInPackPriceList) {
        // 1. 前置校验
        if (costEstimationInPackPriceList == null || costEstimationInPackPriceList.isEmpty()) {
            return error("批量新增数据不能为空");
        }

        // 2. 逐条验证数据合法性
        for (CostEstimationInPackPrice item : costEstimationInPackPriceList) {
            // 2.1 验证必填字段是否为空
            AjaxResult validationResult = validateRequiredFields(item);
            if (validationResult != null) {
                return validationResult;
            }

            // 2.2 验证数值字段的范围和合法性
            validationResult = validateNumericFields(item);
            if (validationResult != null) {
                return validationResult;
            }
        }

        // 3. 删除暂存的旧数据
        Map<String, Object> paramsMap = new HashMap<>();
        paramsMap.put("approvalDetailsId", costEstimationInPackPriceList.get(0).getApprovalDetailsId());
        costEstimationInPackPriceService.deleteCostEstimationInPackOfdef2NotNull(paramsMap);

        // 4. 批量插入新数据
        int result = costEstimationInPackPriceService.batchInsertCostEstimationInPackPrice(costEstimationInPackPriceList);
        return toAjax(result);
    }

    /**
     * 验证必填字段是否为空
     *
     * @param item 内包材报价对象
     * @return 验证失败返回错误信息，验证成功返回null
     */
    private AjaxResult validateRequiredFields(CostEstimationInPackPrice item) {
        if (StringUtils.isBlank(item.getMaterialCode())) {
            return error("包材编码不能为空");
        }
        if (StringUtils.isBlank(item.getMaterialName())) {
            return error("包材名称不能为空");
        }
        if (StringUtils.isBlank(item.getSpecs())) {
            return error("规格不能为空");
        }
        if (StringUtils.isBlank(item.getDef3())) {
            return error("计量单位不能为空");
        }
        if (StringUtils.isBlank(item.getQuotePriceBackground())) {
            return error("报价背景不能为空");
        }
        return null;
    }

    /**
     * 验证数值字段的范围和合法性
     *
     * @param item 内包材报价对象
     * @return 验证失败返回错误信息，验证成功返回null
     */
    private AjaxResult validateNumericFields(CostEstimationInPackPrice item) {
        // 定义最大数值限制
        BigDecimal maxValue = BigDecimal.valueOf(9999999999999999L);

        // 验证数值字段不能为null
        if (item.getMinMum() == null) {
            return error("起订量不能为空");
        }
        if (item.getPurchasePrice() == null) {
            return error("阶梯量起不能为空");
        }
        if (item.getStepQuantity() == null) {
            return error("阶梯量止不能为空");
        }
        if (item.getQuotePrice() == null) {
            return error("报价不能为空");
        }

        // 验证数值字段的上限
        if (item.getMinMum().compareTo(maxValue) > 0) {
            return error("起订量不能大于9999999999999999");
        }
        if (item.getPurchasePrice().compareTo(maxValue) > 0) {
            return error("阶梯量起不能大于9999999999999999");
        }
        if (item.getStepQuantity().compareTo(maxValue) > 0) {
            return error("阶梯量止不能大于9999999999999999");
        }
        if (item.getQuotePrice().compareTo(maxValue) > 0) {
            return error("报价不能大于9999999999999999");
        }

        // 验证数值字段必须为正数
        if (item.getMinMum().compareTo(BigDecimal.ZERO) < 0) {
            return error("起订量必须为正数");
        }
        if (item.getPurchasePrice().compareTo(BigDecimal.ZERO) < 0) {
            return error("阶梯量起必须为正数");
        }
        if (item.getStepQuantity().compareTo(BigDecimal.ZERO) < 0) {
            return error("阶梯量止必须为正数");
        }
        if (item.getQuotePrice().compareTo(BigDecimal.ZERO) < 0) {
            return error("报价必须为正数");
        }

        return null;
    }


    /**
     * 修改内包材报价
     * <p>
     * 更新单条内包材报价记录，包含以下功能：
     * 1. 权限验证（需有编辑权限）
     * 2. 操作日志记录
     * 3. 调用服务层执行实际更新操作
     *
     * @param costEstimationInPackPrice 内包材报价对象，包含要更新的字段
     * @return 操作结果，成功返回更新的记录数，失败返回错误信息
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:edit')")
    @Log(title = "内包材报价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationInPackPrice costEstimationInPackPrice) {
        // 调用服务层方法执行数据更新，并返回操作结果
        return toAjax(costEstimationInPackPriceService.updateCostEstimationInPackPrice(costEstimationInPackPrice));
    }

    /**
     * 删除内包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:remove')")
    @Log(title = "内包材报价", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationInPackPriceService.deleteCostEstimationInPackPriceByIds(ids));
    }



    /**
     * 导入内包材报价数据
     * <p>
     * 1. 检查上传文件和审批明细ID是否有效
     * 2. 获取当前最大批次号并加1作为新批次号
     * 3. 解析Excel文件数据
     * 4. 设置每条记录的公共字段
     * 5. 批量插入数据并返回导入结果
     *
     * 注意：在高并发场景下，建议使用数据库序列或分布式锁来保证批次号的唯一性
     *
     * @param file 上传的Excel文件，必须包含有效的内包材报价数据
     * @param approvalDetailsId 关联的审批明细ID，不能为空
     * @return 导入结果，包含成功导入的记录数
     * @throws Exception 如果文件为空、审批明细ID为空或Excel解析失败时抛出异常
     */
    @Log(title = "内包材报价", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, String approvalDetailsId) throws Exception {
        // 1. 参数校验
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        if (StringUtils.isEmpty(approvalDetailsId)) {
            throw new IllegalArgumentException("审批明细ID不能为空");
        }

        // 2. 在事务中获取批次号并插入数据，避免并发问题
        int insertedCount = costEstimationInPackPriceService.importCostEstimationData(file.getInputStream(), approvalDetailsId);

        return success(String.format("成功导入%d条数据", insertedCount));
    }

    @Log(title = "内包材报价")
    @GetMapping("/getMaxdef1")
    public AjaxResult getMaxdef1(String approvalDetailsId) throws Exception
    {
        int i = costEstimationInPackPriceService.selectMaxDef1(approvalDetailsId);
        return success(i);
    }


    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        util.importTemplateExcel(response, "内包材报价数据");
    }


}
