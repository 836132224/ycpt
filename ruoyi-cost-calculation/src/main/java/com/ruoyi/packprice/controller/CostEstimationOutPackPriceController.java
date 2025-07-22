package com.ruoyi.packprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.packprice.domain.CostEstimationInPackPrice;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.service.ICostEstimationOutPackPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 外包材报价Controller
 * 
 * @author 殷瑜泰
 * @date 2025-07-07
 */
@RestController
@RequestMapping("/cost/outpackprice")
public class CostEstimationOutPackPriceController extends BaseController
{
    @Autowired
    private ICostEstimationOutPackPriceService costEstimationOutPackPriceService;

    /**
     * 查询外包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:list')")
    @GetMapping("/list")
    public TableDataInfo list(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        startPage();
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        return getDataTable(list);
    }

    /**
     * 查询外包材报价列表(不分页)
     * @param costEstimationOutPackPrice
     * @return
     */

    @PreAuthorize("@ss.hasPermi('cost:outpackprice:list')")
    @GetMapping("/listNoPage")
    public AjaxResult listNoPage(CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        // 根据def1对数据进行分组展示,如果def1字段为空的，则key为"无"
        Map<String, List<CostEstimationOutPackPrice>> collect = list.stream()
                .collect(Collectors.groupingBy(item -> StringUtils.isBlank(item.getDef1())?"0":item.getDef1()));
        return success(collect);
    }


    /**
     * 导出外包材报价列表
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:export')")
    @Log(title = "外包材报价", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        List<CostEstimationOutPackPrice> list = costEstimationOutPackPriceService.selectCostEstimationOutPackPriceList(costEstimationOutPackPrice);
        ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<CostEstimationOutPackPrice>(CostEstimationOutPackPrice.class);
        util.exportExcel(response, list, "外包材报价数据");
    }

    /**
     * 获取外包材报价详细信息
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        costEstimationOutPackPriceService.checkUserDataScope(id);
        return success(costEstimationOutPackPriceService.selectCostEstimationOutPackPriceById(id));
    }

    /**
     * 新增外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:add')")
    @Log(title = "外包材报价", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return toAjax(costEstimationOutPackPriceService.insertCostEstimationOutPackPrice(costEstimationOutPackPrice));
    }


    @PreAuthorize("@ss.hasPermi('cost:outpackprice:add')")
    @Log(title = "外包材报价", businessType = BusinessType.INSERT)
    @PostMapping("/batch")
    public AjaxResult batchAdd(@RequestBody List<CostEstimationOutPackPrice> costEstimationOutPackPriceList)
    {
        costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceOfdef2NotNull();
        return toAjax(costEstimationOutPackPriceService.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList));
    }



    /**
     * 修改外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:edit')")
    @Log(title = "外包材报价", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody CostEstimationOutPackPrice costEstimationOutPackPrice)
    {
        return toAjax(costEstimationOutPackPriceService.updateCostEstimationOutPackPrice(costEstimationOutPackPrice));
    }

    /**
     * 删除外包材报价
     */
    @PreAuthorize("@ss.hasPermi('cost:outpackprice:remove')")
    @Log(title = "外包材报价", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceByIds(ids));
    }



    @Log(title = "外包材报价", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, String approvalDetailsId) throws Exception
    {
        // 获取最大值
        int i = costEstimationOutPackPriceService.selectMaxDef1(approvalDetailsId);
        int maxDef1 = i+1;
        ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<CostEstimationOutPackPrice>(CostEstimationOutPackPrice.class);
        List<CostEstimationOutPackPrice> costEstimationOutPackPriceList = util.importExcel(file.getInputStream());

        costEstimationOutPackPriceList.forEach(item -> {
            item.setApprovalDetailsId(Long.valueOf(approvalDetailsId));
            item.setDef1(String.valueOf(maxDef1));
            item.setDef2("1"); // 默认设置为1
        });

        //costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceOfdef2NotNull();
        costEstimationOutPackPriceService.batchInsertCostEstimationOutPackPrice(costEstimationOutPackPriceList);
        return success("导入成功");
    }

    @Log(title = "外包材报价")
    @GetMapping("/getMaxdef1")
    public AjaxResult getMaxdef1(String approvalDetailsId) throws Exception
    {
        int i = costEstimationOutPackPriceService.selectMaxDef1(approvalDetailsId);
        return success(i);
    }



    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<CostEstimationInPackPrice> util = new ExcelUtil<CostEstimationInPackPrice>(CostEstimationInPackPrice.class);
        util.importTemplateExcel(response, "外包材报价数据");
    }


}
