package com.ruoyi.pricecontractson.controller;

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
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 合同价格申请子Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@RestController
@RequestMapping("/pricecontract/son")
public class PriceContractApplicationSonController extends BaseController
{
    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    /**
     * 查询合同价格申请子列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationSon priceContractApplicationSon)
    {
        startPage();
        List<PriceContractApplicationSon> list = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请子列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:export')")
    @Log(title = "合同价格申请子", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationSon priceContractApplicationSon)
    {
        List<PriceContractApplicationSon> list = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
        ExcelUtil<PriceContractApplicationSon> util = new ExcelUtil<PriceContractApplicationSon>(PriceContractApplicationSon.class);
        util.exportExcel(response, list, "合同价格申请子数据");
    }

    /**
     * 获取合同价格申请子详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationSonService.selectPriceContractApplicationSonById(id));
    }

    /**
     * 新增合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:add')")
    @Log(title = "合同价格申请子", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationSon priceContractApplicationSon)
    {
        return toAjax(priceContractApplicationSonService.insertPriceContractApplicationSon(priceContractApplicationSon));
    }

    /**
     * 修改合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:edit')")
    @Log(title = "合同价格申请子", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationSon priceContractApplicationSon)
    {
        return toAjax(priceContractApplicationSonService.updatePriceContractApplicationSon(priceContractApplicationSon));
    }

    /**
     * 删除合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:remove')")
    @Log(title = "合同价格申请子", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationSonService.deletePriceContractApplicationSonByIds(ids));
    }
}
