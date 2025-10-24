package com.ruoyi.pricecontract.controller;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysDictData;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.ApprovalNumberUtil;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.contractfile.domain.PriceContractApplicationMainFile;
import com.ruoyi.contractfile.service.IPriceContractApplicationMainFileService;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricecontract.domain.CostEstimationApprovalTaskDto;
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
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.ISysDictTypeService;
import com.ruoyi.system.service.ISysUserService;
import com.ruoyi.untils.SequenceGenerator;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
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

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private ApprovalNumberUtil approvalNumberUtil;

    @Autowired
    private SequenceGenerator sequenceGenerator;

    @Autowired
    private ISysDictTypeService sysDictTypeService;

    @Autowired
    private ISysDictDataService sysDictDataService;

    @Autowired
    private ISysUserService sysUserService;





    @Autowired
    private CalculationServiceUtils calculationServiceUtils;







    /**
     * 查询合同价格申请主表列表
     */
    @PreAuthorize("@ss.hasPermi('pricecontract:main:list')")
    @GetMapping("/list")
    public TableDataInfo list(PriceContractApplicationMain priceContractApplicationMain)
    {
        String userId = SecurityUtils.getUserId();
        SysUser sysUser = sysUserService.selectUserById(userId);
        String openId = sysUser.getFeishuUserId();

        startPage();
        List<PriceContractApplicationMain> list = priceContractApplicationMainService.selectPriceContractApplicationMainList(priceContractApplicationMain);
        for (PriceContractApplicationMain main : list) {
            if (!SecurityUtils.isAdmin(userId)){
                List<CostEstimationApprovalTaskDto> taskList = priceContractApplicationMainService.selectInstanceDetail(main.getDef1());
                if (taskList != null && taskList.size() > 0){
                    for (int i = 0; i < taskList.size(); i++) {
                        CostEstimationApprovalTaskDto costEstimationApprovalTaskDto = taskList.get(i);
                        String taskDtoOpenId = costEstimationApprovalTaskDto.getOpenId();
                        if (taskDtoOpenId.equals(openId)){
                            main.setDef2("1");
                            break;
                        }else {
                            main.setDef2("0");
                        }
                    }
                }else {
                    main.setDef2("0");
                }
            }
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
        String type = priceContractApplicationMain.getType();
        if (Objects.isNull(type)){
            return AjaxResult.error("保存或者提交功能缺少必要字段，请联系财务信息部罗莹莹！");
        }
        // 主表ID生成
        long applicationMainId = IdUtil.getSnowflakeNextId();
        Map<String, Object> params = new HashMap<>();
        //审批编号
        String pricecontractMainSeq = sequenceGenerator.getNextSequenceIdOfKey("pricecontract_main_seq");
        //设置审批编号
        priceContractApplicationMain.setApproveNo(pricecontractMainSeq);
        //渠道
        String channel = priceContractApplicationMain.getChannel();
        SysDictData channelDict = new SysDictData();
        channelDict.setDictType("price_contract_channel");
        List<SysDictData> channelList = sysDictDataService.selectDictDataList(channelDict);
        // 使用Stream API优化字典查找
        String channelLabel = channelList.stream()
                .filter(data -> channel.equals(data.getDictValue()))
                .map(SysDictData::getDictLabel)
                .findFirst()
                .orElse(channel); // 如果没找到，使用原始值

        //终端销售区域
        String terminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();
        SysDictData areaDict = new SysDictData();
        areaDict.setDictType("price_contract_terminal_sales_area");
        List<SysDictData> areaList = sysDictDataService.selectDictDataList(areaDict);
        // 使用Stream API优化字典查找
        String areaLabel = areaList.stream()
                .filter(data -> terminalSalesArea.equals(data.getDictValue()))
                .map(SysDictData::getDictLabel)
                .findFirst()
                .orElse(terminalSalesArea); // 如果没找到，使用原始值

        //跳转页面链接
        String url = "www.baidu.com";
        params.put("approvalNo", pricecontractMainSeq);
        params.put("channel", channelLabel);
        params.put("terminalSalesArea", areaLabel);
        params.put("url", url);
        if(type.equals(1)){
            JSONObject jsonObject = feishuApprovalService.submitFormData(params);
            // 获取返回码，0表示成功
            int code = jsonObject.getIntValue("code");
            if (code != 0) {
                String errorMsg = jsonObject.getString("msg");
                return AjaxResult.error("提交审批失败：" + (errorMsg != null ? errorMsg : "未知错误"));
            }

            // 提取数据部分
            JSONObject data = jsonObject.getJSONObject("data");
            if (data == null) {
                return AjaxResult.error("提交审批失败：返回数据为空");
            }

            String instanceCode = data.getString("instance_code");
            if (StringUtils.isEmpty(instanceCode)) {
                return AjaxResult.error("提交审批失败：审批实例编码为空");
            }

            priceContractApplicationMain.setDef1(instanceCode);
        }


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


    @Log(title = "合同价格数据更新", businessType = BusinessType.UPDATE)
    @PutMapping("/updateDetail")
    public AjaxResult updateDetail(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {
        Long id = priceContractApplicationMain.getId();
        if (Objects.isNull(id)){
            return AjaxResult.error("请选择要编辑的数据");
        }

        // 上传附件列表
        List<PriceContractApplicationMainFile> mainFiles = priceContractApplicationMain.getPriceContractApplicationMainFiles();
        if (mainFiles != null && !mainFiles.isEmpty()) {
            for (PriceContractApplicationMainFile file : mainFiles) {
                file.setContractApplicationMainId(id);
                priceContractApplicationMainFileService.updatePriceContractApplicationMainFile(file);
            }
        }

        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {
                Long sonId = son.getId();
                son.setContractApplicationMainId(id);


                // 商品明细列表
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                if (grandsons != null && !grandsons.isEmpty()) {
                    for (PriceContractApplicationGrandson grandson : grandsons) {
                        Long grandsonId = grandson.getId();
                        grandson.setId(grandsonId);
                        grandson.setSonId(sonId);
                        grandson.setMainId(id);
                        priceContractApplicationGrandsonService.updatePriceContractApplicationGrandson(grandson);

                        // 商品明细赠品/货返品
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            for (PriceContractApplicationGrandson gift : gifts) {
                                Long giftId = gift.getId();
                                gift.setId(giftId);
                                gift.setSonId(sonId);
                                gift.setMainId(id);
                                gift.setParentId(grandsonId);
                                priceContractApplicationGrandsonService.updatePriceContractApplicationGrandson(gift);
                            }
                        }
                    }
                }

                // 机制列表插入操作
                priceContractApplicationSonService.updatePriceContractApplicationSon(son);
            }
        }

        priceContractApplicationMain.setId(id);
        //执行主表数据插入操作
        priceContractApplicationMainService.updatePriceContractApplicationMain(priceContractApplicationMain);

        //更新A价评估结果
        // priceContractApplicationSonService.selectPriceContractApplicationSonList();
        /// priceContractApplicationSonService(applicationMainId);
        //更新二手价评估结果
        //更新毛利率评估结果

        return  AjaxResult.success(String.valueOf(id));

    }


    @PostMapping("/calculate")
    public PriceContractApplicationMain calculateDetails(@RequestBody PriceContractApplicationMain priceContractApplicationMain)
    {

        // 获取主表渠道和终端销售区域
        String mainChannel = priceContractApplicationMain.getChannel();
        String mainTerminalSalesArea = priceContractApplicationMain.getTerminalSalesArea();

        // 机制子列表
        List<PriceContractApplicationSon> sons = priceContractApplicationMain.getPriceContractApplicationSons();
        if (sons != null && !sons.isEmpty()) {
            for (PriceContractApplicationSon son : sons) {
                // 商品明细列表（主品+赠品）
                List<PriceContractApplicationGrandson> allMaterials = new ArrayList<>();
                List<PriceContractApplicationGrandson> grandsons = son.getPriceContractApplicationGrandsons();
                if (grandsons != null && !grandsons.isEmpty()) {
                    allMaterials.addAll(grandsons);
                    grandsons.forEach(grandson -> {
                        List<PriceContractApplicationGrandson> gifts = grandson.getPriceContractApplicationGrandsons();
                        if (gifts != null && !gifts.isEmpty()) {
                            allMaterials.addAll(gifts);
                        }
                    });
                }

                // 获取A价、二手价、产品统一标准名称、最小生产单位
                for (PriceContractApplicationGrandson material : allMaterials) {
                    PriceControlRule priceControlRule = new PriceControlRule();
                    priceControlRule.setMaterialCode(material.getProductCode());
                    PriceControlRule rule = priceControlRuleService.selectPriceControlRuleList(priceControlRule).stream().findFirst().orElse(null);
                    material.setPriceA(rule != null ? rule.getaPriceControl() : BigDecimal.ZERO);
                    material.setSecondHandPrice(rule != null ? rule.getPromotionPriceControl() : BigDecimal.ZERO);
                    material.setMaterialNameTy(rule != null && rule.getMaterialNameTy() != null ? rule.getMaterialNameTy() : "");
                    BigDecimal minNumber = (rule == null || rule.getMinNumber() == null || rule.getMinNumber().compareTo(BigDecimal.ZERO) == 0) ? BigDecimal.ONE : rule.getMinNumber();
                    material.setMinNumber(minNumber);
                }

                // 分类主品、赠品、货返品
                List<PriceContractApplicationGrandson> mainMaterials = allMaterials.stream()
                        .filter(item -> "1".equals(item.getProductNature()))
                        .collect(Collectors.toList());
                List<PriceContractApplicationGrandson> giftMaterials = allMaterials.stream()
                        .filter(item -> "2".equals(item.getProductNature()))
                        .collect(Collectors.toList());
                List<PriceContractApplicationGrandson> returnOfgoodsMaterials = allMaterials.stream()
                        .filter(item -> "3".equals(item.getProductNature()))
                        .collect(Collectors.toList());

                // 主品中零售价最高的物料
                PriceContractApplicationGrandson maxPriceMaterial = mainMaterials.stream()
                        .filter(Objects::nonNull)
                        .max(Comparator.comparing(PriceContractApplicationGrandson::getRetailPrice, Comparator.nullsFirst(BigDecimal::compareTo)))
                        .orElse(null);

                // 非同品赠品二手价及其小计
                BigDecimal giftSecondHandPrice = giftMaterials.stream()
                        .filter(gift -> !maxPriceMaterial.getMaterialNameTy().equals(gift.getMaterialNameTy()))
                        .map(PriceContractApplicationGrandson::getSecondHandPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal giftSecondHandPriceSubtotal = giftMaterials.stream()
                        .filter(gift -> !maxPriceMaterial.getMaterialNameTy().equals(gift.getMaterialNameTy()))
                        .map(gift -> gift.getSecondHandPrice().multiply(gift.getQuantity()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 同品数量小计
                BigDecimal sameProductNum = mainMaterials.stream()
                        .filter(main -> maxPriceMaterial.getMaterialNameTy().equals(main.getMaterialNameTy()))
                        .map(PriceContractApplicationGrandson::getQuantity)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);


                // 取各类参数
                //原供货价
                BigDecimal originalSupplyPrice = son.getOriginalSupplyPrice() == null ? BigDecimal.ZERO : son.getOriginalSupplyPrice();
                //申请单位供货价
                BigDecimal appliedSupplyPrice = son.getAppliedSupplyPrice() == null ? BigDecimal.ZERO : son.getAppliedSupplyPrice();
                //配赠比例
                BigDecimal incentiveRatio = son.getIncentiveRatio() == null ? BigDecimal.ZERO : son.getIncentiveRatio();
                //返货比例
                BigDecimal rebateGoodsRatio = son.getRebateGoodsRatio() == null ? BigDecimal.ZERO : son.getRebateGoodsRatio();
                //返现金额
                BigDecimal rebateCashAmount = son.getRebateCashAmount() == null? BigDecimal.ZERO : son.getRebateCashAmount();
                //经销商毛保比例
                BigDecimal distributorGrossMarginGuarantee = son.getDistributorGrossMarginGuarantee();
                //渠道商毛保比例
                BigDecimal channelPartnerGrossMarginGuarantee = son.getChannelPartnerGrossMarginGuarantee();
                //A价评估结果
                String priceAEvaluation = son.getPriceAEvaluation();
                //二手价评估结果
                String secondHandPriceEvaluation = son.getSecondHandPriceEvaluation();
                //申请终端销售价-大促
                BigDecimal appliedPromoRetailPrice = son.getAppliedPromoRetailPrice() == null ? BigDecimal.ZERO : son.getAppliedPromoRetailPrice();

                BigDecimal mainMaterialNum = mainMaterials.stream().map(PriceContractApplicationGrandson::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
                // 货返品数量计算
                for (PriceContractApplicationGrandson returnOfgoodsMaterial : returnOfgoodsMaterials) {
                    String productCode = returnOfgoodsMaterial.getProductCode();
                    PriceContractFreeGift priceContractFreeGift = new PriceContractFreeGift();
                    priceContractFreeGift.setProductBarcode(productCode);
                    priceContractFreeGift.setCustomerCode(son.getCustomerCode());
                    PriceContractFreeGift freeGift = priceContractFreeGiftService.selectPriceContractFreeGiftList(priceContractFreeGift).stream().findFirst().orElse(null);
                    if (freeGift == null || returnOfgoodsMaterials.isEmpty()) {
                        throw new RuntimeException("货品编码为："+ productCode +"的货品未检索到赠品价值,请联系赵永霞维护!");
                    }
                    BigDecimal returnOfgoodsPrice = freeGift.getPrice();
                    BigDecimal returnOfgoodsNum = appliedSupplyPrice.multiply(mainMaterialNum).multiply(rebateGoodsRatio)
                            .divide(returnOfgoodsPrice, 2, RoundingMode.HALF_UP);
                    returnOfgoodsMaterial.setQuantity(returnOfgoodsNum);
                }




                // 各类金额/数量求和
                BigDecimal retailPriceSum = allMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal priceASum = allMaterials.stream().map(PriceContractApplicationGrandson::getPriceA).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal secondHandPriceSum = allMaterials.stream().map(PriceContractApplicationGrandson::getSecondHandPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalSecondHandPriceNum = allMaterials.stream().map(item -> item.getSecondHandPrice().multiply(item.getQuantity())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal totalSpecCoefficientJdNum = allMaterials.stream().map(item -> item.getQuantity().multiply(item.getMinNumber())).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sameMainProductSpecCoefficientNum = mainMaterials.stream()
                        .filter(item -> maxPriceMaterial.getMaterialNameTy().equals(item.getMaterialNameTy()))
                        .map(item -> item.getQuantity().multiply(item.getMinNumber()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal sameGiftProductSpecCoefficientNum = giftMaterials.stream()
                        .filter(item -> maxPriceMaterial.getMaterialNameTy().equals(item.getMaterialNameTy()))
                        .map(item -> item.getQuantity().multiply(item.getMinNumber()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal mainRetailPriceSum = mainMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal giftRetailPriceSum = giftMaterials.stream().map(PriceContractApplicationGrandson::getRetailPrice).reduce(BigDecimal.ZERO, BigDecimal::add);



                // 供货底价相关计算
                BigDecimal mainMaterialminNumber = maxPriceMaterial.getMinNumber();
                BigDecimal supplyBasePrice;
                BigDecimal supplyBasePriceRatio;
                BigDecimal minPriceForGmgTemp;

                switch (mainChannel) {
                    case "1": // 分销
                        supplyBasePrice = appliedSupplyPrice.multiply(mainMaterialNum)
                                .subtract(giftSecondHandPriceSubtotal)
                                .subtract(appliedSupplyPrice.multiply(mainMaterialNum).multiply(rebateGoodsRatio))
                                .subtract(rebateCashAmount)
                                .divide(sameProductNum, 2, RoundingMode.HALF_UP)
                                .multiply(mainMaterialminNumber)
                                .setScale(2, RoundingMode.HALF_UP);

                        supplyBasePriceRatio =supplyBasePrice.divide(retailPriceSum, 4, RoundingMode.HALF_UP);

                        minPriceForGmgTemp = mainTerminalSalesArea.equals("1")
                                ? supplyBasePrice.divide(BigDecimal.ONE.multiply(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP)
                                .divide(BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee), 2, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO;

                        break;
                    case "2": // 京东
                        supplyBasePrice = appliedSupplyPrice.multiply(mainMaterialNum)
                                .subtract(giftSecondHandPriceSubtotal)
                                .divide(sameMainProductSpecCoefficientNum.add(sameGiftProductSpecCoefficientNum), 2, RoundingMode.HALF_UP)
                                .multiply(mainMaterialminNumber)
                                .setScale(2, RoundingMode.HALF_UP);
                        supplyBasePriceRatio =supplyBasePrice.divide(retailPriceSum, 4, RoundingMode.HALF_UP);
                        minPriceForGmgTemp = supplyBasePrice.divide(BigDecimal.ONE.subtract(distributorGrossMarginGuarantee), 2, RoundingMode.HALF_UP);
                        break;
                    case "3": // CS/KA
                        supplyBasePrice = appliedSupplyPrice.divide(BigDecimal.ONE.add(incentiveRatio).add(rebateGoodsRatio), 10, RoundingMode.HALF_UP)
                                .setScale(2, RoundingMode.HALF_UP);

                        // 防止除零异常
                        BigDecimal totalRetailPrice = retailPriceSum.add(giftRetailPriceSum);
                        if (totalRetailPrice != null && totalRetailPrice.compareTo(BigDecimal.ZERO) != 0) {
                            supplyBasePriceRatio = supplyBasePrice.divide(totalRetailPrice, 4, RoundingMode.HALF_UP);
                        } else {
                            supplyBasePriceRatio = BigDecimal.ZERO;
                        }

                        // 防止除零异常
                        BigDecimal distributorFactor = BigDecimal.ONE.subtract(distributorGrossMarginGuarantee);
                        BigDecimal channelPartnerFactor = BigDecimal.ONE.subtract(channelPartnerGrossMarginGuarantee);
                        if (distributorFactor != null && distributorFactor.compareTo(BigDecimal.ZERO) != 0 &&
                                channelPartnerFactor != null && channelPartnerFactor.compareTo(BigDecimal.ZERO) != 0) {
                            minPriceForGmgTemp = ((supplyBasePrice.divide(distributorFactor, 10, RoundingMode.HALF_UP))
                                    .divide(channelPartnerFactor, 10, RoundingMode.HALF_UP))
                                    .setScale(2, RoundingMode.HALF_UP);
                        } else {
                            minPriceForGmgTemp = BigDecimal.ZERO;
                        }
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护供计算公式,请联系财务信息部李旗!");
                }

                son.setSupplyFloorPrice(supplyBasePrice);
                son.setSupplyFloorDiscountRate(supplyBasePriceRatio);
                son.setMinPriceForGmg(minPriceForGmgTemp);

                // A价评估结果
                priceAEvaluation = appliedPromoRetailPrice.compareTo(priceASum) >= 0 ? "1" : "2";
                son.setPriceAEvaluation(priceAEvaluation);

                // 二手价评估结果
                switch (mainChannel) {
                    case "1":
                    case "2":
                        secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(secondHandPriceSum) >= 0 ? "1" : "2";
                        break;
                    case "3":
                        secondHandPriceEvaluation = minPriceForGmgTemp.compareTo(totalSecondHandPriceNum) >= 0 ? "1" : "2";
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护二手价评估计算公式,请联系财务信息部李旗!");
                }
                son.setSecondHandPriceEvaluation(secondHandPriceEvaluation);

                // 原供货折扣、申请供货折扣
                son.setOriginalSupplyDiscount(originalSupplyPrice.divide(retailPriceSum, 2, RoundingMode.HALF_UP));
                son.setAppliedSupplyDiscount(appliedSupplyPrice.divide(retailPriceSum, 2, RoundingMode.HALF_UP));



                // 毛利率计算
                //  毛利率=（收入-成本）/收入
                // ①收入=（申请单位供货价*数量-返现金额）/（1+税率）

                //(appliedSupplyPrice.multiply(mainMaterialNum).subtract(rebateCashAmount)).divide((BigDecimal.ONE.add()).setScale(2, RoundingMode.HALF_UP));

                // 获取系统配置系数
                Map<Long, BigDecimal> configCoefficients = new HashMap<>();
                SysDictData sysDictData = new SysDictData();
                sysDictData.setDictType("grossprofit_rules");
                List<SysDictData> sysDictDataList = sysDictDataService.selectDictDataList(sysDictData);

                for (SysDictData sysDictData1 : sysDictDataList) {
                    configCoefficients.put(sysDictData1.getDictCode(), calculationServiceUtils.convertToBigDecimal(sysDictData1.getDictValue()));
                }
                // 获取系统配置系数

                // 税金及附加系数
                BigDecimal taxRateCoefficient = configCoefficients.get(158L);
                // 线下运输费费比
                BigDecimal  transportationCostRatio = configCoefficients.get(220L);




                // ②成本= 产品成本+运输费+税费 = 成本单价*数量(含赠品及货返品)+收入*运输费费比（0.6%）+收入*税费费比（1.3%）








                switch (mainChannel) {
                    case "1":

                        // 分销
                        break;
                    case "2":
                        // 京东
                        break;
                    case "3":
                        // CS/KA
                        break;
                    default:
                        throw new RuntimeException("当前渠道：" + mainChannel + "未维护二手价评估计算公式,请联系财务信息部李旗!");
                }







            }
        }
        return  priceContractApplicationMain;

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
