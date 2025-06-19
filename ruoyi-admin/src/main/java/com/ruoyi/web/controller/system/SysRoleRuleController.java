package com.ruoyi.web.controller.system;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.system.domain.vo.ColumnVo;
import com.ruoyi.system.domain.vo.TableVo;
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
import com.ruoyi.common.core.domain.entity.SysRoleRule;
import com.ruoyi.system.service.ISysRoleRuleService;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;

/**
 * 规则明细Controller
 * 
 * @author ruoyi
 * @date 2025-06-13
 */
@RestController
@RequestMapping("/rule")
public class SysRoleRuleController extends BaseController
{
    @Autowired
    private ISysRoleRuleService sysRoleRuleService;

    /**
     * 获取表名列表
     * @return
     */
    @GetMapping("/getTableNameList")
    public AjaxResult getTableNameList()
    {
        List<TableVo> tableNameList = sysRoleRuleService.getTableNameList();
        return AjaxResult.success(tableNameList);
    }

    /**
     * 根据表名获取字段详情列表
     * @return
     */
    @GetMapping("/getColumnList")
    public AjaxResult getColumnList(String tableName,String type){
        List<ColumnVo> columnList = sysRoleRuleService.getColumnList(tableName,type);
        return AjaxResult.success(columnList);
    }


    /**
     * 查询规则明细列表
     */
    @PreAuthorize("@ss.hasPermi('system:rule:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysRoleRule sysRoleRule)
    {
        startPage();
        List<SysRoleRule> list = sysRoleRuleService.selectSysRoleRuleList(sysRoleRule);
        return getDataTable(list);
    }

    /**
     * 导出规则明细列表
     */
    @PreAuthorize("@ss.hasPermi('system:rule:export')")
    @Log(title = "规则明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysRoleRule sysRoleRule)
    {
        List<SysRoleRule> list = sysRoleRuleService.selectSysRoleRuleList(sysRoleRule);
        ExcelUtil<SysRoleRule> util = new ExcelUtil<SysRoleRule>(SysRoleRule.class);
        util.exportExcel(response, list, "规则明细数据");
    }

    /**
     * 获取规则明细详细信息
     */
//    @PreAuthorize("@ss.hasPermi('system:rule:query')")
    @GetMapping(value = "/findByRuleId")
    @Anonymous
    public AjaxResult getInfo(SysRoleRule sysRoleRule)
    {
        return success(sysRoleRuleService.selectSysRoleRuleByRoleId(sysRoleRule));
    }

    /**
     * 根据角色id查询权限列表
     */
    @GetMapping("/{roleId}")
    @Anonymous
    public AjaxResult findByRoleId(@PathVariable("roleId") Long roleId){
        List<SysRoleRule> sysRoleRules = sysRoleRuleService.findByRoleId(roleId);
        return AjaxResult.success(sysRoleRules);
    }

    /**
     * 新增规则明细
     */
//    @PreAuthorize("@ss.hasPermi('system:rule:add')")
    @Log(title = "规则明细", businessType = BusinessType.INSERT)
    @PostMapping
    @Anonymous
    public AjaxResult add(@RequestBody List<SysRoleRule> sysRoleRuleList)
    {
        for (SysRoleRule sysRoleRule : sysRoleRuleList) {
            sysRoleRuleService.insertSysRoleRule(sysRoleRule);
        }
        return AjaxResult.success("添加成功");
    }

    /**
     * 修改规则明细
     */
    @PreAuthorize("@ss.hasPermi('system:rule:edit')")
    @Log(title = "规则明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody SysRoleRule sysRoleRule)
    {
        return toAjax(sysRoleRuleService.updateSysRoleRule(sysRoleRule));
    }

//    /**
//     * 批量修改规则明细
//     */
//    @PutMapping
//    public AjaxResult editBatch(@RequestBody List<SysRoleRule> sysRoleRuleList)
//    {
//        for (SysRoleRule sysRoleRule : sysRoleRuleList) {
//            sysRoleRuleService.updateSysRoleRule(sysRoleRule);
//        }
//        return AjaxResult.success("修改成功");
////        return toAjax(sysRoleRuleService.updateSysRoleRule(sysRoleRule));
//    }

    /**
     * 删除规则明细
     */
    @PreAuthorize("@ss.hasPermi('system:rule:remove')")
    @Log(title = "规则明细", businessType = BusinessType.DELETE)
	@DeleteMapping("/{roleIds}")
    public AjaxResult remove(@PathVariable Long[] roleIds)
    {
        return toAjax(sysRoleRuleService.deleteSysRoleRuleByRoleIds(roleIds));
    }
}
