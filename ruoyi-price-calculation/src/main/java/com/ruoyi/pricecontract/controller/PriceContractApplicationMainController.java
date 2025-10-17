package com.ruoyi.pricecontract.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 合同价格申请主表Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@RestController
@RequestMapping("/pricecontract/main")
public class PriceContractApplicationMainController extends BaseController
{
    @Autowired
    private IPriceContractApplicationMainService priceContractApplicationMainService;

    /**
     * 查询合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain)
    {
        startPage();
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationMain priceContractApplicationMain)
    {
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        ExcelUtil<PriceContractApplicationMain> util = new ExcelUtil<PriceContractApplicationMain>(PriceContractApplicationMain.class);
        util.exportExcel(response, list, "合同价格申请主表数据");
    }

    /**
     * 获取合同价格申请主表详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationMainService.selectPriceContractApplicationMainById(id));
    }

    /**
     * 新增合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:add')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        return toAjax(priceContractApplicationMainService.insertPriceContractApplicationMain(priceContractApplicationMain));
    }

    /**
     * 修改合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:edit')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        return toAjax(priceContractApplicationMainService.updatePriceContractApplicationMain(priceContractApplicationMain));
    }

    /**
     * 删除合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:remove')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationMainService.deletePriceContractApplicationMainByIds(ids));
    }
}
