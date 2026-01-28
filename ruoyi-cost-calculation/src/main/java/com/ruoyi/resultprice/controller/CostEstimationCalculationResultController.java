package com.ruoyi.resultprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.resultprice.domain.CostEstimationCalculationResult;
import com.ruoyi.resultprice.service.ICostEstimationCalculationResultService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 测算结果Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-08
 */
@RestController
@RequestMapping("/cost/resultprice")
public class CostEstimationCalculationResultController extends BaseController
{
    @Autowired
    private ICostEstimationCalculationResultService costEstimationCalculationResultService;

    /**
     * 查询测算结果列表
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationCalculationResult costEstimationCalculationResult)
    {
        startPage();
        List<CostEstimationCalculationResult> list = costEstimationCalculationResultService.selectCostEstimationCalculationResultList(costEstimationCalculationResult);
        return getDataTable(list);
    }

    /**
     * 导出测算结果列表
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:export')")
    @Log(title = "测算结果", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationCalculationResult costEstimationCalculationResult)
    {
        List<CostEstimationCalculationResult> list = costEstimationCalculationResultService.selectCostEstimationCalculationResultList(costEstimationCalculationResult);
        ExcelUtil<CostEstimationCalculationResult> util = new ExcelUtil<CostEstimationCalculationResult>(CostEstimationCalculationResult.class);
        util.exportExcel(response, list, "测算结果数据");
    }

    /**
     * 获取测算结果详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(costEstimationCalculationResultService.selectCostEstimationCalculationResultById(id));
    }

    /**
     * 新增测算结果
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:add')")
    @Log(title = "测算结果", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationCalculationResult costEstimationCalculationResult)
    {
        return toAjax(costEstimationCalculationResultService.insertCostEstimationCalculationResult(costEstimationCalculationResult));
    }

    /**
     * 批量新增测算结果
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:add')")
    @Log(title = "测算结果", businessType = BusinessType.INSERT)
    @PostMapping("/addBatch")
    public AjaxResult addBatch(@RequestBody List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        return toAjax(costEstimationCalculationResultService.insertCostEstimationCalculationResultBatch(costEstimationCalculationResults));
    }

    /**
     * 修改测算结果
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:edit')")
    @Log(title = "测算结果", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationCalculationResult costEstimationCalculationResult)
    {
        return toAjax(costEstimationCalculationResultService.updateCostEstimationCalculationResult(costEstimationCalculationResult));
    }

    /**
     * 批量修改测算结果
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:edit')")
    @Log(title = "测算结果", businessType = BusinessType.UPDATE)
    @PutMapping("/editBatch")
    public AjaxResult editBatch(@RequestBody List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        return toAjax(costEstimationCalculationResultService.updateCostEstimationCalculationResultBatch(costEstimationCalculationResults));
    }

    /**
     * 高效批量修改测算结果
     * 根据数据量自动选择最优策略
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:edit')")
    @Log(title = "测算结果", businessType = BusinessType.UPDATE)
    @PutMapping("/editBatchOptimized")
    public AjaxResult editBatchOptimized(@RequestBody List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        return toAjax(costEstimationCalculationResultService.updateCostEstimationCalculationResultBatchOptimized(costEstimationCalculationResults));
    }

    /**
     * 智能批量修改测算结果
     * 根据数据量和字段特征自动选择最优更新策略
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:edit')")
    @Log(title = "测算结果", businessType = BusinessType.UPDATE)
    @PutMapping("/editBatchSmart")
    public AjaxResult editBatchSmart(@RequestBody List<CostEstimationCalculationResult> costEstimationCalculationResults)
    {
        return toAjax(costEstimationCalculationResultService.updateCostEstimationCalculationResultBatchSmart(costEstimationCalculationResults));
    }

    /**
     * 删除测算结果
     */
    @PreAuthorize("@ss.hasPermi('cost:resultprice:remove')")
    @Log(title = "测算结果", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationCalculationResultService.deleteCostEstimationCalculationResultByIds(ids));
    }
}
