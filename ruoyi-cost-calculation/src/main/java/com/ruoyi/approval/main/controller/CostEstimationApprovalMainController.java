package com.ruoyi.approval.main.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.product.domain.CostEstimationProduct;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 成本测算审批主Controller
 * 
 * @author ruoyi
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/approval/main")
public class CostEstimationApprovalMainController extends BaseController
{
    @Autowired
    private ICostEstimationApprovalMainService costEstimationApprovalMainService;


    /**
     * 查询成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationApprovalMain costEstimationApprovalMain)
    {
        startPage();
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        return getDataTable(list);
    }

    /**
     * 导出成本测算审批主列表
     */
    @PreAuthorize("@ss.hasPermi('approval:main:export')")
    @Log(title = "成本测算审批主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationApprovalMain costEstimationApprovalMain)
    {
        List<CostEstimationApprovalMain> list = costEstimationApprovalMainService.selectCostEstimationApprovalMainList(costEstimationApprovalMain);
        ExcelUtil<CostEstimationApprovalMain> util = new ExcelUtil<CostEstimationApprovalMain>(CostEstimationApprovalMain.class);
        util.exportExcel(response, list, "成本测算审批主数据");
    }

    /**
     * 获取成本测算审批主详细信息
     */
//    @PreAuthorize("@ss.hasPermi('approval:main:query')")
    @GetMapping(value = "/details/{id}")
    @Anonymous
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        CostEstimationApprovalMain costEstimationApprovalMain = costEstimationApprovalMainService.selectCostEstimationApprovalMainById(id);
        List<CostEstimationProduct> productList = costEstimationApprovalMain.getCostEstimationProductList();
        return success(productList);
    }

    /**
     * 新增成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:add')")
    @Log(title = "成本测算审批主", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain)
    {
        return toAjax(costEstimationApprovalMainService.insertCostEstimationApprovalMain(costEstimationApprovalMain));
    }

    /**
     * 修改成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:edit')")
    @Log(title = "成本测算审批主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationApprovalMain costEstimationApprovalMain)
    {
        return toAjax(costEstimationApprovalMainService.updateCostEstimationApprovalMain(costEstimationApprovalMain));
    }



    @PutMapping("/editBatch")
    public AjaxResult editBatch(@RequestBody List<CostEstimationApprovalMain> costEstimationApprovalMainList)
    {
        int i = costEstimationApprovalMainService.updateBatch(costEstimationApprovalMainList);
        if(i == -1){
            return AjaxResult.error("撤销失败");
        }else {
            return AjaxResult.success("撤销成功",i);
        }
    }



    /**
     * 删除成本测算审批主
     */
    @PreAuthorize("@ss.hasPermi('approval:main:remove')")
    @Log(title = "成本测算审批主", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationApprovalMainService.deleteCostEstimationApprovalMainByIds(ids));
    }


}
