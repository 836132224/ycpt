package com.ruoyi.web.controller.system;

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
import com.ruoyi.common.core.domain.entity.SysRuleDetail;
import com.ruoyi.system.service.ISysRuleDetailService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 规则详情Controller
 * 
 * @author ruoyi
 * @date 2025-06-18
 */
@RestController
@RequestMapping("/detail")
public class SysRuleDetailController extends BaseController
{
    @Autowired
    private ISysRuleDetailService sysRuleDetailService;

    /**
     * 查询规则详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysRuleDetail sysRuleDetail)
    {
        startPage();
        List<SysRuleDetail> list = sysRuleDetailService.selectSysRuleDetailList(sysRuleDetail);
        return getDataTable(list);
    }

    /**
     * 导出规则详情列表
     */
    @PreAuthorize("@ss.hasPermi('system:detail:export')")
    @Log(title = "规则详情", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRuleDetail sysRuleDetail)
    {
        List<SysRuleDetail> list = sysRuleDetailService.selectSysRuleDetailList(sysRuleDetail);
        ExcelUtil<SysRuleDetail> util = new ExcelUtil<SysRuleDetail>(SysRuleDetail.class);
        util.exportExcel(response, list, "规则详情数据");
    }

    /**
     * 获取规则详情详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:detail:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(sysRuleDetailService.selectSysRuleDetailById(id));
    }

    /**
     * 新增规则详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:add')")
    @Log(title = "规则详情", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody SysRuleDetail sysRuleDetail)
    {
        return toAjax(sysRuleDetailService.insertSysRuleDetail(sysRuleDetail));
    }

    /**
     * 修改规则详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:edit')")
    @Log(title = "规则详情", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysRuleDetail sysRuleDetail)
    {
        return toAjax(sysRuleDetailService.updateSysRuleDetail(sysRuleDetail));
    }

    /**
     * 删除规则详情
     */
    @PreAuthorize("@ss.hasPermi('system:detail:remove')")
    @Log(title = "规则详情", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(sysRuleDetailService.deleteSysRuleDetailByIds(ids));
    }
}
