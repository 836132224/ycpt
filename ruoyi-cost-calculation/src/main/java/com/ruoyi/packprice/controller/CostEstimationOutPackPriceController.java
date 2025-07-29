package com.ruoyi.packprice.controller;

import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.packprice.domain.CostEstimationOutPackPrice;
import com.ruoyi.packprice.service.ICostEstimationOutPackPriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.HashMap;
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
        // 针对collect中每组数据,根据包材编码相同的数据,获取每个包材编码中报价最高的值，然后进行求和，求和数据放在collect中存起来
        Map<String, BigDecimal> sumMap = collect.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                        .collect(Collectors.groupingBy(CostEstimationOutPackPrice::getMaterialCode))
                        .values().stream()
                        .map(listByCode -> listByCode.stream()
                                .map(CostEstimationOutPackPrice::getQuotePrice)
                                .max(BigDecimal::compareTo)
                                .orElse(BigDecimal.ZERO))
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
        ));

        //循环遍历collect, key和sumMap相等的数据，将sumMap中的值添加到collect值中每个list对象的def5字段中
        collect.forEach((key, valueList) -> {
            BigDecimal sum = sumMap.get(key);
            if (sum != null) {
                valueList.forEach(item -> item.setDef5(sum.toPlainString()));
            }
        });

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

        //验证提交的数据合法性
        for (CostEstimationOutPackPrice costEstimationOutPackPrice : costEstimationOutPackPriceList) {
            //包材编码
            String materialCode = costEstimationOutPackPrice.getMaterialCode();
            //包材名称
            String materialName = costEstimationOutPackPrice.getMaterialName();
            //规格
            String specs = costEstimationOutPackPrice.getSpecs();
            //计量单位
            String def3 = costEstimationOutPackPrice.getDef3();

            //起订量
            BigDecimal minMum = costEstimationOutPackPrice.getMinMum();
            //阶梯量起
            BigDecimal purchasePrice = costEstimationOutPackPrice.getPurchasePrice();
            //阶梯量止
            BigDecimal stepQuantity = costEstimationOutPackPrice.getStepQuantity();
            //报价
            BigDecimal quotePrice = costEstimationOutPackPrice.getQuotePrice();
            //报价背景
            String quotePriceBackground = costEstimationOutPackPrice.getQuotePriceBackground();
            //备注
            String remark = costEstimationOutPackPrice.getRemark();

            //每个字段增加校验,避免数据错误,如果为空则返回错误信息,数值增加校验必须为数值，且不能过大
            if (minMum.compareTo(BigDecimal.valueOf(9999999999999999L)) > 0) {
                return error("起订量不能大于9999999999999999");
            }
            if (purchasePrice.compareTo(BigDecimal.valueOf(9999999999999999L)) > 0) {
                return error("阶梯量起不能大于9999999999999999");
            }
            if (stepQuantity.compareTo(BigDecimal.valueOf(9999999999999999L)) > 0) {
                return error("阶梯量止不能大于9999999999999999");
            }
            if (quotePrice.compareTo(BigDecimal.valueOf(9999999999999999L)) > 0) {
                return error("报价不能大于9999999999999999");
            }

            if (minMum.compareTo(BigDecimal.ZERO) < 0) {
                return error("起订量必须为正数");
            }
            if (purchasePrice.compareTo(BigDecimal.ZERO) < 0) {
                return error("阶梯量起必须为正数");
            }
            if (stepQuantity.compareTo(BigDecimal.ZERO) < 0) {
                return error("阶梯量止必须为正数");
            }
            if (quotePrice.compareTo(BigDecimal.ZERO) < 0) {
                return error("报价必须为正数");
            }

//            if (minMum.compareTo(purchasePrice) > 0) {
//                return error("起订量必须小于阶梯量起");
//            }
//            if (purchasePrice.compareTo(stepQuantity) > 0) {
//                return error("阶梯量起必须小于阶梯量止");
//            }

            if (StringUtils.isBlank(materialCode)) {
                return error("包材编码不能为空");
            }
            if (StringUtils.isBlank(materialName)) {
                return error("包材名称不能为空");
            }
            if (StringUtils.isBlank(specs)) {
                return error("规格不能为空");
            }
            if (StringUtils.isBlank(def3)) {
                return error("计量单位不能为空");
            }
            if (minMum == null) {
                return error("起订量不能为空");
            }
            if (purchasePrice == null) {
                return error("阶梯量起不能为空");
            }
            if (stepQuantity == null) {
                return error("阶梯量止不能为空");
            }
            if (quotePrice == null) {
                return error("报价不能为空");
            }
            if (StringUtils.isBlank(quotePriceBackground)) {
                return error("报价背景不能为空");
            }
        }

        Map paramsMap  =  new HashMap<>();
        paramsMap.put("approvalDetailsId", costEstimationOutPackPriceList.get(0).getApprovalDetailsId());
        costEstimationOutPackPriceService.deleteCostEstimationOutPackPriceOfdef2NotNull(paramsMap);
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
        ExcelUtil<CostEstimationOutPackPrice> util = new ExcelUtil<CostEstimationOutPackPrice>(CostEstimationOutPackPrice.class);
        util.importTemplateExcel(response, "外包材报价数据");
    }


}
