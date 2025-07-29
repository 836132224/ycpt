package com.ruoyi.mechanismdata.main.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.mechanismdata.main.service.IPriceMechanismFillingService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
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
 * 【请填写功能名称】Controller
 * 
 * @author ruoyi
 * @date 2025-04-24
 */
@RestController
@RequestMapping("/system/main")
public class PriceMechanismFillingController extends BaseController
{
    @Autowired
    private IPriceMechanismFillingService priceMechanismFillingService;

    /**
     * 查询【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('system:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismFillingMain priceMechanismFillingMain)
    {
        startPage();
        List<PriceMechanismFillingMain> list = priceMechanismFillingService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        return getDataTable(list);
    }

    /**
     * 导出【请填写功能名称】列表
     */
    @PreAuthorize("@ss.hasPermi('system:main:export')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceMechanismFillingMain priceMechanismFillingMain)
    {
        List<PriceMechanismFillingMain> list = priceMechanismFillingService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        ExcelUtil<PriceMechanismFillingMain> util = new ExcelUtil<PriceMechanismFillingMain>(PriceMechanismFillingMain.class);
        util.exportExcel(response, list, "【请填写功能名称】数据");
    }

    /**
     * 获取【请填写功能名称】详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:main:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(priceMechanismFillingService.selectPriceMechanismFillingMainById(id));
    }

    /**
     * 新增【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:main:add')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceMechanismFillingMain priceMechanismFillingMain)
    {
        return toAjax(priceMechanismFillingService.insertPriceMechanismFillingMain(priceMechanismFillingMain));
    }

    /**
     * 修改【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:main:edit')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismFillingMain priceMechanismFillingMain)
    {
        return toAjax(priceMechanismFillingService.updatePriceMechanismFillingMain(priceMechanismFillingMain));
    }

    /**
     * 删除【请填写功能名称】
     */
    @PreAuthorize("@ss.hasPermi('system:main:remove')")
    @Log(title = "【请填写功能名称】", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceMechanismFillingService.deletePriceMechanismFillingMainByIds(ids));
    }
}
