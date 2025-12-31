package com.ruoyi.pricecontractson.controller;

import cn.hutool.poi.excel.ExcelReader;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.mapper.MaterialArchiveMapper;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandsonImport;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSonImport;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;
import com.ruoyi.pricegrossprotect.service.IPriceGrossprotectPercentMappingService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;


/**
 * 合同价格申请子Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@RestController
@RequestMapping("/pricecontract/son")
public class PriceContractApplicationSonController extends BaseController
{
    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    @Autowired
    private MaterialArchiveMapper materialArchiveMapper;

    @Autowired
    private IPriceControlRuleService priceControlRuleService;

    @Autowired
    private IPriceGrossprotectPercentMappingService priceGrossprotectPercentMappingService;



    /**
     * 查询合同价格申请子列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationSon priceContractApplicationSon)
    {
        startPage();
        List<PriceContractApplicationSon> list = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请子列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:export')")
    @Log(title = "合同价格申请子", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationSon priceContractApplicationSon)
    {
        List<PriceContractApplicationSon> list = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);
        ExcelUtil<PriceContractApplicationSon> util = new ExcelUtil<PriceContractApplicationSon>(PriceContractApplicationSon.class);
        util.exportExcel(response, list, "合同价格申请子数据");
    }

    /**
     * 获取合同价格申请子详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationSonService.selectPriceContractApplicationSonById(id));
    }

    /**
     * 新增合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:add')")
    @Log(title = "合同价格申请子", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationSon priceContractApplicationSon)
    {
        return toAjax(priceContractApplicationSonService.insertPriceContractApplicationSon(priceContractApplicationSon));
    }

    /**
     * 修改合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:edit')")
    @Log(title = "合同价格申请子", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationSon priceContractApplicationSon)
    {
        return toAjax(priceContractApplicationSonService.updatePriceContractApplicationSon(priceContractApplicationSon));
    }

    /**
     * 删除合同价格申请子
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:son:remove')")
    @Log(title = "合同价格申请子", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationSonService.deletePriceContractApplicationSonByIds(ids));
    }



    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, String channel) throws Exception
    {
        if(StringUtils.isBlank(channel)){
            throw new IllegalArgumentException("渠道类型不存在请核对!");
        }

        // 预设模板（保持原有展示格式）
        //线下分销
        String offlineDistributionModel = "[机制标识, 客户编码, 客户名称, 终端销售渠道, 物料编码, 物料名称, 产品规格, 产品性质, 数量, 申请单位供货价, 配赠类型, 配赠比例(%), 返利方式, 返货比例(%), 返现金额, 经销商毛保比例(%), 渠道商毛保比例(%), 年框货返比例(%), 申请终端销售价-日常, 申请终端销售机制-日常, 申请终端销售价-大促, 申请终端销售机制-大促, 执行开始时间, 执行结束时间, 备注]";

        //京东
        String jdModel = "[机制标识, 客户编码, 客户名称, 业务场景, 终端销售渠道, 物料编码, 物料名称, 产品规格, 产品性质, 数量, 原供货价, 申请单位供货价, 经销商毛保比例(%), 库存总量, 目标销售量, 申请终端销售价-日常, 申请终端销售机制-日常, 申请终端销售价-大促, 申请终端销售机制-大促, 执行开始时间, 执行结束时间, 备注]";
        //cska
        String cskaModel = "[机制标识, 客户编码, 客户名称, 终端销售渠道, 物料编码, 物料名称, 产品规格, 产品性质, 数量, 申请单位供货价, 配赠类型, 配赠比例(%), 返利方式, 返货比例(%), 申请终端销售政策, 经销商毛保比例(%), 渠道商毛保比例(%), 执行开始时间, 执行结束时间, 备注]";

        ExcelReader reader =  cn.hutool.poi.excel.ExcelUtil.getReader(file.getInputStream());
        // 读取Excel
        String exclehead = reader.readRow(0).toString();


        switch (channel){
            // 线下分销
            case "1":
                if(!exclehead.equals(offlineDistributionModel)){
                    //模版和系统预设模板不一致，提示错误
                    throw new IllegalArgumentException("上传模版和系统预设模板不一致,模板表头应为：" + offlineDistributionModel);
                }
                break;
            // 京东
            case "2":
                if(!exclehead.equals(jdModel)){
                    //模版和系统预设模板不一致，提示错误
                    throw new IllegalArgumentException("上传模版和系统预设模板不一致,模板表头应为：" + jdModel);
                }
                break;
            //CS/KA
            case "3":
                if(!exclehead.equals(cskaModel)){
                    //模版和系统预设模板不一致，提示错误
                    throw new IllegalArgumentException("上传模版和系统预设模板不一致,模板表头应为：" + cskaModel);
                }
                break;

            default:
                throw new IllegalArgumentException("渠道类型不存在请核对!");
        }

        ExcelUtil<PriceContractApplicationSonImport> utilMain = new ExcelUtil<>(PriceContractApplicationSonImport.class);
        ExcelUtil<PriceContractApplicationGrandsonImport> utilSon = new ExcelUtil<>(PriceContractApplicationGrandsonImport.class);
        // 从文件重新读取数据（每次从新的 InputStream 读取）
        List<PriceContractApplicationSonImport> list = utilMain.importExcel(file.getInputStream());
        List<PriceContractApplicationGrandsonImport> list2 = utilSon.importExcel(file.getInputStream());

        List<PriceContractApplicationSonImport> newList = new ArrayList<>();
        int list2Index = 0; // 指向 list2 的当前索引
        // 缓存以减少重复查询
        Map<String, PriceControlRule> ruleCache = new java.util.HashMap<>();
        Map<String, MaterialArchive> materialCache = new java.util.HashMap<>();

        // 收集所有异常物料信息
        List<String> errorMessages = new ArrayList<>();

        for (int i = 0; i < list.size(); ) {
            // 1. 获取当前分组的 key (优先使用机制标识，如果为空则使用原逻辑)
            String currentKey = buildKeyWithMechanismMark(list.get(i));
            int j = i + 1;
            // 2. 找到连续相同 key 的区间 [i, j)
            while (j < list.size() && Objects.equals(currentKey, buildKeyWithMechanismMark(list.get(j)))) {
                j++;
            }
            // 3. 该分组的大小
            int groupSize = j - i;
            // 4. 从 list2 中连续取 groupSize 个元素
            List<PriceContractApplicationGrandsonImport> grandsons = new ArrayList<>(groupSize);
            for (int k = 0; k < groupSize; k++) {
                if (list2Index >= list2.size()) break;
                PriceContractApplicationGrandsonImport grandson = list2.get(list2Index++);
                String productCode = grandson.getProductCode();
                if (StringUtils.isBlank(productCode)) {
                    errorMessages.add("第" + (list2Index) + "行商品编码为空，请检查导入文件");
                    continue; // 继续处理下一个商品而不是中断
                }

                // 使用缓存获取 PriceControlRule
                PriceControlRule rule = ruleCache.computeIfAbsent(productCode, code -> {
                    PriceControlRule temp = new PriceControlRule();
                    temp.setMaterialCode(code);
                    return priceControlRuleService.selectPriceControlRuleList(temp).stream().findFirst().orElse(null);
                });
                if (rule != null) {
                    grandson.setSecondHandPrice(rule.getPromotionPriceControl());
                    grandson.setPriceA(rule.getaPriceControl());
                } else {
                    // 收集错误信息而不是立即抛出异常
                    switch (channel){
                        // 线下分销
                        case "1":
                            errorMessages.add("商品:" + productCode + "不在物料档案库中，请联系陈敏茹维护");
                            break;
                        // 京东
                        case "2":
                            errorMessages.add("商品:" + productCode + "不在物料档案库中，请联系陈敏茹维护");
                            break;
                        //CS/KA
                        case "3":
                            errorMessages.add("商品:" + productCode + "不在物料档案库中，请联系白羽维护");
                            break;
                        default:
                            errorMessages.add("商品:" + productCode + "不在物料档案库中，请联系白羽维护");
                            break;
                    }
                }

                // 使用缓存获取 MaterialArchive
                MaterialArchive materialArchive = materialCache.computeIfAbsent(productCode, code ->
                        // materialArchiveService.selectAllByCode(code).stream().findFirst().orElse(null)

                        materialArchiveMapper.selectAllByCode(code).stream().findFirst().orElse(null)
                );

                if (materialArchive != null && materialArchive.getInventoryCost() != null && !StringUtils.isBlank(materialArchive.getInventoryCost().toString())) {
                    grandson.setProductName(materialArchive.getInventoryName());
                    grandson.setProductSpec(materialArchive.getInventorySpec());
                    grandson.setRetailPrice(materialArchive.getUnitPrice());
                } else {
                    errorMessages.add("商品:" + productCode + "未检索到物料成本,请联系赵永霞进行维护");
                }

                grandsons.add(grandson);
            }

            // 5. 将孙列表设置到分组的第一个父对象
            PriceContractApplicationSonImport base = list.get(i);
            base.setPriceContractApplicationGrandsons(grandsons);
            newList.add(base);
            // 6. 移动到下一组
            i = j;
        }

        // 如果有任何错误信息，一次性抛出所有错误
        if (!errorMessages.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errorMessages));
        }

        for (PriceContractApplicationSonImport priceContractApplicationSonImport : newList) {

            // 申请供货价置空
            priceContractApplicationSonImport.setAppliedSupplyPrice(null);

            // 配赠类型,incentiveType
            String incentiveType = priceContractApplicationSonImport.getIncentiveType();
            if ("4".equals(incentiveType)) {
                priceContractApplicationSonImport.setIncentiveRatio(BigDecimal.ZERO);
            }
            // 返利方式,rebateMethod
            String rebateMethod = priceContractApplicationSonImport.getRebateMethod() == null ? "" : priceContractApplicationSonImport.getRebateMethod();
            switch (rebateMethod) {
                case "1": // 返货
                    priceContractApplicationSonImport.setRebateCashAmount(BigDecimal.ZERO);
                    break;
                case "2": // 返现
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    break;
                case "3": // 返货返现
                    break;
                case "4": // 无
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    priceContractApplicationSonImport.setRebateCashAmount(BigDecimal.ZERO);
                    break;
                default:
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    priceContractApplicationSonImport.setRebateCashAmount(BigDecimal.ZERO);
                    break;
            }

            List<PriceContractApplicationGrandsonImport> priceContractApplicationGrandsons = priceContractApplicationSonImport.getPriceContractApplicationGrandsons();
            if (priceContractApplicationGrandsons == null) continue;
            for (PriceContractApplicationGrandsonImport grandson : priceContractApplicationGrandsons) {
                BigDecimal retail = grandson.getRetailPrice();
                // 零售价为空或为0时，折扣率设为0，避免除以零
                if (retail == null || retail.compareTo(BigDecimal.ZERO) == 0) {
                    grandson.setOriginalSupplyDiscount(BigDecimal.ZERO);
                    grandson.setAppliedSupplyDiscount(BigDecimal.ZERO);
                    continue;
                }
                BigDecimal original = grandson.getOriginalSupplyPrice();
                BigDecimal applied = grandson.getAppliedSupplyPrice();
                grandson.setOriginalSupplyDiscount(original == null ? BigDecimal.ZERO : original.divide(retail, 10, RoundingMode.HALF_UP));
                grandson.setAppliedSupplyDiscount(applied == null ? BigDecimal.ZERO : applied.divide(retail, 10, RoundingMode.HALF_UP));
            }
        }
        // 处理毛保比例
        List<String> grossProtectErrorMessages = new ArrayList<>(); // 专门用于收集毛保比例相关的错误
        // 处理毛保比例
        for (PriceContractApplicationSonImport priceContractApplicationSonImport : newList) {
            String customerName = priceContractApplicationSonImport.getCustomerName();

            switch (channel) {
                case "1": // 线下分销
                    // 渠道商毛保比例设为0
                    priceContractApplicationSonImport.setChannelPartnerGrossMarginGuarantee(BigDecimal.ZERO);
                    break;

                case "3": // CS/KA
                    // 根据客户名称查询毛保比例映射表
                    PriceGrossprotectPercentMapping mapping = priceGrossprotectPercentMappingService
                            .selectPriceGrossprotectPercentMappingByCustomerName(customerName);

                    if (mapping != null) {
                        // 设置渠道商毛保比例和经销商毛保比例
                        priceContractApplicationSonImport.setChannelPartnerGrossMarginGuarantee(mapping.getChannelGrossPercent());
                        priceContractApplicationSonImport.setDistributorGrossMarginGuarantee(mapping.getDealerGrossPercent());
                    } else {
                        // 毛保比例映射表中没有对应客户，收集到专门的错误列表
                        grossProtectErrorMessages.add(customerName);
                    }
                    break;

                case "2": // 京东，保持原有逻辑
                default:
                    break;
            }
        }

        // 处理毛保比例相关的错误 - 统一提示
        if (!grossProtectErrorMessages.isEmpty()) {
            String errorCustomers = String.join("、", grossProtectErrorMessages);
            errorMessages.add("客户：" + errorCustomers + " 未在毛保比例映射表中找到，请联系财务管理部白羽维护");
        }
        // 再次检查错误列表并抛出异常
        if (!errorMessages.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errorMessages));
        }
        return success(newList);
    }

    private String buildKeyWithMechanismMark(PriceContractApplicationSonImport item) {
        if (item == null) return null;

        // 优先使用机制标识进行分组
        String mechanismMark = item.getMechanismMark();
        if (mechanismMark != null && !mechanismMark.trim().isEmpty()) {
            return mechanismMark.trim();
        }
        // 如果机制标识为空，使用原来的逻辑
        String code = item.getCustomerCode();
        if (code != null && !code.trim().isEmpty()) return code.trim();
        String name = item.getCustomerName();
        return name == null ? "" : name.trim();
    }

}
