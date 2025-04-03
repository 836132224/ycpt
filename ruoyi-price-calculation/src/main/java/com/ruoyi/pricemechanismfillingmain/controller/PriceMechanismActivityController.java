package com.ruoyi.pricemechanismfillingmain.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class PriceMechanismActivityController extends BaseController {

    @Autowired
    private IPriceMechanismActivityService priceMechanismActivityService;

    /**
     * 查询机制活动列表
     */
    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismActivity priceMechanismActivity) {
        startPage();
        List<PriceMechanismActivity> list = priceMechanismActivityService.selectPriceMechanismActivityList(priceMechanismActivity);
        return getDataTable(list);
    }

    /**
     * 获取机制活动详细信息
     */
//    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return AjaxResult.success(priceMechanismActivityService.selectPriceMechanismActivityById(id));
    }

    /**
     * 根据机制id查询相关计算数据
     * @param mechanismId
     * @return
     */
    @GetMapping(value = "/getInfoByMechanismId/{mechanismId}/{type}")
    public AjaxResult getInfoByMechanismId(@PathVariable("mechanismId") String mechanismId,
                                           @PathVariable("type") String type) {
        AjaxResult list = priceMechanismActivityService.selectPriceMechanismActivityByMechanismId(mechanismId,type);
        return list;
    }

    /**
     * 新增机制活动
     */
    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:add')")
    @Log(title = "机制活动", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceMechanismActivity priceMechanismActivity) {
        return toAjax(priceMechanismActivityService.insertPriceMechanismActivity(priceMechanismActivity));
    }

    /**
     * 修改机制活动
     */
    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:edit')")
    @Log(title = "机制活动", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismActivity priceMechanismActivity) {
        return toAjax(priceMechanismActivityService.updatePriceMechanismActivity(priceMechanismActivity));
    }

    /**
     * 删除机制活动
     */
    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:remove')")
    @Log(title = "机制活动", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable String[] ids) {
        return toAjax(priceMechanismActivityService.deletePriceMechanismActivityByIds(ids));
    }
}
