package com.ruoyi.priceDistributionGrossRatio.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.priceDistributionGrossRatio.domain.PriceDistributionGrossRatio;
import com.ruoyi.priceDistributionGrossRatio.service.IPriceDistributionGrossRatioService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 分销毛保比例映射Controller
 *
 * @author ruoyi
 * @date 2026-02-04
 */

@Slf4j
@RestController
@RequestMapping("/system/ratioMap")
public class PriceDistributionGrossRatioController extends BaseController {
    @Autowired
    private IPriceDistributionGrossRatioService priceDistributionGrossRatioService;

    /**
     * 查询分销毛保比例映射列表
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceDistributionGrossRatio priceDistributionGrossRatio) {
        startPage();
        List<PriceDistributionGrossRatio> list = priceDistributionGrossRatioService.selectPriceDistributionGrossRatioList(priceDistributionGrossRatio);
        return getDataTable(list);
    }

    /**
     * 导出分销毛保比例映射列表
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:export')")
    @Log(title = "分销毛保比例映射", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceDistributionGrossRatio priceDistributionGrossRatio) {
        List<PriceDistributionGrossRatio> list = priceDistributionGrossRatioService.selectPriceDistributionGrossRatioList(priceDistributionGrossRatio);
        ExcelUtil<PriceDistributionGrossRatio> util = new ExcelUtil<>(PriceDistributionGrossRatio.class);
        util.exportExcel(response, list, "分销毛保比例映射数据");
    }

    /**
     * 获取分销毛保比例映射详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(priceDistributionGrossRatioService.selectPriceDistributionGrossRatioById(id));
    }

    /**
     * 新增分销毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:add')")
    @Log(title = "分销毛保比例映射", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceDistributionGrossRatio priceDistributionGrossRatio) {
        return toAjax(priceDistributionGrossRatioService.insertPriceDistributionGrossRatio(priceDistributionGrossRatio));
    }

    /**
     * 修改分销毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:edit')")
    @Log(title = "分销毛保比例映射", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceDistributionGrossRatio priceDistributionGrossRatio) {
        return toAjax(priceDistributionGrossRatioService.updatePriceDistributionGrossRatio(priceDistributionGrossRatio));
    }


    /**
     * 删除分销毛保比例映射
     */
    @PreAuthorize("@ss.hasPermi('system:ratioMap:remove')")
    @Log(title = "分销毛保比例映射", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(priceDistributionGrossRatioService.deletePriceDistributionGrossRatioByIds(ids));
    }

    /**
     * 下载模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response) {
        ExcelUtil<PriceDistributionGrossRatio> util = new ExcelUtil<>(PriceDistributionGrossRatio.class);
        util.importTemplateExcel(response, "分销毛保比例映射数据");
    }

    /**
     * 导入数据
     */
    @Log(title = "分销毛保比例映射", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<PriceDistributionGrossRatio> util = new ExcelUtil<>(PriceDistributionGrossRatio.class);
        List<PriceDistributionGrossRatio> mappingList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = priceDistributionGrossRatioService.importMapping(mappingList, updateSupport, operName);
        return AjaxResult.success(message);
    }

}
