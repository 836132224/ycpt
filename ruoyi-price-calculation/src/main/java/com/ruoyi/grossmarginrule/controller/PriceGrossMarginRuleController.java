package com.ruoyi.grossmarginrule.controller;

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
import com.ruoyi.grossmarginrule.domain.PriceGrossMarginRule;
import com.ruoyi.grossmarginrule.service.IPriceGrossMarginRuleService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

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
    @GetMapping(value = "/{mechanismType}")
    public AjaxResult getInfo(@PathVariable("mechanismType") Long mechanismType)
    {
        return success(priceGrossMarginRuleService.selectPriceGrossMarginRuleByMechanismType(mechanismType));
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
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:edit')")
    @Log(title = "毛利率规则维护", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceGrossMarginRule priceGrossMarginRule)
    {
        return toAjax(priceGrossMarginRuleService.updatePriceGrossMarginRule(priceGrossMarginRule));
    }

    /**
     * 删除毛利率规则维护
     */
    @PreAuthorize("@ss.hasPermi('system:grossmarginrule:remove')")
    @Log(title = "毛利率规则维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{mechanismTypes}")
    public AjaxResult remove(@PathVariable Long[] mechanismTypes)
    {
        return toAjax(priceGrossMarginRuleService.deletePriceGrossMarginRuleByMechanismTypes(mechanismTypes));
    }
}
