package com.ruoyi.pricemechanismfillingmain.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismFillingMainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/system/pricemechanismfillingmain")
public class PriceMechanismFillingMainController extends BaseController {

    @Autowired
    private IPriceMechanismFillingMainService priceMechanismFillingMainService;

    /**
     * 查询价格机制填报主列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceMechanismFillingMain priceMechanismFillingMain) {
        startPage();
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        return getDataTable(list);
    }

    /**
     * 导出价格机制填报主列表
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:export')")
    @Log(title = "价格机制填报主", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceMechanismFillingMain priceMechanismFillingMain) {
        List<PriceMechanismFillingMain> list = priceMechanismFillingMainService.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        ExcelUtil<PriceMechanismFillingMain> util = new ExcelUtil<>(PriceMechanismFillingMain.class);
        util.exportExcel(response, list, "价格机制填报主数据");
    }

    /**
     * 获取价格机制填报主详细信息
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") String id) {
        return success(priceMechanismFillingMainService.selectPriceMechanismFillingMainById(id));
    }

    @GetMapping("/getId")
    public AjaxResult getId() {
        PriceMechanismFillingRequestDto priceMechanismFillingDto = new PriceMechanismFillingRequestDto();
        String id = UUID.randomUUID().toString().replace("-", "");
        priceMechanismFillingDto.setId(id);
        return AjaxResult.success(priceMechanismFillingDto);
    }


    /**
     * 新增价格机制填报
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:add')")
    @Log(title = "价格机制填报主", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) throws ParseException {
        Integer mechanismType = priceMechanismFillingRequestDto.getMechanismType();
        if (Objects.isNull(mechanismType)) {
            return AjaxResult.error("填报类型不能为空");
        }
        int i = priceMechanismFillingMainService.insertPriceMechanism(priceMechanismFillingRequestDto);
        if (i == -1) {
            return AjaxResult.error("ROI数据有误,请核对后进行测算");
        } else if (i == -2) {
            return AjaxResult.error("主品和秒杀品必须的品牌必须和上面填写的品牌一致");
        }
        return toAjax(i);
    }

    /**
     * 修改价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:edit')")
    @Log(title = "价格机制填报主", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceMechanismFillingMain priceMechanismFillingMain) {
        return toAjax(priceMechanismFillingMainService.updatePriceMechanismFillingMain(priceMechanismFillingMain));
    }

    /**
     * 删除价格机制填报主
     */
    @PreAuthorize("@ss.hasPermi('system:pricemechanismfillingmain:remove')")
    @Log(title = "价格机制填报主", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(priceMechanismFillingMainService.deletePriceMechanismFillingMainByIds(ids));
    }

    @GetMapping("/getDetailData")
    public AjaxResult getDetailData(String mechanismId) {
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainService.getDetailData(mechanismId);
        return AjaxResult.success(priceMechanismFillingMain);
    }


}
