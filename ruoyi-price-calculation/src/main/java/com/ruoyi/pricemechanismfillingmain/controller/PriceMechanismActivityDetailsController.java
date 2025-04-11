package com.ruoyi.pricemechanismfillingmain.controller;

import java.util.List;
import java.util.Objects;
import javax.servlet.http.HttpServletResponse;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityDetails;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDetailsDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityDetailsService;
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
 * 机制活动详情表Controller
 * 
 * @author ruoyi
 * @date 2025-04-08
 */
@RestController
@RequestMapping("/system/details")
public class PriceMechanismActivityDetailsController extends BaseController
{
    @Autowired
    private IPriceMechanismActivityDetailsService priceMechanismActivityDetailsService;

    /**
     * 查询机制活动详情表列表
     */
//    @PreAuthorize("@ss.hasPermi('system:details:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        startPage();
        List<PriceMechanismActivityDetails> list = priceMechanismActivityDetailsService.selectPriceMechanismActivityDetailsList(priceMechanismActivityDetails);
        return getDataTable(list);
    }

    /**
     * 导出机制活动详情表列表
     */
//    @PreAuthorize("@ss.hasPermi('system:details:export')")
    @Log(title = "机制活动详情表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        List<PriceMechanismActivityDetails> list = priceMechanismActivityDetailsService.selectPriceMechanismActivityDetailsList(priceMechanismActivityDetails);
        ExcelUtil<PriceMechanismActivityDetails> util = new ExcelUtil<PriceMechanismActivityDetails>(PriceMechanismActivityDetails.class);
        util.exportExcel(response, list, "机制活动详情表数据");
    }

    /**
     * 获取机制活动详情表详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:details:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id)
    {
        return success(priceMechanismActivityDetailsService.selectPriceMechanismActivityDetailsById(id));
    }

    /**
     * 获取机制活动详情表详细信息
     */
    @GetMapping(value = "/getInfo/{activityId}")
    public AjaxResult getInfoByActivityId(@PathVariable("activityId") String activityId)
    {
        PriceMechanismActivityDetailsDto priceMechanismActivityDetailsDto = priceMechanismActivityDetailsService.selectByActivityId(activityId);
        return AjaxResult.success(priceMechanismActivityDetailsDto);
    }

    /**
     * 新增机制活动详情表
     */
//    @PreAuthorize("@ss.hasPermi('system:details:add')")
    @Log(title = "机制活动详情表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceMechanismActivityDetailsDto priceMechanismActivityDetails)
    {
        if(Objects.isNull(priceMechanismActivityDetails)){
            return AjaxResult.error("参数不能为空");
        }
        return AjaxResult.success(priceMechanismActivityDetailsService.insertActivityDetails(priceMechanismActivityDetails));
    }

    /**
     * 修改机制活动详情表
     */
    @PreAuthorize("@ss.hasPermi('system:details:edit')")
    @Log(title = "机制活动详情表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        return toAjax(priceMechanismActivityDetailsService.updatePriceMechanismActivityDetails(priceMechanismActivityDetails));
    }

    /**
     * 删除机制活动详情表
     */
    @PreAuthorize("@ss.hasPermi('system:details:remove')")
    @Log(title = "机制活动详情表", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids)
    {
        return toAjax(priceMechanismActivityDetailsService.deletePriceMechanismActivityDetailsByIds(ids));
    }
}
