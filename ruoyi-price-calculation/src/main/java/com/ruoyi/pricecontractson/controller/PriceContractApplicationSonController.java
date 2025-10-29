package com.ruoyi.pricecontractson.controller;

import cn.hutool.poi.excel.ExcelReader;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.materialarchive.domain.MaterialArchive;
import com.ruoyi.materialarchive.service.IMaterialArchiveService;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandsonImport;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSonImport;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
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
    private IMaterialArchiveService materialArchiveService;

    @Autowired
    private IPriceControlRuleService priceControlRuleService;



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
        String offlineDistributionModel = "[客户编码, 客户名称, 终端销售渠道, 物料编码, 产品性质, 数量, 申请单位供货价, 返利方式, 返货比例(%), 返现金额, 经销商毛保比例(%), 渠道商毛保比例(%), 申请终端销售价-日常, 申请终端销售机制-日常, 申请终端销售价-大促, 申请终端销售机制-大促, 执行开始时间, 执行结束时间, 备注]";
        //京东
        String jdModel = "[客户编码, 客户名称, 业务场景, 终端销售渠道, 物料编码, 产品性质, 数量, 原供货价, 申请单位供货价, 经销商毛保比例(%), 库存总量, 目标销售量, 申请终端销售价-日常, 申请终端销售机制-日常, 申请终端销售价-大促, 申请终端销售机制-大促, 执行开始时间, 执行结束时间, 备注]";
        //cska
        String cskaModel = "[客户编码, 客户名称, 终端销售渠道, 物料编码, 产品性质, 数量, 申请单位供货价, 配赠类型, 配赠比例(%), 返利方式, 返货比例(%), 申请终端销售政策, 经销商毛保比例(%), 渠道商毛保比例(%), 执行开始时间, 执行结束时间, 备注]";

        ExcelReader  reader =  cn.hutool.poi.excel.ExcelUtil.getReader(file.getInputStream());
        // 读取Excel
        String exclehead = reader.readRow(0).toString();
        //System.err.println(exclehead);

        switch (channel){
            // 线上分销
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

        // 对list值进行遍历判断是否符合要求
        for (int i = 0; i < list.size(); i++) {
            PriceContractApplicationSonImport priceContractApplicationSonImport = list.get(i);

            //配赠类型,incentiveType
            String incentiveType = priceContractApplicationSonImport.getIncentiveType();
            // 当配赠类型为无时,配置比例置为
            if ("4".equals(incentiveType)) {
                priceContractApplicationSonImport.setIncentiveRatio(BigDecimal.ZERO);
            }


            //返利方式,rebateMethod
            String rebateMethod = priceContractApplicationSonImport.getRebateMethod();

            switch (rebateMethod) {
                case "1": // 返货
                    //返现金额重置为0
                    priceContractApplicationSonImport.setRebateCashAmount(BigDecimal.ZERO);
                    break;
                case "2": // 返现
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    // 返货比例重置为0
                    priceContractApplicationSonImport.setRebateCashAmount(BigDecimal.ZERO);
                    break;
                case "3": // 返货返现
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    break;
                case "4": // 无
                    priceContractApplicationSonImport.setRebateGoodsRatio(BigDecimal.ZERO);
                    break;
                default:
            }
        }










        List<PriceContractApplicationSonImport> newList = new ArrayList<>();
        int list2Index = 0; // 指向 list2 的当前索引
        for (int i = 0; i < list.size(); ) {
            // 1. 获取当前分组的 key
            String currentKey = buildKey(list.get(i));
            int j = i;
            // 2. 找到连续相同 key 的区间 [i, j)
            while (j < list.size()) {
                String nextKey = buildKey(list.get(j));
                if (!Objects.equals(currentKey, nextKey)) break;
                j++;
            }
            // 3. 该分组的大小
            int groupSize = j - i;
            // 4. 从 list2 中连续取 groupSize 个元素
            List<PriceContractApplicationGrandsonImport> grandsons = new ArrayList<>();
            for (int k = 0; k < groupSize && list2Index < list2.size(); k++) {
                PriceContractApplicationGrandsonImport grandson = list2.get(list2Index++);

                PriceControlRule priceControlRule = new PriceControlRule();
                priceControlRule.setMaterialCode(grandson.getProductCode());

                //  获取二手价、A价
                PriceControlRule rule = priceControlRuleService.selectPriceControlRuleList(priceControlRule).stream().findFirst().orElse(null);
                if (rule != null) {
                    // 设置二手价
                    grandson.setSecondHandPrice(rule.getPromotionPriceControl());
                    // 设置A价
                    grandson.setPriceA(rule.getaPriceControl());
                } else {
                    throw new IllegalArgumentException("商品:" + grandson.getProductCode() + "未检索到A价、二手价,请联系李姝璇进行维护");
                }

                //二手价 、 存货成本物料档案信息
                MaterialArchive materialArchive = materialArchiveService.selectAllByCode(grandson.getProductCode()).stream().findFirst().orElse(null);
                if ( materialArchive != null && materialArchive.getInventoryCost() != null && !StringUtils.isBlank(materialArchive.getInventoryCost().toString())) {
                    //设置物料名称
                    grandson.setProductName(materialArchive.getInventoryName());
                    //设置规格
                    grandson.setProductSpec(materialArchive.getInventorySpec());
                    // 设置零售价
                    grandson.setRetailPrice(materialArchive.getUnitPrice());
                } else {
                    throw new IllegalArgumentException("商品:" + grandson.getProductCode() + "未检索到物料成本,请联系赵永霞进行维护");
                }

                // 回填父对象的价格字段到孙对象
                // copyPriceFieldsToGrandson(grandson, list.get(i));
                grandsons.add(grandson);
            }

            // 5. 将孙列表设置到分组的第一个父对象
            PriceContractApplicationSonImport base = list.get(i);
            base.setPriceContractApplicationGrandsons(grandsons);
            newList.add(base);
            // 6. 移动到下一组
            i = j;
        }
        return success(newList);
    }



    private String buildKey(PriceContractApplicationSonImport item) {
        if (item == null) return null;
        String code = item.getCustomerCode();
        if (code != null && !code.trim().isEmpty()) return code.trim();
        String name = item.getCustomerName();
        return name == null ? "" : name.trim();
    }

    /**
     * 直接回填价格字段
     */
//    private void copyPriceFieldsToGrandson(
//            PriceContractApplicationGrandsonImport grandson,
//            PriceContractApplicationSonImport parent) {
//        if (grandson == null || parent == null) return;
//        // 回填需要的字段
//        grandson.setOriginalSupplyPrice(parent.getOriginalSupplyPrice());
//        grandson.setOriginalSupplyDiscount(parent.getOriginalSupplyDiscount());
//        grandson.setAppliedSupplyPrice(parent.getAppliedSupplyPrice());
//        grandson.setAppliedSupplyDiscount(parent.getAppliedSupplyDiscount());
//
//        // 其他需要回填的字段（如示例需求）
//        // grandson.setRebateMethod(parent.getRebateMethod());
//        // ... 其他字段
//    }


}
