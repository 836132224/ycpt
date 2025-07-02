package com.ruoyi.product.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.service.ICostEstimationProductService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 产品基本信息Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/product/product")
public class CostEstimationProductController extends BaseController
{
    @Autowired
    private ICostEstimationProductService costEstimationProductService;

    /**
     * 查询产品基本信息列表
     */
    @PreAuthorize("@ss.hasPermi('product:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationProduct costEstimationProduct)
    {
        startPage();
        List<CostEstimationProduct> list = costEstimationProductService.selectCostEstimationProductList(costEstimationProduct);
        return getDataTable(list);
    }

    /**
     * 导出产品基本信息列表
     */
    @PreAuthorize("@ss.hasPermi('product:product:export')")
    @Log(title = "产品基本信息", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationProduct costEstimationProduct)
    {
        List<CostEstimationProduct> list = costEstimationProductService.selectCostEstimationProductList(costEstimationProduct);
        ExcelUtil<CostEstimationProduct> util = new ExcelUtil<CostEstimationProduct>(CostEstimationProduct.class);
        util.exportExcel(response, list, "产品基本信息数据");
    }

    /**
     * 获取产品基本信息详细信息
     */
    @PreAuthorize("@ss.hasPermi('product:product:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(costEstimationProductService.selectCostEstimationProductById(id));
    }

    /**
     * 新增产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('product:product:add')")
    @Log(title = "产品基本信息", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationProduct costEstimationProduct)
    {
        return toAjax(costEstimationProductService.insertCostEstimationProduct(costEstimationProduct));
    }

    /**
     * 修改产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('product:product:edit')")
    @Log(title = "产品基本信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationProduct costEstimationProduct)
    {
        return toAjax(costEstimationProductService.updateCostEstimationProduct(costEstimationProduct));
    }

    /**
     * 删除产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('product:product:remove')")
    @Log(title = "产品基本信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationProductService.deleteCostEstimationProductByIds(ids));
    }
}
