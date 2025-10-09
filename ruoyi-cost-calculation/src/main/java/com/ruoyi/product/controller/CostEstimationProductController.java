package com.ruoyi.product.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.annotation.RepeatSubmit;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.product.domain.CostEstimationProduct;
import com.ruoyi.product.service.ICostEstimationProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 产品基本信息Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-02
 */
@RestController
@RequestMapping("/cost/product")
public class CostEstimationProductController extends BaseController
{
    @Autowired
    private ICostEstimationProductService costEstimationProductService;

    /**
     * 查询产品基本信息列表
     */
    @PreAuthorize("@ss.hasPermi('cost:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationProduct costEstimationProduct)
    {
        startPage();
        List<CostEstimationProduct> list = costEstimationProductService.selectCostEstimationProductList(costEstimationProduct);
        return getDataTable(list);
    }


     // @PreAuthorize("@ss.hasPermi('cost:product:getMaterialList')")
    @GetMapping("/getMaterialList")
    public AjaxResult list(@RequestParam Map<String,Object> map)
    {
        // materialCode参数必填
        if (map == null || !map.containsKey("materialCode") || map.get("materialCode") == null) {
            return AjaxResult.error("参数materialCode为必填项");
        }
        List<Map<String,Object>> list = costEstimationProductService.getMaterialList(map);
        return AjaxResult.success(list);
    }

    @GetMapping("/getLGFList")
    public AjaxResult getLGFList(String flag)
    {
        if (Objects.isNull(flag)){
            return AjaxResult.error("参数flag为必填项,请检查参数");
        }
        //根据前端参数查询料工费对应列表数据
        List<String> list = costEstimationProductService.getLGFList(flag);
        return AjaxResult.success(list);
    }

    /**
     * 导出产品基本信息列表
     */
    @PreAuthorize("@ss.hasPermi('cost:product:export')")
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
    @PreAuthorize("@ss.hasPermi('cost:product:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        costEstimationProductService.checkUserDataScope(id);
        return success(costEstimationProductService.selectCostEstimationProductById(id));
    }

    /**
     * 新增产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('cost:product:add')")
    @Log(title = "产品基本信息", businessType = BusinessType.INSERT)
    @PostMapping
    @RepeatSubmit(interval = 2000, message = "请求过于频繁,请勿重复提交")
    public AjaxResult add(@RequestBody CostEstimationProduct costEstimationProduct)
    {
        return toAjax(costEstimationProductService.insertCostEstimationProduct(costEstimationProduct));
    }

    /**
     * 修改产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('cost:product:edit')")
    @Log(title = "产品基本信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationProduct costEstimationProduct)
    {
        return toAjax(costEstimationProductService.updateCostEstimationProduct(costEstimationProduct));
    }

    /**
     * 删除产品基本信息
     */
    @PreAuthorize("@ss.hasPermi('cost:product:remove')")
    @Log(title = "产品基本信息", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationProductService.deleteCostEstimationProductByIds(ids));
    }
}
