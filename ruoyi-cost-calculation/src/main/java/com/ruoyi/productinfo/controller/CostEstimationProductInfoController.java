package com.ruoyi.productinfo.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.productinfo.domain.CostEstimationProductInfo;
import com.ruoyi.productinfo.service.ICostEstimationProductInfoService;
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
 * 成本估算产品信息Controller
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
@RestController
@RequestMapping("/cost/info")
public class CostEstimationProductInfoController extends BaseController
{
    @Autowired
    private ICostEstimationProductInfoService costEstimationProductInfoService;

    /**
     * 查询成本估算产品信息列表
     */
//    @PreAuthorize("@ss.hasPermi('system:info:list')")
    @GetMapping("/list")
    @Anonymous
    public TableDataInfo list(CostEstimationProductInfo costEstimationProductInfo)
    {
        startPage();
        List<CostEstimationProductInfo> list = costEstimationProductInfoService.selectCostEstimationProductInfoList(costEstimationProductInfo);
        return getDataTable(list);
    }


    @GetMapping("/nopage")
    @Anonymous
    public AjaxResult nopage(CostEstimationProductInfo costEstimationProductInfo)
    {
        List<CostEstimationProductInfo> list = costEstimationProductInfoService.selectCostEstimationProductInfoList(costEstimationProductInfo);
        return AjaxResult.success(list);
    }

    /**
     * 导出成本估算产品信息列表
     */
    @PreAuthorize("@ss.hasPermi('system:info:export')")
    @Log(title = "成本估算产品信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationProductInfo costEstimationProductInfo)
    {
        List<CostEstimationProductInfo> list = costEstimationProductInfoService.selectCostEstimationProductInfoList(costEstimationProductInfo);
        ExcelUtil<CostEstimationProductInfo> util = new ExcelUtil<CostEstimationProductInfo>(CostEstimationProductInfo.class);
        util.exportExcel(response, list, "成本估算产品信息数据");
    }


    /**
     * 获取成本估算产品信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:info:query')")
    @GetMapping(value = "/{productCategory}")
    public AjaxResult getInfo(@PathVariable("productCategory") String productCategory)
    {
        return success(costEstimationProductInfoService.selectCostEstimationProductInfoByProductCategory(productCategory));
    }

    /**
     * 新增成本估算产品信息
     */
    @PreAuthorize("@ss.hasPermi('system:info:add')")
    @Log(title = "成本估算产品信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationProductInfo costEstimationProductInfo)
    {
        return toAjax(costEstimationProductInfoService.insertCostEstimationProductInfo(costEstimationProductInfo));
    }

    /**
     * 修改成本估算产品信息
     */
    @PreAuthorize("@ss.hasPermi('system:info:edit')")
    @Log(title = "成本估算产品信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationProductInfo costEstimationProductInfo)
    {
        return toAjax(costEstimationProductInfoService.updateCostEstimationProductInfo(costEstimationProductInfo));
    }

    /**
     * 删除成本估算产品信息
     */
    @PreAuthorize("@ss.hasPermi('system:info:remove')")
    @Log(title = "成本估算产品信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{productCategorys}")
    public AjaxResult remove(@PathVariable String[] productCategorys)
    {
        return toAjax(costEstimationProductInfoService.deleteCostEstimationProductInfoByProductCategorys(productCategorys));
    }
}
