package com.ruoyi.pricecontractgrandson.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractgrandson.service.IPriceContractApplicationGrandsonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 合同价格申请商品明细Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-20
 */
@RestController
@RequestMapping("/pricecontractgrandson/grandson")
public class PriceContractApplicationGrandsonController extends BaseController
{
    @Autowired
    private IPriceContractApplicationGrandsonService priceContractApplicationGrandsonService;

    /**
     * 查询合同价格申请商品明细列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        startPage();
        List<PriceContractApplicationGrandson> list = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请商品明细列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:export')")
    @Log(title = "合同价格申请商品明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        List<PriceContractApplicationGrandson> list = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
        ExcelUtil<PriceContractApplicationGrandson> util = new ExcelUtil<PriceContractApplicationGrandson>(PriceContractApplicationGrandson.class);
        util.exportExcel(response, list, "合同价格申请商品明细数据");
    }

    /**
     * 获取合同价格申请商品明细详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonById(id));
    }

    /**
     * 新增合同价格申请商品明细
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:add')")
    @Log(title = "合同价格申请商品明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        return toAjax(priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(priceContractApplicationGrandson));
    }

    /**
     * 修改合同价格申请商品明细
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:edit')")
    @Log(title = "合同价格申请商品明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        return toAjax(priceContractApplicationGrandsonService.updatePriceContractApplicationGrandson(priceContractApplicationGrandson));
    }

    /**
     * 删除合同价格申请商品明细
     */
    @PreAuthorize("@ss.hasPermi('pricecontractgrandson:grandson:remove')")
    @Log(title = "合同价格申请商品明细", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationGrandsonService.deletePriceContractApplicationGrandsonByIds(ids));
    }
}
