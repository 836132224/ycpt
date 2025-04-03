package com.ruoyi.materialarchive.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.web.multipart.MultipartFile;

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

    @GetMapping("/nameList")
    public AjaxResult nameList(String inventoryCode)
    {
        List<MaterialArchive> list = materialArchiveService.selectAll(inventoryCode);
        return AjaxResult.success(list);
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
     * 根据品牌查询商品分类，前端选择物料下拉框时的数据
     * @param brandList
     * @return
     */
    @GetMapping("/findTypeByBrands")
    public AjaxResult findTypeByBrands(@RequestParam String brandList) {
        // 将逗号拼接的品牌字符串拆分成单个品牌
        String[] brands = brandList.split(",");

        Map<String, List<MaterialArchive>> map = new HashMap<>();
        for (String brand : brands) {
            try {
                List<MaterialArchive> list = materialArchiveService.findTypeByBrand(brand.trim());
                if (list != null) {
                    map.put(brand.trim(), list);
                } else {
                    logger.warn("No material archives found for brand: {}", brand.trim());
                }
            } catch (Exception e) {
                logger.error("Error fetching material archives for brand: {}", brand.trim(), e);
            }
        }
        return AjaxResult.success(map);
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

    /**
     * 导入物料档案数据
     */
    @Log(title = "物料档案", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasPermi('materialarchive:materialarchive:import')")
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<MaterialArchive> util = new ExcelUtil<MaterialArchive>(MaterialArchive.class);
        List<MaterialArchive> materialArchiveList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = materialArchiveService.importMaterialArchive(materialArchiveList, updateSupport, operName);
        return AjaxResult.success(message);
    }

    /**
     * 下载导入模板
     */
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<MaterialArchive> util = new ExcelUtil<MaterialArchive>(MaterialArchive.class);
        util.importTemplateExcel(response, "物料档案数据");
    }

    @GetMapping("/fromWdt")
    public AjaxResult fromWdt(String inventoryCode)
    {
        List<MaterialArchive> list = materialArchiveService.selectFromWdt(inventoryCode);
        return AjaxResult.success(list);
    }



}
