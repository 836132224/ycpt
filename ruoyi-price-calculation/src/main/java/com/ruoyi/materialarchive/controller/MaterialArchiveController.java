package com.ruoyi.materialarchive.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.feishu.domain.messageEntity.TextMessage;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.materialarchive.service.impl.MaterialArchiveService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.task.service.impl.TaskServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    @Autowired
    private TaskServiceImpl taskServiceImpl;

    @Autowired
    private ISysRoleService sysRoleService;

    @Autowired
    private  MaterialArchiveService materialArchiveServiceFeishu;



    private static final String APP_ID = "cli_a63bcf29c2f0100c";
    private static final String APP_SECRET = "WlzYQT7KaEeEcqQScNeILcF3bDLV0TOp";

    // 表格的 Token (对应 URL 中的 base_xxxx)
    private static final String APP_TOKEN = "BtRssXvRTh7fpwtdEcOcVTe5nre";
    // 数据表的 ID
    private static final String TABLE_ID = "79efb8";




    /**
     * 查询物料档案列表
     */
    @PreAuthorize("@ss.hasPermi('system:archive:list')")
    @GetMapping("/list")
    public TableDataInfo list(MaterialArchive materialArchive)
    {
//        Long userId = SecurityUtils.getUserId();
//        if (userId != 18818 && userId != 19648 && userId != 1){
//            TableDataInfo tableDataInfo = new TableDataInfo();
//            tableDataInfo.setCode(HttpStatus.ERROR);
//            tableDataInfo.setMsg("您没有权限访问该接口");
//            return tableDataInfo;
//        }
        startPage();
        List<MaterialArchive> list = materialArchiveService.selectMaterialArchiveList(materialArchive);
        return getDataTable(list);
    }

    @GetMapping("/nameList")
    public AjaxResult nameList(String inventoryCode)
    {
        List<MaterialArchive> list = materialArchiveService.selectAll(inventoryCode);
        for (MaterialArchive materialArchive : list) {
           materialArchive.setInventoryCost(null);
        }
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
    public AjaxResult findTypeByBrands(String brandList) {
        if(Objects.isNull(brandList)){
            MaterialArchive materialArchive = new MaterialArchive();
            List<MaterialArchive> materialArchives = materialArchiveService.selectMaterialArchiveList(materialArchive);
            return AjaxResult.success(materialArchives);
        }
        // 将逗号拼接的品牌字符串拆分成单个品牌
        String[] brands = brandList.split(",");
        List<MaterialArchive> materialArchiveList = new ArrayList<>();
        for (String brand : brands) {
            List<MaterialArchive> list = materialArchiveService.findTypeByBrand(brand.trim());
            materialArchiveList.addAll(list);
        }
        return AjaxResult.success(materialArchiveList);
    }

    @GetMapping("/findNewTypeByBrands")
    @Anonymous
    public AjaxResult findNewTypeByBrands(String brandList) {
        if(Objects.isNull(brandList)){
            MaterialArchive materialArchive = new MaterialArchive();
            List<MaterialArchive> materialArchives = materialArchiveService.selectNewMaterialArchiveList(materialArchive);
            return AjaxResult.success(materialArchives);
        }
        // 将逗号拼接的品牌字符串拆分成单个品牌
        String[] brands = brandList.split(",");
        List<MaterialArchive> materialArchiveList = new ArrayList<>();
        for (String brand : brands) {
            List<MaterialArchive> list = materialArchiveService.findTypeByBrand(brand.trim());
            materialArchiveList.addAll(list);
        }
        return AjaxResult.success(materialArchiveList);
    }


    @GetMapping("/findNewType")
    public AjaxResult findNewType(String brandList) {
        if(Objects.isNull(brandList)){
            MaterialArchive materialArchive = new MaterialArchive();
            List<MaterialArchive> materialArchives = materialArchiveService.selectMaterialArchiveList(materialArchive);
            return AjaxResult.success(materialArchives);
        }
        // 将逗号拼接的品牌字符串拆分成单个品牌
        String[] brands = brandList.split(",");
        List<MaterialArchive> materialArchiveList = new ArrayList<>();
        for (String brand : brands) {
            List<MaterialArchive> list = materialArchiveService.findTypeByBrand(brand.trim());
            materialArchiveList.addAll(list);
        }
        return AjaxResult.success(materialArchiveList);
    }



    /**
     * 新增物料档案并进行飞书消息推送
     */
    @PreAuthorize("@ss.hasPermi('system:archive:add')")
    @Log(title = "物料档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody MaterialArchive materialArchive)
    {
        // 1. 核心业务：写入数据库
        int result = materialArchiveService.insertMaterialArchive(materialArchive);

        if (result > 0) {
            // 2. 扩展业务：飞书同步 (不会阻塞或报错影响返回值)
            String nickName = SecurityUtils.getLoginUser().getUser().getNickName();

            materialArchiveServiceFeishu.processNewMaterialSync(
                    materialArchive,
                    nickName,
                    materialArchiveService // 传入 Service 以便内部发送消息
            );

            // 3. 关联业务：触发后台任务
            taskServiceImpl.importPriceGrossMarginRule();
            taskServiceImpl.importPriceControlRule();

            return toAjax(result);
        } else {
            return AjaxResult.error("新增失败，请联系技术人员进行排查");
        }



    }

    /**
     * 修改物料档案
     */
    @PreAuthorize("@ss.hasPermi('system:archive:edit')")
    @Log(title = "物料档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody MaterialArchive materialArchive)
    {
        int resultNum = materialArchiveService.updateMaterialArchive(materialArchive);

        //同步数据到毛利率规则维护表
        taskServiceImpl.importPriceGrossMarginRule();
        //同步数据到二手价规则维护表
        taskServiceImpl.importPriceControlRule();
        return toAjax(resultNum);
    }

    /**
     * 删除物料档案
     */
    @PreAuthorize("@ss.hasPermi('system:archive:remove')")
    @Log(title = "物料档案", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        int result = materialArchiveService.updateDelFlag(ids);
        return AjaxResult.success(result);
//        return toAjax(materialArchiveService.deleteMaterialArchiveByIds(ids));
    }


    /**
     * 导入物料档案数据
     */
//    @Log(title = "物料档案", businessType = BusinessType.IMPORT)
//    @PreAuthorize("@ss.hasPermi('materialarchive:materialarchive:import')")
//    @PostMapping("/importData")
//    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
//    {
//        ExcelUtil<MaterialArchive> util = new ExcelUtil<MaterialArchive>(MaterialArchive.class);
//        List<MaterialArchive> materialArchiveList = util.importExcel(file.getInputStream());
//        String operName = getUsername();
//        String message = materialArchiveService.importMaterialArchive(materialArchiveList, updateSupport, operName);
//        return AjaxResult.success(message);
//    }


    @Log(title = "物料档案", businessType = BusinessType.IMPORT)
    @PreAuthorize("@ss.hasAnyPermi('materialarchive:materialarchive:import,materialarchive:materialarchive:importEbAnaly')")
    @PostMapping("/importData")
    public AjaxResult newimportData(MultipartFile file, boolean updateSupport) throws Exception {
        ExcelUtil<MaterialArchive> util = new ExcelUtil<MaterialArchive>(MaterialArchive.class);
        List<MaterialArchive> materialArchiveList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = materialArchiveService.importNewMaterialArchive(materialArchiveList, updateSupport, operName);
        return AjaxResult.success(message);
    }



    /**
     * 下载导入模板
     */
    @PreAuthorize("@ss.hasPermi('materialarchive:materialarchive:download')")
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

    @PostMapping("/sendText")
    public AjaxResult sendText(@RequestParam String userId, @RequestParam String content) {
        TextMessage message = new TextMessage(userId, content);
        return materialArchiveService.sendMessage(message);
    }


}
