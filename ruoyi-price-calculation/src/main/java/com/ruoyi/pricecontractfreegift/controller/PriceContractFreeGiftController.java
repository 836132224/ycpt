package com.ruoyi.pricecontractfreegift.controller;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import com.ruoyi.pricecontractfreegift.service.IPriceContractFreeGiftService;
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
 * 赠品价值清单Controller
 *
 * @author ruoyi
 * @date 2025-10-16
 */
@RestController
@RequestMapping("/system/gift")
public class PriceContractFreeGiftController extends BaseController
{
    @Autowired
    private IPriceContractFreeGiftService priceContractFreeGiftService;

    /**
     * 查询赠品价值清单列表
     */
    @PreAuthorize("@ss.hasPermi('system:gift:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractFreeGift priceContractFreeGift)
    {
        startPage();
        List<PriceContractFreeGift> list = priceContractFreeGiftService.selectPriceContractFreeGiftList(priceContractFreeGift);
        return getDataTable(list);
    }

    /**
     * 导出赠品价值清单列表
     */
    @PreAuthorize("@ss.hasPermi('system:gift:export')")
    @Log(title = "赠品价值清单", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractFreeGift priceContractFreeGift)
    {
        List<PriceContractFreeGift> list = priceContractFreeGiftService.selectPriceContractFreeGiftList(priceContractFreeGift);
        ExcelUtil<PriceContractFreeGift> util = new ExcelUtil<PriceContractFreeGift>(PriceContractFreeGift.class);
        util.exportExcel(response, list, "赠品价值清单数据");
    }

    /**
     * 获取赠品价值清单详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:gift:query')")
    @GetMapping(value = "/{id}" )
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractFreeGiftService.selectPriceContractFreeGiftById(id));
    }

    /**
     * 新增赠品价值清单
     */
    @PreAuthorize("@ss.hasPermi('system:gift:add')")
    @Log(title = "赠品价值清单", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractFreeGift priceContractFreeGift)
    {
        return toAjax(priceContractFreeGiftService.insertPriceContractFreeGift(priceContractFreeGift));
    }

    /**
     * 修改赠品价值清单
     */
    @PreAuthorize("@ss.hasPermi('system:gift:edit')")
    @Log(title = "赠品价值清单", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractFreeGift priceContractFreeGift)
    {
        return toAjax(priceContractFreeGiftService.updatePriceContractFreeGift(priceContractFreeGift));
    }

    /**
     * 删除赠品价值清单
     */
    @PreAuthorize("@ss.hasPermi('system:gift:remove')")
    @Log(title = "赠品价值清单", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractFreeGiftService.deletePriceContractFreeGiftByIds(ids));
    }

    /**
     * 下载导入赠品价值清单模板
     */
//    @PreAuthorize("@ss.hasPermi('system:gift:import')")
//    @Log(title = "赠品价值清单", businessType = BusinessType.EXPORT)
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<PriceContractFreeGift> util = new ExcelUtil<>(PriceContractFreeGift.class);
        util.importTemplateExcel(response, "赠品价值清单模板");
    }

    /**
     * 导入赠品价值清单数据
     */
    @PreAuthorize("@ss.hasPermi('system:gift:import')")
    @Log(title = "赠品价值清单", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<PriceContractFreeGift> util = new ExcelUtil<>(PriceContractFreeGift.class);
        List<PriceContractFreeGift> giftList = util.importExcel(file.getInputStream());
        String operName = getUsername();
        String message = priceContractFreeGiftService.importPriceContractFreeGift(giftList, updateSupport, operName);
        return AjaxResult.success(message);
    }
}
