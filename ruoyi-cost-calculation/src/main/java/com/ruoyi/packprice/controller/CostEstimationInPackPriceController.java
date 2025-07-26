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
import java.math.BigDecimal;
import java.util.HashMap;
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
        // 针对collect中每组数据,根据包材编码相同的数据,获取每个包材编码中报价最高的值，然后进行求和，求和数据放在collect中存起来
        Map<String, BigDecimal> sumMap = collect.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream()
                        .collect(Collectors.groupingBy(CostEstimationInPackPrice::getMaterialCode))
                        .values().stream()
                        .map(listByCode -> listByCode.stream()
                                .map(CostEstimationInPackPrice::getQuotePrice)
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
        //验证提交的数据合法性
        for (CostEstimationInPackPrice costEstimationInPackPrice : costEstimationInPackPriceList) {
            //包材编码
            String materialCode = costEstimationInPackPrice.getMaterialCode();
            //包材名称
            String materialName = costEstimationInPackPrice.getMaterialName();
            //规格
            String specs = costEstimationInPackPrice.getSpecs();
            //计量单位
            String def3 = costEstimationInPackPrice.getDef3();

            //起订量
            BigDecimal minMum = costEstimationInPackPrice.getMinMum();
            //阶梯量起
            BigDecimal purchasePrice = costEstimationInPackPrice.getPurchasePrice();
            //阶梯量止
            BigDecimal stepQuantity = costEstimationInPackPrice.getStepQuantity();
            //报价
            BigDecimal quotePrice = costEstimationInPackPrice.getQuotePrice();
            //报价背景
            String quotePriceBackground = costEstimationInPackPrice.getQuotePriceBackground();
            //备注
            String remark = costEstimationInPackPrice.getRemark();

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
        paramsMap.put("approvalDetailsId", costEstimationInPackPriceList.get(0).getApprovalDetailsId());
        costEstimationInPackPriceService.deleteCostEstimationInPackOfdef2NotNull(paramsMap);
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
