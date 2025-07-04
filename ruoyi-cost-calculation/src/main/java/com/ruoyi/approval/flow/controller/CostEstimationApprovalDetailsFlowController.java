package com.ruoyi.approval.flow.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 人员确认Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-03
 */
@RestController
@RequestMapping("/cost/flow")
public class CostEstimationApprovalDetailsFlowController extends BaseController
{
    @Autowired
    private ICostEstimationApprovalDetailsFlowService costEstimationApprovalDetailsFlowService;

    /**
     * 查询人员确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        startPage();
        List<CostEstimationApprovalDetailsFlow> list = costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
        return getDataTable(list);
    }

    /**
     * 导出人员确认列表
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:export')")
    @Log(title = "人员确认", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        List<CostEstimationApprovalDetailsFlow> list = costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowList(costEstimationApprovalDetailsFlow);
        ExcelUtil<CostEstimationApprovalDetailsFlow> util = new ExcelUtil<CostEstimationApprovalDetailsFlow>(CostEstimationApprovalDetailsFlow.class);
        util.exportExcel(response, list, "人员确认数据");
    }

    /**
     * 获取人员确认详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(costEstimationApprovalDetailsFlowService.selectCostEstimationApprovalDetailsFlowById(id));
    }

    /**
     * 新增人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:add')")
    @Log(title = "人员确认", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        return toAjax(costEstimationApprovalDetailsFlowService.insertCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow));
    }

    /**
     * 修改人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:edit')")
    @Log(title = "人员确认", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalDetailsFlow costEstimationApprovalDetailsFlow)
    {
        return toAjax(costEstimationApprovalDetailsFlowService.updateCostEstimationApprovalDetailsFlow(costEstimationApprovalDetailsFlow));
    }

    /**
     * 删除人员确认
     */
    @PreAuthorize("@ss.hasPermi('cost:flow:remove')")
    @Log(title = "人员确认", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationApprovalDetailsFlowService.deleteCostEstimationApprovalDetailsFlowByIds(ids));
    }
}
