package com.ruoyi.approvalprocess.controller;

import com.ruoyi.approvalprocess.domain.CostEstimationApprovalDetailsProcess;
import com.ruoyi.approvalprocess.service.ICostEstimationApprovalDetailsProcessService;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 流程确认Controller
 * 
 * @author 殷瑜泰
 */
@RestController
@RequestMapping("/cost/process")
public class CostEstimationApprovalDetailsProcessController extends BaseController
{
    @Autowired
    private ICostEstimationApprovalDetailsProcessService costEstimationApprovalDetailsProcessService;

    /**
     * 查询流程确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:process:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        startPage();
        List<CostEstimationApprovalDetailsProcess> list = costEstimationApprovalDetailsProcessService.selectCostEstimationApprovalDetailsProcessList(costEstimationApprovalDetailsProcess);
        return getDataTable(list);
    }

    /**
     * 导出流程确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:process:export')")
    @Log(title = "流程确认", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        List<CostEstimationApprovalDetailsProcess> list = costEstimationApprovalDetailsProcessService.selectCostEstimationApprovalDetailsProcessList(costEstimationApprovalDetailsProcess);
        ExcelUtil<CostEstimationApprovalDetailsProcess> util = new ExcelUtil<CostEstimationApprovalDetailsProcess>(CostEstimationApprovalDetailsProcess.class);
        util.exportExcel(response, list, "流程确认数据");
    }

    /**
     * 获取流程确认详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:process:query')")
    @GetMapping(value = "/{approvalDetailsId}")
    public AjaxResult getInfo(@PathVariable("approvalDetailsId") Long approvalDetailsId)
    {
        return success(costEstimationApprovalDetailsProcessService.selectCostEstimationApprovalDetailsProcessByApprovalDetailsId(approvalDetailsId));
    }

    /**
     * 新增流程确认
     */
    @PreAuthorize("@ss.hasPermi('cost:process:add')")
    @Log(title = "流程确认", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        return toAjax(costEstimationApprovalDetailsProcessService.insertCostEstimationApprovalDetailsProcess(costEstimationApprovalDetailsProcess));
    }

    /**
     * 修改流程确认
     */
    @PreAuthorize("@ss.hasPermi('cost:process:edit')")
    @Log(title = "流程确认", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalDetailsProcess costEstimationApprovalDetailsProcess)
    {
        return toAjax(costEstimationApprovalDetailsProcessService.updateCostEstimationApprovalDetailsProcess(costEstimationApprovalDetailsProcess));
    }

    /**
     * 删除流程确认
     */
    @PreAuthorize("@ss.hasPermi('cost:process:remove')")
    @Log(title = "流程确认", businessType = BusinessType.DELETE)
	@DeleteMapping("/{approvalDetailsIds}")
    public AjaxResult remove(@PathVariable Long[] approvalDetailsIds)
    {
        return toAjax(costEstimationApprovalDetailsProcessService.deleteCostEstimationApprovalDetailsProcessByApprovalDetailsIds(approvalDetailsIds));
    }
}
