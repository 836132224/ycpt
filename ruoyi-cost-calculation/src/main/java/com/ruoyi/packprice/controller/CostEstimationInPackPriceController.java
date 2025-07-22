package com.ruoyi.packprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.service.ICostEstimationInPackPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 内包材报价Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@RestController
@RequestMapping("/cost/inpackprice")
public class CostEstimationInPackPriceController extends BaseController
{
    @Autowired
    private ICostEstimationInPackPriceService costEstimationInPackPriceService;

    /**
     * 查询内包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        startPage();
        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        return getDataTable(list);
    }


    @PreAuthorize("@ss.hasPermi('cost:inpackprice:list')")
    @GetMapping("/listNoPage")
    public AjaxResult listNoPage(CostEstimationInPackPrice costEstimationInPackPrice)
    {
        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        // 根据def1对数据进行分组展示,如果def1字段为空的，则key为"无"
        Map<String, List<CostEstimationInPackPrice>> collect = list.stream()
                .collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getDef1())?"0":item.getDef1()));
        return success(collect);
    }



    /**
     * 导出内包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:export')")
    @Log(title = "内包材报价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationInPackPrice costEstimationInPackPrice)
    {
        List<CostEstimationInPackPrice> list = costEstimationInPackPriceService.selectCostEstimationInPackPriceList(costEstimationInPackPrice);
        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        util.exportExcel(response, list, "内包材报价数据");
    }

    /**
     * 获取内包材报价详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        costEstimationInPackPriceService.checkUserDataScope(id);
        return success(costEstimationInPackPriceService.selectCostEstimationInPackPriceById(id));
    }

    /**
     * 新增内包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:add')")
    @Log(title = "内包材报价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationInPackPrice costEstimationInPackPrice)
    {
        return toAjax(costEstimationInPackPriceService.insertCostEstimationInPackPrice(costEstimationInPackPrice));
    }


    /**
     * 批量新增内包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:add')")
    @Log(title = "内包材报价", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public AjaxResult batchAdd(@RequestBody List<CostEstimationInPackPrice> costEstimationInPackPriceList)
    {
        costEstimationInPackPriceService.deleteCostEstimationInPackOfdef2NotNull();
        return toAjax(costEstimationInPackPriceService.batchInsertCostEstimationInPackPrice(costEstimationInPackPriceList));
    }


    /**
     * 修改内包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:edit')")
    @Log(title = "内包材报价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationInPackPrice costEstimationInPackPrice)
    {
        return toAjax(costEstimationInPackPriceService.updateCostEstimationInPackPrice(costEstimationInPackPrice));
    }

    /**
     * 删除内包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:inpackprice:remove')")
    @Log(title = "内包材报价", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationInPackPriceService.deleteCostEstimationInPackPriceByIds(ids));
    }



    @Log(title = "内包材报价", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, String approvalDetailsId) throws Exception
    {
        // 获取最大值
        int i = costEstimationInPackPriceService.selectMaxDef1(approvalDetailsId);
        int maxDef1 = i+1;

        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        List<CostEstimationInPackPrice> costEstimationInPackPriceList = util.importExcel(file.getInputStream());
        costEstimationInPackPriceList.forEach(item -> {
            item.setApprovalDetailsId(Long.valueOf(approvalDetailsId));
            item.setDef1(String.valueOf(maxDef1));
            item.setDef2("1"); // 默认设置为0
        });
        // 删除所有def2不为"1"的数据
        //costEstimationInPackPriceService.deleteCostEstimationInPackOfdef2NotNull();
        costEstimationInPackPriceService.batchInsertCostEstimationInPackPrice(costEstimationInPackPriceList);

        return success("导入成功");
    }

    @Log(title = "内包材报价")
    @GetMapping("/getMaxdef1")
    public AjaxResult getMaxdef1(String approvalDetailsId) throws Exception
    {
        int i = costEstimationInPackPriceService.selectMaxDef1(approvalDetailsId);
        return success(i);
    }


    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        util.importTemplateExcel(response, "内包材报价数据");
    }


}
