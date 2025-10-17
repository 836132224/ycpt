package com.ruoyi.contractfile.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 合同价格申请附件Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@RestController
@RequestMapping("/pricecontract/file")
public class PriceContractApplicationMainFileController extends BaseController
{
    @Autowired
    private IPriceContractApplicationMainFileService priceContractApplicationMainFileService;

    /**
     * 查询合同价格申请附件列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        startPage();
        List<PriceContractApplicationMainFile> list = priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile);
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请附件列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:export')")
    @Log(title = "合同价格申请附件", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        List<PriceContractApplicationMainFile> list = priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile);
        ExcelUtil<PriceContractApplicationMainFile> util = new ExcelUtil<PriceContractApplicationMainFile>(PriceContractApplicationMainFile.class);
        util.exportExcel(response, list, "合同价格申请附件数据");
    }

    /**
     * 获取合同价格申请附件详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationMainFileService.selectPriceContractApplicationMainFileById(id));
    }

    /**
     * 新增合同价格申请附件
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:add')")
    @Log(title = "合同价格申请附件", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        return toAjax(priceContractApplicationMainFileService.insertPriceContractApplicationMainFile(priceContractApplicationMainFile));
    }

    /**
     * 修改合同价格申请附件
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:edit')")
    @Log(title = "合同价格申请附件", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationMainFile priceContractApplicationMainFile)
    {
        return toAjax(priceContractApplicationMainFileService.updatePriceContractApplicationMainFile(priceContractApplicationMainFile));
    }

    /**
     * 删除合同价格申请附件
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:file:remove')")
    @Log(title = "合同价格申请附件", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationMainFileService.deletePriceContractApplicationMainFileByIds(ids));
    }
}
