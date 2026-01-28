package com.ruoyi.approval.detail.controller;

import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.service.ICostEstimationApprovalDetailsService;
import com.ruoyi.common.annotation.Anonymous;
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
 * 成本测算审批明细Controller
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/approval/details")
public class CostEstimationApprovalDetailsController extends BaseController
{
    @Autowired
    private ICostEstimationApprovalDetailsService costEstimationApprovalDetailsService;

    /**
     * 查询成本测算审批明细列表
     */
    @PreAuthorize("@ss.hasPermi('approval:details:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        startPage();
        List<CostEstimationApprovalDetails> list = costEstimationApprovalDetailsService.selectCostEstimationApprovalDetailsList(costEstimationApprovalDetails);
        return getDataTable(list);
    }

    /**
     * 导出成本测算审批明细列表
     */
    @PreAuthorize("@ss.hasPermi('approval:details:export')")
    @Log(title = "成本测算审批明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        List<CostEstimationApprovalDetails> list = costEstimationApprovalDetailsService.selectCostEstimationApprovalDetailsList(costEstimationApprovalDetails);
        ExcelUtil<CostEstimationApprovalDetails> util = new ExcelUtil<CostEstimationApprovalDetails>(CostEstimationApprovalDetails.class);
        util.exportExcel(response, list, "成本测算审批明细数据");
    }

    /**
     * 获取成本测算审批明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('approval:details:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(costEstimationApprovalDetailsService.selectCostEstimationApprovalDetailsById(id));
    }

    /**
     * 新增成本测算审批明细
     */
    @PreAuthorize("@ss.hasPermi('approval:details:add')")
    @Log(title = "成本测算审批明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        return toAjax(costEstimationApprovalDetailsService.insertCostEstimationApprovalDetails(costEstimationApprovalDetails));
    }

    /**
     * 批量新增产品信息到测算基础信息列表
     */
    @PreAuthorize("@ss.hasPermi('approval:details:addBatch')")
    @Log(title = "批量新增产品信息到测算基础信息列表", businessType = BusinessType.INSERT)
    @PostMapping("/addBatch")
    @Anonymous
    public AjaxResult addBatch(@RequestBody List<CostEstimationApprovalDetails> costEstimationApprovalDetailsList)
    {
        return toAjax(costEstimationApprovalDetailsService.insertBatch(costEstimationApprovalDetailsList));
    }



    /**
     * 修改成本测算审批明细
     */
    @PreAuthorize("@ss.hasPermi('approval:details:edit')")
    @Log(title = "成本测算审批明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalDetails costEstimationApprovalDetails)
    {
        return toAjax(costEstimationApprovalDetailsService.updateCostEstimationApprovalDetails(costEstimationApprovalDetails));
    }


    /**
     * 批量修改成本测算审批明细
     *
     * @param costEstimationApprovalDetails 成本测算审批明细列表
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('approval:details:edit')")
    @Log(title = "成本测算审批明细", businessType = BusinessType.UPDATE)
    @PutMapping("/editBatch")
    public AjaxResult editBatch(@RequestBody List<CostEstimationApprovalDetails> costEstimationApprovalDetails)
    {
        return toAjax(costEstimationApprovalDetailsService.updateCostEstimationApprovalDetailsBatch(costEstimationApprovalDetails));
    }


    /**
     * 删除成本测算审批明细
     */
//    @PreAuthorize("@ss.hasPermi('approval:details:remove')")
//    @Log(title = "成本测算审批明细", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    @Anonymous
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationApprovalDetailsService.deleteCostEstimationApprovalDetailsByIds(ids));
    }
}
