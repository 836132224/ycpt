package com.ruoyi.pricecontract.controller;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.pricecontractfreegift.domain.PriceContractFreeGift;
import com.ruoyi.pricecontractfreegift.service.IPriceContractFreeGiftService;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractgrandson.service.IPriceContractApplicationGrandsonService;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import com.ruoyi.pricecontrolrule.domain.PriceControlRule;
import com.ruoyi.pricecontrolrule.service.IPriceControlRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 合同价格申请主表Controller
 * 
 * @author 殷瑜泰
 * @date 2025-10-15
 */
@RestController
@RequestMapping("/pricecontract/main")
public class PriceContractApplicationMainController extends BaseController
{
    @Autowired
    private IPriceContractApplicationMainService priceContractApplicationMainService;

    @Autowired
    private IPriceContractApplicationMainFileService priceContractApplicationMainFileService;

    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    @Autowired
    private IPriceContractApplicationGrandsonService priceContractApplicationGrandsonService;

    @Autowired
    private IPriceControlRuleService priceControlRuleService;

    @Autowired
    private IPriceContractFreeGiftService priceContractFreeGiftService;








    /**
     * 查询合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain)
    {
        startPage();
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        for (PriceContractApplicationMain main : list) {
            // 填充附件信息
            PriceContractApplicationMainFile priceContractApplicationMainFile = new PriceContractApplicationMainFile();
            priceContractApplicationMainFile.setContractApplicationMainId(main.getId());
            main.setPriceContractApplicationMainFiles(priceContractApplicationMainFileService.selectPriceContractApplicationMainFileList(priceContractApplicationMainFile));

            // 查询子表数据
            PriceContractApplicationSon priceContractApplicationSon = new PriceContractApplicationSon();
            priceContractApplicationSon.setContractApplicationMainId(main.getId());
            List<PriceContractApplicationSon> priceContractApplicationSons = priceContractApplicationSonService.selectPriceContractApplicationSonList(priceContractApplicationSon);

            // 填充子表的商品明细信息
            for (PriceContractApplicationSon son : priceContractApplicationSons) {
                // 查询主商品明细
                PriceContractApplicationGrandson priceContractApplicationGrandson = new PriceContractApplicationGrandson();
                priceContractApplicationGrandson.setSonId(son.getId());
                priceContractApplicationGrandson.setParentId(0L);
                List<PriceContractApplicationGrandson> grandsons = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);

                // 填充每个主商品的赠品/货返品信息
                for (PriceContractApplicationGrandson grandson : grandsons) {
                    PriceContractApplicationGrandson giftQuery = new PriceContractApplicationGrandson();
                    giftQuery.setParentId(grandson.getId());
                    List<PriceContractApplicationGrandson> gifts = priceContractApplicationGrandsonService.selectPriceContractApplicationGrandsonList(giftQuery);
                    grandson.setPriceContractApplicationGrandsons(gifts);
                }

                son.setPriceContractApplicationGrandsons(grandsons);
            }
            main.setPriceContractApplicationSons(priceContractApplicationSons);
        }
        return getDataTable(list);
    }

    /**
     * 导出合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:export')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, PriceContractApplicationMain priceContractApplicationMain)
    {
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        ExcelUtil<PriceContractApplicationMain> util = new ExcelUtil<PriceContractApplicationMain>(PriceContractApplicationMain.class);
        util.exportExcel(response, list, "合同价格申请主表数据");
    }

    /**
     * 获取合同价格申请主表详细信息
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id)
    {
        return success(priceContractApplicationMainService.selectPriceContractApplicationMainById(id));
    }

    /**
     * 新增合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:add')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        return toAjax(priceContractApplicationMainService.insertPriceContractApplicationMain(priceContractApplicationMain));
    }


    // @PreAuthorize("@ss.hasPermi('pricecontract:main:add')")
    @Log(title = "合同价格数据提交", businessType = BusinessType.INSERT)
    @PostMapping("/detail")
    public AjaxResult addDetails(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        // 主表ID生成
        long applicationMainId = IdUtil.getSnowflakeNextId();

        // 上传附件列表
        List<PriceContractApplicationMainFile> mainFiles = priceContractApplicationMain.getPriceContractApplicationMainFiles();
        if (mainFiles != null && !mainFiles.isEmpty()) {
            for (PriceContractApplicationMainFile file : mainFiles) {
                file.setContractApplicationMainId(applicationMainId);
                priceContractApplicationMainFileService.insertPriceContractApplicationMainFile(file);
            }
        }

        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {
                long sonId = IdUtil.getSnowflakeNextId();
                son.setId(sonId);
                son.setContractApplicationMainId(applicationMainId);


                // 商品明细列表
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                if (grandsons != null && !grandsons.isEmpty()) {
                    for (PriceContractApplicationGrandson grandson : grandsons) {
                        long grandsonId = IdUtil.getSnowflakeNextId();
                        grandson.setId(grandsonId);
                        grandson.setSonId(sonId);
                        grandson.setMainId(applicationMainId);
                        priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(grandson);

                        // 商品明细赠品/货返品
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            for (PriceContractApplicationGrandson gift : gifts) {
                                long giftId = IdUtil.getSnowflakeNextId();
                                gift.setId(giftId);
                                gift.setSonId(sonId);
                                gift.setMainId(applicationMainId);
                                gift.setParentId(grandsonId);
                                priceContractApplicationGrandsonService.insertPriceContractApplicationGrandson(gift);
                            }
                        }
                    }
                }

                // 机制列表插入操作
                priceContractApplicationSonService.insertPriceContractApplicationSon(son);
            }
        }

        priceContractApplicationMain.setId(applicationMainId);
        //执行主表数据插入操作
        priceContractApplicationMainService.insertPriceContractApplicationMain(priceContractApplicationMain);

        //更新A价评估结果
        // priceContractApplicationSonService.selectPriceContractApplicationSonList();
        /// priceContractApplicationSonService(applicationMainId);
        //更新二手价评估结果
        //更新毛利率评估结果

        return  AjaxResult.success(String.valueOf(applicationMainId));

    }


    @Log(title = "合同价格数据提交", businessType = BusinessType.INSERT)
    @PostMapping("/calculate")
    public AjaxResult calculateDetails(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {

        // 获取主表 渠道
        String mainChannel = priceContractApplicationMain.getChannel();

        // 获取主表 终端销售区域
        String mainTerminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();






        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            //循环机制列表
            for (PriceContractApplicationSon son : sons) {
                //所有商品明细列表
                List<PriceContractApplicationGrandson> allMaterials =   new ArrayList<PriceContractApplicationGrandson>();
                // 外层商品列表
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                allMaterials.addAll(grandsons);

                if (grandsons != null && !grandsons.isEmpty()) {
                    for (PriceContractApplicationGrandson grandson : grandsons) {
                        // 内层商品列表
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if(gifts != null && !gifts.isEmpty())
                            allMaterials.addAll(gifts);
                        }
                }

                //循环所有商品明细列表，获取A价和二手价及产品统一标准名称
                for (PriceContractApplicationGrandson material : allMaterials) {
                    //获取物料的A价,和二手价
                    PriceControlRule priceControlRule = new PriceControlRule();
                    priceControlRule.setMaterialCode(material.getProductCode());
                    PriceControlRule priceControlRules = priceControlRuleService.selectPriceControlRuleList(priceControlRule).stream().findFirst().orElse(null);
                    material.setPriceA(priceControlRules != null ? priceControlRules.getaPriceControl() : BigDecimal.ZERO);
                    material.setSecondHandPrice(priceControlRules != null ? priceControlRules.getPromotionPriceControl() : BigDecimal.ZERO);

                    //获取物料的"产品统一标准名称"
                    String materialNameTy = priceControlRules.getMaterialNameTy() == null ? "" : priceControlRules.getMaterialNameTy();
                    material.setMaterialNameTy(materialNameTy);

                    BigDecimal minNumberTmp = priceControlRules.getMinNumber();
                    //最小生产单位
                    BigDecimal minNumber = (minNumberTmp == null || minNumberTmp.compareTo(BigDecimal.ZERO) == 0) ? BigDecimal.ONE : minNumberTmp;
                    material.setMinNumber(minNumber);
                }

                // 主品明细清单 1.主品
                List<PriceContractApplicationGrandson> mainMaterials = allMaterials.stream().filter(item -> "1".equals(item.getProductNature())).collect(Collectors.toList());
                // 赠品明细清单 2.赠品
                List<PriceContractApplicationGrandson> giftMaterials = allMaterials.stream().filter(item -> "2".equals(item.getProductNature())).collect(Collectors.toList());
                // 货返品明细清单 3.货返品
                List<PriceContractApplicationGrandson> returnOfgoodsMaterials = allMaterials.stream().filter(item -> "3".equals(item.getProductNature())).collect(Collectors.toList());

                //主品列表中找到零售单价(retailPrice)最高的物料
                PriceContractApplicationGrandson maxPriceMaterial = mainMaterials.stream()
                        .filter(Objects::nonNull)
                        .max(Comparator.comparing(
                                PriceContractApplicationGrandson::getRetailPrice,
                                Comparator.nullsFirst(BigDecimal::compareTo)
                        ))
                        .orElse(null);

                // ①非同品赠品二手价
                // 赠品物料中非当前类型物料(mainMaterialNum)的二手价总和
                BigDecimal giftSecondHandPrice = BigDecimal.ZERO;
                for (PriceContractApplicationGrandson giftMaterial : giftMaterials) {
                    if (!maxPriceMaterial.getDef10().equals(giftMaterial.getDef10())) {
                        giftSecondHandPrice = giftSecondHandPrice.add(giftMaterial.getSecondHandPrice());
                    }
                }

                // ②同品数量小计
                BigDecimal sameProductNum = BigDecimal.ZERO;
                for (PriceContractApplicationGrandson mainMaterial : mainMaterials) {
                    if (maxPriceMaterial.getDef10().equals(mainMaterial.getDef10())) {
                        sameProductNum = sameProductNum.add(mainMaterial.getQuantity());
                    }
                }





                //所有商品零售价求和
                BigDecimal retailPriceSum = allMaterials.stream().map(item -> item.getRetailPrice()).reduce(BigDecimal.ZERO, BigDecimal::add);
                //所有商品A价求和
                BigDecimal priceASum = allMaterials.stream().map(item -> item.getPriceA()).reduce(BigDecimal.ZERO, BigDecimal::add);
                //所有商品二手价求和
                BigDecimal SecondHandPriceSum = allMaterials.stream().map(item -> item.getSecondHandPrice()).reduce(BigDecimal.ZERO, BigDecimal::add);
                //主品数量求和
                BigDecimal mainMaterialNum = mainMaterials.stream().map(item -> item.getQuantity()).reduce(BigDecimal.ZERO, BigDecimal::add);

                //所有(商品数量*规格系数)求和
                BigDecimal totalSpecCoefficientJdNum = allMaterials.stream().map(item -> item.getQuantity().multiply(item.getMinNumber())).reduce(BigDecimal.ZERO, BigDecimal::add);

                //同品(商品数量*规格系数)求和
                BigDecimal sameProductSpecCoefficientJdNum = mainMaterials.stream().filter(item -> maxPriceMaterial.getDef10().equals(item.getDef10())).map(item -> item.getQuantity().multiply(item.getMinNumber())).reduce(BigDecimal.ZERO, BigDecimal::add);




                //原供货价 originalSupplyPrice
                BigDecimal originalSupplyPrice = son.getOriginalSupplyPrice();

                //申请单位供货价 appliedSupplyPrice
                BigDecimal appliedSupplyPrice = son.getAppliedSupplyPrice();

                // 配赠比例 incentiveRatio
                BigDecimal incentiveRatio = son.getIncentiveRatio();

                // 返货比例 rebateGoodsRatio
                BigDecimal rebateGoodsRatio = son.getRebateGoodsRatio();

                //返现金额  rebateCashAmount
                BigDecimal rebateCashAmount = son.getRebateCashAmount();




                // 货返品 数量计算 （申请单位供货价*数量（主品数量）*返货比例）/赠品价值
                BigDecimal returnOfgoodsPrice = BigDecimal.ZERO;
                 for (PriceContractApplicationGrandson returnOfgoodsMaterial : returnOfgoodsMaterials) {
                     String productCode = returnOfgoodsMaterial.getProductCode();
                     PriceContractFreeGift priceContractFreeGift = new PriceContractFreeGift();
                     //货品编码
                     priceContractFreeGift.setProductBarcode(productCode);
                     //客户编码
                     priceContractFreeGift.setCustomerCode(son.getCustomerCode());

                     //获取赠品价值清单数据
                     PriceContractFreeGift priceContractFreeGifts = priceContractFreeGiftService.selectPriceContractFreeGiftList(priceContractFreeGift).stream().findFirst().orElse(null);
                     if(priceContractFreeGifts == null || returnOfgoodsMaterials.isEmpty()) {
                         throw new RuntimeException("货品编码为："+ productCode +"的货品未检索到赠品价值,请联系赵永霞维护!");
                     } else {
                         //赠品价值清单求和
                         returnOfgoodsPrice.add(priceContractFreeGifts.getPrice());
                         BigDecimal returnOfgoodsNum = BigDecimal.ZERO;
                         //货返品数量计算 （申请单位供货价*主品数量求和*返货比例）/赠品价值
                         returnOfgoodsNum = (appliedSupplyPrice.multiply(mainMaterialNum).multiply(rebateGoodsRatio)).divide(returnOfgoodsPrice, 2, RoundingMode.HALF_UP);
                         //设置货返品数量
                         returnOfgoodsMaterial.setQuantity(returnOfgoodsNum);
                     }
                 }

                 //计算供货底价

                //主品的最小生产规格数量
                BigDecimal mainMaterialminNumber = maxPriceMaterial.getMinNumber();

                BigDecimal supplyBasePrice = BigDecimal.ZERO;

                //根据不同渠道计算供货底价
                switch (mainChannel) {
                    case "1":
                        //分销： （（申请单位供货价*主品数量-①非同品赠品二手价-申请单位供货价*主品数量*返货比例-返现金额）/②同品数量小计 ）* 最小生产规格数量
                        supplyBasePrice = ((appliedSupplyPrice.multiply(mainMaterialNum).subtract(giftSecondHandPrice).subtract((appliedSupplyPrice.multiply(mainMaterialNum).multiply(rebateGoodsRatio))).subtract(rebateCashAmount)).divide(sameProductNum)).multiply(mainMaterialminNumber).setScale(2, RoundingMode.HALF_UP);
                        break;
                    case "2":
                        // 京东： (（申请单位供货价格*数量）/数量（主品数量*规格系数+赠品数量*规格系统))*主品规格系数
                        supplyBasePrice = (appliedSupplyPrice.multiply(mainMaterialNum)).divide(totalSpecCoefficientJdNum).multiply(mainMaterialminNumber).setScale(2, RoundingMode.HALF_UP);
                        break;
                    case "3":
                        // CS/CA： 原供货价/（1+配赠比例+返货比例）-返现金额
                        supplyBasePrice = originalSupplyPrice.divide((BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio))).subtract(rebateCashAmount).setScale(2, RoundingMode.HALF_UP);
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护供货底价计算公式,请联系系统管理员!");
                }

                // 设置 供货底价
                son.setSupplyFloorPrice(supplyBasePrice);






                //原供货折扣 (原供货价/零售价)
                BigDecimal originalSupplyDiscount = originalSupplyPrice.divide(retailPriceSum, 2, RoundingMode.HALF_UP);
                son.setOriginalSupplyDiscount(originalSupplyDiscount);

                //申请供货折扣 (申请单位供货价/零售价)
                BigDecimal appliedSupplyDiscount = appliedSupplyPrice.divide(retailPriceSum, 2, RoundingMode.HALF_UP);
                son.setAppliedSupplyDiscount(appliedSupplyDiscount);

            }

        }
        return  null;

    }




    /**
     * 修改合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:edit')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        return toAjax(priceContractApplicationMainService.updatePriceContractApplicationMain(priceContractApplicationMain));
    }

    /**
     * 删除合同价格申请主表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:remove')")
    @Log(title = "合同价格申请主表", businessType = BusinessType.DELETE)
	@DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids)
    {
        return toAjax(priceContractApplicationMainService.deletePriceContractApplicationMainByIds(ids));
    }
}
