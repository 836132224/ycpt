package com.ruoyi.grossmarginrule.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.service.IPriceGrossMarginRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 毛利率规则维护Controller
 * 
 * @author 殷瑜泰
 * @date 2025-04-01
 */
@RestController
@RequestMapping("/system/grossmarginrule")
public class PriceGrossMarginRuleController extends BaseController
{
    @Autowired
    private IPriceGrossMarginRuleService priceGrossMarginRuleService;

    /**
     * 查询毛利率规则维护列表
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceGrossMarginRule priceGrossMarginRule)
    {
        startPage();
        List<PriceGrossMarginRule> list = priceGrossMarginRuleService.selectPriceGrossMarginRuleList(priceGrossMarginRule);
        return getDataTable(list);
    }

    /**
     * 导出毛利率规则维护列表
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:export')")
    @Log(title = "毛利率规则维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceGrossMarginRule priceGrossMarginRule)
    {
        List<PriceGrossMarginRule> list = priceGrossMarginRuleService.selectPriceGrossMarginRuleList(priceGrossMarginRule);
        ExcelUtil<PriceGrossMarginRule> util = new ExcelUtil<PriceGrossMarginRule>(PriceGrossMarginRule.class);
        util.exportExcel(response, list, "毛利率规则维护数据");
    }

    /**
     * 获取毛利率规则维护详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceGrossMarginRuleService.selectPriceGrossMarginRuleById(id));
    }


    /**
     * 新增毛利率规则维护
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:add')")
    @Log(title = "毛利率规则维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceGrossMarginRule priceGrossMarginRule)
    {
        return toAjax(priceGrossMarginRuleService.insertPriceGrossMarginRule(priceGrossMarginRule));
    }

    /**
     * 修改毛利率规则维护
     */
//    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:edit')")
//    @Log(title = "毛利率规则维护", businessType = BusinessType.UPDATE)
//    @PutMapping
//    public AjaxResult edit(@RequestBody PriceGrossMarginRule priceGrossMarginRule)
//    {
//        return toAjax(priceGrossMarginRuleService.updatePriceGrossMarginRule(priceGrossMarginRule));
//    }

    /**
     * 删除毛利率规则维护
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:remove')")
    @Log(title = "毛利率规则维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{id}")
    public AjaxResult remove(@PathVariable Long[] id)
    {
        return toAjax(priceGrossMarginRuleService.deletePriceGrossMarginRuleByIds(id));
    }


    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<PriceGrossMarginRule> util = new ExcelUtil<PriceGrossMarginRule>(PriceGrossMarginRule.class);
        util.importTemplateExcel(response, "毛利率规则信息模版");
    }


    // importData

    @Log(title = "毛利率规则信息模版", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PriceGrossMarginRule> util = new ExcelUtil<PriceGrossMarginRule>(PriceGrossMarginRule.class);
        List<PriceGrossMarginRule> priceGrossMarginRuleList = util.importExcel(file.getInputStream());

         String operName = getUsername();
         String message = priceGrossMarginRuleService.importPriceGrossMarginRule(priceGrossMarginRuleList, updateSupport, operName);
        return AjaxResult.success(message);
    }



}
