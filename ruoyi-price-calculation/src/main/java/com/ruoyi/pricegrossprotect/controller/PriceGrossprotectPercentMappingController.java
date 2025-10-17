package com.ruoyi.pricegrossprotect.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;
import com.ruoyi.pricegrossprotect.service.IPriceGrossprotectPercentMappingService;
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
import org.springframework.web.multipart.MultipartFile;

/**
 * 毛保比例映射Controller
 * 
 * @author ruoyi
 * @date 2025-10-17
 */
@RestController
@RequestMapping("/system/mapping")
public class PriceGrossprotectPercentMappingController extends BaseController
{
    @Autowired
    private IPriceGrossprotectPercentMappingService priceGrossprotectPercentMappingService;

    /**
     * 查询毛保比例映射列表
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        startPage();
        List<PriceGrossprotectPercentMapping> list = priceGrossprotectPercentMappingService.selectPriceGrossprotectPercentMappingList(priceGrossprotectPercentMapping);
        return getDataTable(list);
    }

    /**
     * 导出毛保比例映射列表
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:export')")
    @Log(title = "毛保比例映射", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        List<PriceGrossprotectPercentMapping> list = priceGrossprotectPercentMappingService.selectPriceGrossprotectPercentMappingList(priceGrossprotectPercentMapping);
        ExcelUtil<PriceGrossprotectPercentMapping> util = new ExcelUtil<PriceGrossprotectPercentMapping>(PriceGrossprotectPercentMapping.class);
        util.exportExcel(response, list, "毛保比例映射数据");
    }

    /**
     * 获取毛保比例映射详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:query')")
    @GetMapping(value = "/{customerCode}")
    public AjaxResult getInfo(@PathVariable("customerCode") String customerCode)
    {
        return success(priceGrossprotectPercentMappingService.selectPriceGrossprotectPercentMappingByCustomerCode(customerCode));
    }

    /**
     * 新增毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:add')")
    @Log(title = "毛保比例映射", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        return toAjax(priceGrossprotectPercentMappingService.insertPriceGrossprotectPercentMapping(priceGrossprotectPercentMapping));
    }

    /**
     * 修改毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:edit')")
    @Log(title = "毛保比例映射", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        return toAjax(priceGrossprotectPercentMappingService.updatePriceGrossprotectPercentMapping(priceGrossprotectPercentMapping));
    }

    /**
     * 删除毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:remove')")
    @Log(title = "毛保比例映射", businessType = BusinessType.DELETE)
	@DeleteMapping("/{customerCodes}")
    public AjaxResult remove(@PathVariable String[] customerCodes)
    {
        return toAjax(priceGrossprotectPercentMappingService.deletePriceGrossprotectPercentMappingByCustomerCodes(customerCodes));
    }

    /**
     * 下载模板
     */
//    @PreAuthorize("@ss.hasPermi('system:mapping:download')")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<PriceGrossprotectPercentMapping> util = new ExcelUtil<PriceGrossprotectPercentMapping>(PriceGrossprotectPercentMapping.class);
        util.importTemplateExcel(response, "毛保比例映射数据");
    }

    /**
     * 导入数据
     */
    @PreAuthorize("@ss.hasPermi('system:mapping:import')")
    @Log(title = "毛保比例映射", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<PriceGrossprotectPercentMapping> util = new ExcelUtil<PriceGrossprotectPercentMapping>(PriceGrossprotectPercentMapping.class);
        List<PriceGrossprotectPercentMapping> mappingList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = priceGrossprotectPercentMappingService.importMapping(mappingList, updateSupport, operName);
        return AjaxResult.success(message);
    }
}
