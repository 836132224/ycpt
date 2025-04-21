package com.ruoyi.pricemechanismfillingmain.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/activity")
@Slf4j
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
    @PreAuthorize("@ss.hasPermi('pricemechanismfillingmain:activity:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return AjaxResult.success(priceMechanismActivityService.selectPriceMechanismActivityById(id));
    }

    /**
     * 根据机制ID查询活动详情
     */
    @GetMapping("/selectActDetailByMechanismId")
    public AjaxResult selectActDetail(String mechanismId) {
        if(Objects.isNull(mechanismId)){
            return AjaxResult.error("机制ID不能为空");
        }
        List<PriceMechanismActivity> list = priceMechanismActivityService.selectActDetailByMechanismId(mechanismId);
        return AjaxResult.success(list);
    }

    /**
     * 根据活动id查询活动商品列表数据
     * @param actId
     * @return
     */
    @GetMapping("/selectMaterialByActId")
    public AjaxResult selectMaterialByActId(String actId, String promotionLevelName) {
        if(Objects.isNull(actId)){
            return AjaxResult.error("活动ID不能为空");
        }
        List<PriceMechanismActivityMaterial> materials = priceMechanismActivityService.selectMaterialByActId(actId,promotionLevelName);
        return AjaxResult.success(materials);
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


    @PostMapping("/findCalData")
    public AjaxResult findCalData(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) throws JsonProcessingException {
        AjaxResult list = priceMechanismActivityService.selectPriceMechanismActivity(priceMechanismFillingRequestDto);
        return list;
    }
}
