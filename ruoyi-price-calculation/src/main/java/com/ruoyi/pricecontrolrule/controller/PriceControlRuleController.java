package com.ruoyi.pricecontrolrule.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 二手价规格维护Controller
 * 
 * @author 殷瑜泰
 * @date 2025-04-07
 */
@RestController
@RequestMapping("/calculation/pricecontrolrule")
public class PriceControlRuleController extends BaseController
{
    @Autowired
    private IPriceControlRuleService priceControlRuleService;

    /**
     * 查询二手价规格维护列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceControlRule priceControlRule)
    {
        startPage();
        List<PriceControlRule> list = priceControlRuleService.selectPriceControlRuleList(priceControlRule);
        return getDataTable(list);
    }

    /**
     * 导出二手价规格维护列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:export')")
    @Log(title = "二手价规格维护", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceControlRule priceControlRule)
    {
        List<PriceControlRule> list = priceControlRuleService.selectPriceControlRuleList(priceControlRule);
        ExcelUtil<PriceControlRule> util = new ExcelUtil<PriceControlRule>(PriceControlRule.class);
        util.exportExcel(response, list, "二手价规格维护数据");
    }

    /**
     * 获取二手价规格维护详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceControlRuleService.selectPriceControlRuleById(id));
    }

    /**
     * 新增二手价规格维护
     */
    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:add')")
    @Log(title = "二手价规格维护", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceControlRule priceControlRule)
    {
        return toAjax(priceControlRuleService.insertPriceControlRule(priceControlRule));
    }

    /**
     * 修改二手价规格维护
     */
//    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:edit')")
//    @Log(title = "二手价规格维护", businessType = BusinessType.UPDATE)
//    @PutMapping
//    public AjaxResult edit(@RequestBody PriceControlRule priceControlRule)
//    {
//        return toAjax(priceControlRuleService.updatePriceControlRule(priceControlRule));
//    }

    /**
     * 删除二手价规格维护
     */
    @PreAuthorize("@ss.hasPermi('system:pricecontrolrule:remove')")
    @Log(title = "二手价规格维护", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceControlRuleService.deletePriceControlRuleByIds(ids));
    }
}
