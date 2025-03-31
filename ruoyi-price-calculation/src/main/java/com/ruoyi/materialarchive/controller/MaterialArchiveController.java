package com.ruoyi.materialarchive.controller;

import java.util.List;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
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
 * 物料档案Controller
 * 
 * @author ruoyi
 * @date 2025-03-31
 */
@RestController
@RequestMapping("/system/archive")
public class MaterialArchiveController extends BaseController
{
    @Autowired
    private IMaterialArchiveService materialArchiveService;

    /**
     * 查询物料档案列表
     */
    @PreAuthorize("@ss.hasPermi('system:archive:list')")
    @GetMapping("/list")
    public TableDataInfo list(MaterialArchive materialArchive)
    {
        startPage();
        List<MaterialArchive> list = materialArchiveService.selectMaterialArchiveList(materialArchive);
        return getDataTable(list);
    }

    /**
     * 导出物料档案列表
     */
    @PreAuthorize("@ss.hasPermi('system:archive:export')")
    @Log(title = "物料档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, MaterialArchive materialArchive)
    {
        List<MaterialArchive> list = materialArchiveService.selectMaterialArchiveList(materialArchive);
        ExcelUtil<MaterialArchive> util = new ExcelUtil<MaterialArchive>(MaterialArchive.class);
        util.exportExcel(response, list, "物料档案数据");
    }

    /**
     * 获取物料档案详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:archive:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(materialArchiveService.selectMaterialArchiveById(id));
    }

    /**
     * 新增物料档案
     */
    @PreAuthorize("@ss.hasPermi('system:archive:add')")
    @Log(title = "物料档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MaterialArchive materialArchive)
    {
        return toAjax(materialArchiveService.insertMaterialArchive(materialArchive));
    }

    /**
     * 修改物料档案
     */
    @PreAuthorize("@ss.hasPermi('system:archive:edit')")
    @Log(title = "物料档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MaterialArchive materialArchive)
    {
        return toAjax(materialArchiveService.updateMaterialArchive(materialArchive));
    }

    /**
     * 删除物料档案
     */
    @PreAuthorize("@ss.hasPermi('system:archive:remove')")
    @Log(title = "物料档案", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(materialArchiveService.deleteMaterialArchiveByIds(ids));
    }
}
