package com.ruoyi.pricemechanismfillingmain.service.impl;


import com.alibaba.fastjson2.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.dto.*;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
@Slf4j
public class PriceMechanismActivityServiceImpl implements IPriceMechanismActivityService {

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @Autowired
    private PriceMechanismActivityMaterialMapper priceMechanismActivityMaterialMapper;
    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    @Autowired
    private CalculationServiceUtils calculationServiceUtils;

    /**
     * 查询机制活动列表
     *
     * @param priceMechanismActivity 机制活动
     * @return 机制活动集合
     */
    @Override
//    @DataScope(deptAlias = "d", userAlias = "u")
    public List<PriceMechanismActivity> selectPriceMechanismActivityList(PriceMechanismActivity priceMechanismActivity) {
        return priceMechanismActivityMapper.selectPriceMechanismActivityList(priceMechanismActivity);
    }

    /**
     * 查询机制活动
     *
     * @param id 机制活动ID
     * @return 机制活动
     */
    @Override
    public PriceMechanismActivity selectPriceMechanismActivityById(String id) {
        // 根据id获取机制活动数据
        PriceMechanismActivity priceMechanismActivity = priceMechanismActivityMapper.selectPriceMechanismActivityById(id);
        if (priceMechanismActivity != null) {
            // 根据机制id获取机制商品列表
            List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
            // 零售总价
            BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
            for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
                // 获取机制商品零售总价
                BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
                if (retailTotalPrice != null) {
                    retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice); // 累加零售总价
                }
            }

            // 获取机制直播价（当前最近价）
            BigDecimal livePrice = priceMechanismActivity.getLivePrice();
            // 跨店满
            BigDecimal activityCrossStoreFull = priceMechanismActivity.getActivityCrossStoreFull();
            // 跨店减
            BigDecimal activityCrossStoreReduction = priceMechanismActivity.getActivityCrossStoreReduction();
            // 优惠券
            BigDecimal activityCoupon = priceMechanismActivity.getActivityCoupon();
            // 红包
            BigDecimal activityRedEnvelope = priceMechanismActivity.getActivityRedEnvelope();
            // 充值购物金
            BigDecimal activityShoppingGoldRecharge = priceMechanismActivity.getActivityShoppingGoldRecharge();
            // 所得购物金
            BigDecimal activityShoppingGoldEarned = priceMechanismActivity.getActivityShoppingGoldEarned();
            // 是否为88VIP（0是88vip,1不是88vip），88vip在之前价格基础上再打95折
            Integer has88vip = priceMechanismActivity.getHas88vip();
            // 套装折扣率
            BigDecimal packageDiscountRate = priceMechanismActivity.getPackageDiscountRate();
            // 顾客最低到手价
            BigDecimal minPurchasePrice = priceMechanismActivity.getMinPurchasePrice();
            // 直播价税后收入
            BigDecimal liveStreamingRevenueAfterTax = priceMechanismActivity.getLiveStreamingRevenueAfterTax();
            // 直播价最终评定结果
            String liveFinalEvaluationResult = priceMechanismActivity.getLiveFinalEvaluationResult();
            // 最低价税后收入
            BigDecimal lowestPostTaxIncome = priceMechanismActivity.getLowestPostTaxIncome();
            // 最低价最终评定结果
            String lowestFinalEvaluationResult = priceMechanismActivity.getLowestFinalEvaluationResult();

            // 定义税率
            BigDecimal taxRate = new BigDecimal("0.13");

            // 1. 满减
            BigDecimal maxFullReduction = BigDecimal.ZERO;
            if (activityCrossStoreFull != null && activityCrossStoreFull.compareTo(BigDecimal.ZERO) > 0 && activityCrossStoreReduction != null) {
                BigDecimal fullReduction = livePrice.divide(activityCrossStoreFull, 0, BigDecimal.ROUND_DOWN).multiply(activityCrossStoreReduction);
                maxFullReduction = fullReduction;
            }

            BigDecimal priceAfterFullReduction = livePrice.subtract(maxFullReduction);

            // 2. 优惠券
            BigDecimal priceAfterCoupons = priceAfterFullReduction;
            if (activityCoupon != null) {
                priceAfterCoupons = priceAfterCoupons.subtract(activityCoupon);
                if (priceAfterCoupons.compareTo(BigDecimal.ZERO) < 0) {
                    priceAfterCoupons = BigDecimal.ZERO;
                }
            }

            // 3. 折扣
            BigDecimal priceAfterDiscount = priceAfterCoupons;
            if (has88vip != null && has88vip == 0) { // 88VIP
                priceAfterDiscount = priceAfterDiscount.multiply(new BigDecimal("0.95"));
            }

            // 4. 购物金
            BigDecimal maxShoppingGold = BigDecimal.ZERO;
            if (activityShoppingGoldRecharge != null) {
                maxShoppingGold = activityShoppingGoldRecharge;
            }
            if (activityShoppingGoldEarned != null && activityShoppingGoldEarned.compareTo(maxShoppingGold) > 0) {
                maxShoppingGold = activityShoppingGoldEarned;
            }

            BigDecimal priceAfterShoppingGold = priceAfterDiscount.subtract(maxShoppingGold);
            if (priceAfterShoppingGold.compareTo(BigDecimal.ZERO) < 0) {
                priceAfterShoppingGold = BigDecimal.ZERO;
            }

            // 5. 红包
            BigDecimal finalPrice = priceAfterShoppingGold;
            if (activityRedEnvelope != null) {
                finalPrice = priceAfterShoppingGold.subtract(activityRedEnvelope);
                if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
                    finalPrice = BigDecimal.ZERO;
                }
            }

            // 6. 套装折扣率
            packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);

            // 7. 顾客最低到手价
            minPurchasePrice = finalPrice;

            // 8. 直播价税后收入
            liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

            // 9. 直播价最终评定结果
            if (liveStreamingRevenueAfterTax.compareTo(lowestPostTaxIncome) >= 0) {
                liveFinalEvaluationResult = "通过";
            } else {
                liveFinalEvaluationResult = "不通过";
            }

            // 10. 最低价税后收入
            lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

            // 11. 最低价最终评定结果
            if (lowestPostTaxIncome.compareTo(lowestPostTaxIncome) >= 0) {
                lowestFinalEvaluationResult = "通过";
            } else {
                lowestFinalEvaluationResult = "不通过";
            }

            // 设置计算后的值到 priceMechanismActivity 对象中
            priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
            priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
            priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
            priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
            priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
            priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
        }

        return priceMechanismActivity;
    }


    /**
     * 新增机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    @Override
    public int insertPriceMechanismActivity(PriceMechanismActivity priceMechanismActivity) {
        return priceMechanismActivityMapper.insertPriceMechanismActivity(priceMechanismActivity);
    }

    /**
     * 修改机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    @Override
    public int updatePriceMechanismActivity(PriceMechanismActivity priceMechanismActivity) {
        return priceMechanismActivityMapper.updatePriceMechanismActivity(priceMechanismActivity);
    }

    /**
     * 删除机制活动
     *
     * @param id 机制活动ID
     * @return 结果
     */
    @Override
    public int deletePriceMechanismActivityById(String id) {
        return priceMechanismActivityMapper.deletePriceMechanismActivityById(id);
    }

    /**
     * 批量删除机制活动
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    @Override
    public int deletePriceMechanismActivityByIds(String[] ids) {
        return priceMechanismActivityMapper.deletePriceMechanismActivityByIds(ids);
    }

    @Override
    public List<PriceMechanismActivity> calculatePriceMechanismActivity(PriceMechanismFillingRequestDto requestDto) throws JsonProcessingException {
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        Integer mechanismType = requestDto.getMechanismType();
        String expertLevelKey = requestDto.getExpertLevelKey();

        List<PriceMechanismActivity> resultList = new ArrayList<>();

        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            // 检查参数是否为null
            if (activityDto.getPagePrice() == null) {
                throw new RuntimeException("页面标价不能为null");
            }
            if (activityDto.getLivePrice() == null) {
                throw new RuntimeException("直播价不能为null");
            }
            if (activityDto.getRetailTotalPrice() == null) {
                throw new RuntimeException("零售总价不能为null");
            }
            if (activityDto.getType() == null) {
                throw new RuntimeException("活动类型不能为null");
            }

            PriceMechanismActivity activity = new PriceMechanismActivity();
            BeanUtils.copyProperties(activityDto, activity);

            // 处理不同类型的数据
            if (requestDto.getMechanismType() == 0) {
                processExpertBroadcastActivity(activityDto, activity, promotionLevelKey, expertLevelKey,mechanismType);
            } else {
                processSelfBroadcastActivity(activityDto, activity,promotionLevelKey, mechanismType);
            }
            System.out.println(activity.toString());
            resultList.add(activity);

        }
        return resultList;
    }


    @Override
    public AjaxResult selectPriceMechanismActivity(PriceMechanismFillingRequestDto requestDto) throws JsonProcessingException {
        String promotionLevelKey = requestDto.getPromotionLevelKey();
        Integer mechanismType = requestDto.getMechanismType();
        String expertLevelKey = requestDto.getExpertLevelKey();

        List<PriceMechanismActivity> resultList = new ArrayList<>();

        for (PriceMechanismActivityDto activityDto : requestDto.getActivities()) {
            // 检查参数是否为null
            if (activityDto.getPagePrice() == null) {
                return AjaxResult.error("页面标价不能为null");
            }
            if (activityDto.getLivePrice() == null) {
                return AjaxResult.error("机制直播价不能为null");
            }
            if (activityDto.getRetailTotalPrice() == null) {
                return AjaxResult.error("零售总价不能为null");
            }
            if (activityDto.getType() == null) {
                return AjaxResult.error("活动类型不能为null");
            }

            PriceMechanismActivity activity = new PriceMechanismActivity();
            BeanUtils.copyProperties(activityDto, activity);

            // 处理不同类型的数据
            if (requestDto.getMechanismType() == 0) {
                processExpertBroadcastActivity(activityDto, activity, promotionLevelKey, expertLevelKey,mechanismType);
            } else {
                processSelfBroadcastActivity(activityDto, activity,promotionLevelKey, mechanismType);
            }
            System.out.println(activity.toString());
            resultList.add(activity);

        }
        System.out.println("========="+resultList.toString());
        return AjaxResult.success(resultList);
    }

    private void processExpertBroadcastActivity(PriceMechanismActivityDto dto,
                                                PriceMechanismActivity activity,
                                                String promotionLevelKey,
                                                String expertLevelKey,
                                                Integer mechanismType) throws JsonProcessingException {
        String type = dto.getType();
        BigDecimal pagePrice = dto.getPagePrice();

        MLLDto mlldto = new MLLDto();
        List<PriceMechanismActivityMaterialDto> materials = dto.getMaterials();
        List<MaterialDto> materialDtos = new ArrayList<>();
        for (PriceMechanismActivityMaterialDto material : materials) {
            MaterialDto materialDto = new MaterialDto();
            materialDto.setMaterialCode(material.getMaterialCode());
            materialDto.setMaterialNum(material.getMaterialNum());
            materialDto.setMaterialPropertiesKey(material.getMaterialPropertiesKey());
            materialDtos.add(materialDto);
        }
        PromotionDto promotionDto = new PromotionDto();
        promotionDto.setPromotionLevel(Integer.parseInt(promotionLevelKey));
        if(expertLevelKey.equals("1")){
            expertLevelKey = "0";
        }else {
            expertLevelKey = "1";
        }
        promotionDto.setIsSuperHead(Integer.parseInt(expertLevelKey));

        //机制直播价
        BigDecimal livePrice = dto.getLivePrice();
        BigDecimal retailTotalPrice = dto.getRetailTotalPrice();
        mlldto.setPrice(livePrice);
        mlldto.setMaterials(materialDtos);
        mlldto.setMechanismType(mechanismType);
        mlldto.setPromotionLevel(promotionLevelKey);
        BigDecimal taxRate = new BigDecimal("0.13");
        BigDecimal liveStreamingRevenueAfterTax = calculateAfterTaxIncome(livePrice, taxRate);
        System.out.println(mlldto);
        promotionDto.setPrice(livePrice);
        promotionDto.setMaterials(materialDtos);
        // 2. 使用 ObjectMapper 转换为 JSON 字符串
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(mlldto);
        String priceString = objectMapper.writeValueAsString(promotionDto);
        System.out.println("=========================");
        System.out.println(jsonString);
        System.out.println(priceString);
        Map<String, Object> result = calculationServiceUtils.grossMargin(jsonString);
        if(Objects.isNull(result)){
            throw new RuntimeException("该物品测算规则未维护，请联系赵永霞进行维护后再进行测算");
        }
        Map<String, Object> priceMap = calculationServiceUtils.secondHandPriceControl(priceString);
        String pricestatus = priceMap.get("status").toString();
        String message = priceMap.get("message").toString();
        if(Objects.isNull(priceMap) || pricestatus.equals("error")){
            throw new RuntimeException(message);
        }
//        String priceStatus = priceMap.getOrDefault("status", "未配置二手控价,请联系李姝璇配置").toString();
        Map<String,Object> map = (Map<String, Object>) priceMap.get("result");
        String secondHandStatus = map.get("secondHandStatus").toString();
        String aPriceStatus = map.get("aPriceStatus").toString();
        String singlePriceStatus = map.containsKey("singlePriceStatus") ? map.get("singlePriceStatus").toString() : "";
        String singlePrice = String.valueOf(map.get("singlePrice"));
        String secondHandAccountingSinglePrice = String.valueOf(map.get("secondHandAccountingSinglePrice"));
        String single1PriceStatus = String.valueOf(map.get("single1PriceStatus"));
        log.info("========================="+singlePrice+"========================="+secondHandAccountingSinglePrice);

//        String secondHandStatus = priceMap.get("secondHandStatus").toString();
//        String aPriceStatus = priceMap.get("aPriceStatus").toString();
//        String singlePriceStatus = priceMap.get("singlePriceStatus").toString();
        String status = result.get("status").toString();
        //直播价毛利率
        if(Objects.isNull(result)){
            throw new RuntimeException("该物品测算规则未维护，请联系赵永霞进行维护后再进行测算");
        }
        String liveGrossMargin = result.get("value").toString();
        if(status.equals("error")){
            throw new RuntimeException( result.get("message").toString());
        }
        BigDecimal priceAfterDiscounts;
        if(type.equals("0")){
            // 计算各种折扣和价格
            priceAfterDiscounts = calculateFinalPrice(dto);
        }else {
            if(!pagePrice.equals(livePrice)){
                throw new RuntimeException("机制"+dto.getActivityName()+"的页面标价和顾客到手价不符，请检查！");
            }else {
                priceAfterDiscounts = dto.getPagePrice();
            }
        }


        // 计算税率相关
        BigDecimal lowestPostTaxIncome = calculateAfterTaxIncome(priceAfterDiscounts, taxRate);
        mlldto.setPrice(priceAfterDiscounts);
        String mllString = objectMapper.writeValueAsString(mlldto);
        Map<String, Object> lowStatus = calculationServiceUtils.grossMargin(mllString);

        if(Objects.isNull(lowStatus)){
            String mes = lowStatus.get("message").toString();
            throw new RuntimeException(mes);
        }
        String lowResult = lowStatus.get("status").toString();
        String lowGrossMargin = lowStatus.get("value").toString();
        if(lowResult.equals("error")){
            String mes = lowStatus.get("message").toString();
            throw new RuntimeException(mes);
        }
        // 设置计算结果
        activity.setSecondHandStatus(secondHandStatus);
        activity.setaPriceStatus(aPriceStatus);
        activity.setSinglePriceStatus(singlePriceStatus);
        activity.setPackageDiscountRate(calculatePackageDiscountRate(livePrice, retailTotalPrice));
        activity.setMinPurchasePrice(priceAfterDiscounts);
        activity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
        activity.setLowestPostTaxIncome(lowestPostTaxIncome);
        activity.setLiveFinalEvaluationResult(status);
        activity.setLowestFinalEvaluationResult(lowResult);
        activity.setDef1(liveGrossMargin);
        activity.setDef2(lowGrossMargin);
        activity.setDef4(singlePrice);
        activity.setSingle1PriceStatus(single1PriceStatus);
        activity.setDef5(secondHandAccountingSinglePrice);

    }

    // 处理自播活动
    private void processSelfBroadcastActivity(PriceMechanismActivityDto dto,
                                              PriceMechanismActivity activity,
                                              String promotionLevelKey,
                                              Integer mechanismType) throws JsonProcessingException {
        String type = dto.getType();
        MLLDto mlldto = new MLLDto();
        List<PriceMechanismActivityMaterialDto> materials = dto.getMaterials();
        List<MaterialDto> materialDtos = new ArrayList<>();
        for (PriceMechanismActivityMaterialDto material : materials) {
            MaterialDto materialDto = new MaterialDto();
            materialDto.setMaterialCode(material.getMaterialCode());
            materialDto.setMaterialNum(material.getMaterialNum());
            materialDto.setMaterialPropertiesKey(material.getMaterialPropertiesKey());
            materialDtos.add(materialDto);
        }
        PromotionDto promotionDto = new PromotionDto();
        promotionDto.setPromotionLevel(Integer.parseInt(promotionLevelKey));
        //自播达人等级全部设置为非头部达人
        promotionDto.setIsSuperHead(1);
        BigDecimal livePrice = dto.getLivePrice();
        BigDecimal pagePrice = dto.getPagePrice();
        BigDecimal retailTotalPrice = dto.getRetailTotalPrice();

        mlldto.setPrice(livePrice);
        mlldto.setMaterials(materialDtos);
        mlldto.setMechanismType(mechanismType);
        mlldto.setPromotionLevel(promotionLevelKey);
        System.out.println(mlldto);
        promotionDto.setPrice(livePrice);
        promotionDto.setMaterials(materialDtos);
        BigDecimal priceAfterDiscounts;
        if(type.equals("0")){
            // 计算各种折扣和价格
            priceAfterDiscounts = calculateFinalPrice(dto);
        }else {
            if(!pagePrice.equals(livePrice)){
                throw new RuntimeException("机制"+dto.getActivityName()+"的页面标价和顾客到手价不符，请检查！");
            }else {
                priceAfterDiscounts = dto.getPagePrice();
            }
        }
        BigDecimal taxRate = new BigDecimal("0.13");
        BigDecimal liveStreamingRevenueAfterTax = calculateAfterTaxIncome(livePrice, taxRate);
        mlldto.setPrice(livePrice);
        // 2. 使用 ObjectMapper 转换为 JSON 字符串
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(mlldto);
        String priceString = objectMapper.writeValueAsString(promotionDto);
        System.out.println("=========================");
        System.out.println(jsonString);
        Map<String, Object> result = calculationServiceUtils.grossMargin(jsonString);
        if(Objects.isNull(result)){
            throw new RuntimeException("该物品测算规则未维护，请联系赵永霞进行维护后再进行测算");
        }
        Map<String, Object> priceMap = calculationServiceUtils.secondHandPriceControl(priceString);
        String pricestatus = priceMap.get("status").toString();
        String message = priceMap.get("message").toString();
        if(Objects.isNull(priceMap) || pricestatus.equals("error")){
            throw new RuntimeException(message);
        }
        String priceStatus = priceMap.getOrDefault("status", "该机制中所选商品二手控价相关数据未维护，请联系李姝璇进行数据维护后再进行测算").toString();
        if(priceStatus.equals("该机制中所选商品二手控价相关数据未维护，请联系李姝璇进行数据维护后再进行测算")){
            throw new RuntimeException("该机制中所选商品二手控价相关数据未维护，请联系李姝璇进行数据维护后再进行测算");
        }
        Map<String,Object> map = (Map<String, Object>) priceMap.get("result");
        String secondHandStatus = map.get("secondHandStatus").toString();
        String aPriceStatus = map.get("aPriceStatus").toString();
        String singlePriceStatus = map.get("singlePriceStatus").toString();
        String single1PriceStatus = map.get("single1PriceStatus").toString();
        String status = result.get("status").toString();
        String singlePrice = String.valueOf(map.get("singlePrice"));
        String secondHandAccountingSinglePrice = String.valueOf(map.get("secondHandAccountingSinglePrice"));
        log.info("========================="+singlePrice+"========================="+secondHandAccountingSinglePrice);
        if(status.equals("error")){
            String msg = result.get("message").toString();
            throw new RuntimeException(msg);
        }
        //直播价毛利率
        String liveGrossMargin = result.get("value").toString();



        BigDecimal lowestPostTaxIncome = calculateAfterTaxIncome(pagePrice, taxRate);

        mlldto.setPrice(priceAfterDiscounts);
        String mllString = objectMapper.writeValueAsString(mlldto);
        Map<String, Object> lowStatus = calculationServiceUtils.grossMargin(mllString);
        if(Objects.isNull(lowStatus)){
            throw new RuntimeException("该物品测算规则未维护，请联系赵永霞进行维护后再进行测算");
        }
        String lowResult = lowStatus.get("status").toString();
        String lowGrossMargin = lowStatus.get("value").toString();
        if(lowResult.equals("error")){
            throw new RuntimeException("该物品测算规则未维护，请联系赵永霞进行维护后再进行测算");
        }
        activity.setSecondHandStatus(secondHandStatus);
        activity.setaPriceStatus(aPriceStatus);
        activity.setSinglePriceStatus(singlePriceStatus);
        activity.setPackageDiscountRate(calculatePackageDiscountRate(livePrice, retailTotalPrice));
        activity.setMinPurchasePrice(priceAfterDiscounts);
        activity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
        activity.setLowestPostTaxIncome(lowestPostTaxIncome);
        activity.setLiveFinalEvaluationResult(status);
        activity.setLowestFinalEvaluationResult(lowResult);
        activity.setDef1(liveGrossMargin);
        activity.setDef2(lowGrossMargin);
        activity.setDef4(singlePrice);
        activity.setSingle1PriceStatus(single1PriceStatus);
        activity.setDef5(secondHandAccountingSinglePrice);
    }


    // 计算最终价格（考虑所有折扣）
    private BigDecimal calculateFinalPrice(PriceMechanismActivityDto dto) {
        try {
            // 页面标价
            BigDecimal pagePrice = dto.getPagePrice();
            BigDecimal priceAfterFullReduction;
            if (Objects.isNull(dto.getActivityCrossStoreFull()) || Objects.isNull(dto.getActivityCrossStoreReduction())
                    || dto.getActivityCrossStoreFull().compareTo(BigDecimal.ZERO) == 0
                    || dto.getActivityCrossStoreReduction().compareTo(BigDecimal.ZERO) == 0
                    || pagePrice.compareTo(dto.getActivityCrossStoreFull()) < 0) {
                priceAfterFullReduction = pagePrice;
            } else {
                // 1. 满减 = 页面标价-（减/满）*页面标价
                priceAfterFullReduction = calculateFullReduction(pagePrice,
                        dto.getActivityCrossStoreFull(), dto.getActivityCrossStoreReduction());
            }
            BigDecimal priceAfterCoupons;
            if(Objects.isNull(dto.getActivityCoupon()) || dto.getActivityCoupon().compareTo(BigDecimal.ZERO) == 0){
                priceAfterCoupons = priceAfterFullReduction;
            }else{

                // 2. 优惠券：叠加使用
                priceAfterCoupons = subtractWithMinZero(priceAfterFullReduction, dto.getActivityCoupon());
            }
            BigDecimal priceAfterDiscount;
            if(Objects.isNull(dto.getHas88vip())){
                throw new RuntimeException("请选择是否88VIP");
            }else {
                // 3. 88VIP折扣：叠加打折=当前最低价*折扣 （0.95）
                priceAfterDiscount = apply88VipDiscount(priceAfterCoupons, dto.getHas88vip());
            }
            // 4. 购物金
            BigDecimal activityShoppingGoldRecharge = Optional.ofNullable(dto.getActivityShoppingGoldRecharge()).orElse(BigDecimal.ZERO);
            BigDecimal activityShoppingGoldEarned = Optional.ofNullable(dto.getActivityShoppingGoldEarned()).orElse(BigDecimal.ZERO);
            BigDecimal priceAfterShoppingGold;

            if (Objects.isNull(activityShoppingGoldRecharge) || Objects.isNull(activityShoppingGoldEarned) ||
                    activityShoppingGoldRecharge.compareTo(BigDecimal.ZERO) == 0 ||
                    activityShoppingGoldEarned.compareTo(BigDecimal.ZERO) == 0) {
                priceAfterShoppingGold = priceAfterDiscount;
            } else {
                priceAfterShoppingGold = priceAfterDiscount.multiply(
                        activityShoppingGoldRecharge.divide(activityShoppingGoldEarned, 2, RoundingMode.HALF_UP)
                ).setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal finalPrice;
            if (Objects.isNull(dto.getActivityRedEnvelope())){
                finalPrice = priceAfterShoppingGold;
                // 5. 红包
            }else{
                finalPrice = applyRedEnvelopeDiscount(priceAfterShoppingGold, dto.getActivityRedEnvelope());
            }
            // 保留一位小数
            return finalPrice.setScale(2, RoundingMode.HALF_UP);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("计算顾客最低到手价时出现错误: " + e.getMessage());
        }
    }

    private BigDecimal calculateFullReduction(BigDecimal originalPrice, BigDecimal fullAmount, BigDecimal reduction) {
        if ( fullAmount == null || reduction == null) {
            return originalPrice;
        }
        if(fullAmount == BigDecimal.ZERO || reduction == BigDecimal.ZERO){
            return originalPrice;
        }
        // 计算减/满的比例
        BigDecimal discountRatio = reduction.divide(fullAmount, 2, RoundingMode.HALF_UP);

        // 计算满减金额：页面标价 × (减/满)
        BigDecimal reductionAmount = originalPrice.multiply(discountRatio);

        // 计算最终价格：页面标价 - 满减金额
        BigDecimal finalPrice = originalPrice.subtract(reductionAmount);

        // 确保价格不会为负数
        return finalPrice.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : finalPrice;
    }

    // 应用88VIP折扣。如果用户是88VIP（has88vip为0），则在当前最低价基础上打95折；否则返回原价。
    /**
     * 应用88VIP折扣。如果用户是88VIP（has88vip为0），则在当前最低价基础上打95折；否则返回原价。
     *
     * @param price 当前最低价
     * @param has88vip 88VIP标识，0表示是88VIP，1表示不是88VIP
     * @return 应用88VIP折扣后的价格
     */
    private BigDecimal apply88VipDiscount(BigDecimal price, Integer has88vip) {
        try {
            if (price == null) {
                throw new IllegalArgumentException("price 必须不为 null");
            }
            if (has88vip == null) {
                return price.setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal discountedPrice = (has88vip == 0) ? price.multiply(new BigDecimal("0.95")) : price;
            return discountedPrice.setScale(2, RoundingMode.HALF_UP);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("应用88VIP折扣时出现错误: " + e.getMessage());
        }
    }

    // 获取最大购物金
    private BigDecimal getMaxShoppingGold(BigDecimal recharge, BigDecimal earned) {
        try {
            BigDecimal max = BigDecimal.ZERO;
            if (recharge != null) max = recharge;
            if (earned != null && earned.compareTo(max) > 0) max = earned;
            return max.setScale(2, RoundingMode.HALF_UP);
        } catch (Exception e) {
            throw new RuntimeException("获取最大购物金时出现错误: " + e.getMessage());
        }
    }

    // 优惠券：叠加使用,=当前最低价-券的金额，优惠券金额不能大于当前最低价，original为当前最低价，subtract为优惠券金额
    /**
     * 从当前最低价中减去优惠券金额，确保优惠券金额不能大于当前最低价，并且结果不小于0。
     *
     * @param original 当前最低价
     * @param subtract 优惠券金额
     * @return 减去优惠券后的价格，确保结果不小于0
     */
    private BigDecimal subtractWithMinZero(BigDecimal original, BigDecimal subtract) {
        try {
            if (original == null) {
                throw new IllegalArgumentException("original 必须不为 null");
            }
            if (subtract == null || subtract.compareTo(BigDecimal.ZERO) <= 0) {
                return original.setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal result = original.subtract(subtract);
            result = result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
            return result.setScale(2, RoundingMode.HALF_UP);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("减去优惠券金额时出现错误: " + e.getMessage());
        }
    }

    // 红包：不能叠加使用，=当前最低价-红包金额，红包金额不能大于当前最低价，original为当前最低价，subtract为红包金额
    /**
     * 从当前最低价中减去红包金额，确保红包金额不能大于当前最低价，并且结果不小于0。
     *
     * @param original 当前最低价
     * @param subtract 红包金额
     * @return 减去红包后的价格，确保结果不小于0
     */
    private BigDecimal applyRedEnvelopeDiscount(BigDecimal original, BigDecimal subtract) {
        try {
            if (original == null) {
                throw new IllegalArgumentException("original 必须不为 null");
            }
            if (subtract == null || subtract.compareTo(BigDecimal.ZERO) <= 0) {
                return original.setScale(2, RoundingMode.HALF_UP);
            }
            BigDecimal result = original.subtract(subtract);
            result = result.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : result;
            return result.setScale(2, RoundingMode.HALF_UP);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("减去红包金额时出现错误: " + e.getMessage());
        }
    }



    // 计算套装折扣率：
    private BigDecimal calculatePackageDiscountRate(BigDecimal livePrice, BigDecimal retailTotalPrice) {
        return livePrice.divide(retailTotalPrice, 4, RoundingMode.HALF_UP);
    }

    // 计算税后收入
    private BigDecimal calculateAfterTaxIncome(BigDecimal price, BigDecimal taxRate) {
        return price.divide(taxRate.add(BigDecimal.ONE), 4, RoundingMode.HALF_UP);
    }


    /**
     * 根据机制ID查询活动详情
     * @param mechanismId
     * @return
     */
    @Override
    public List<PriceMechanismActivity> selectActDetailByMechanismId(String mechanismId) {
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        return priceMechanismActivityList;
    }

    /**
     * 根据活动ID查询活动商品列表
     * @param actId
     * @return
     */
    @Override
    public List<PriceMechanismActivityMaterial> selectMaterialByActId(String actId,String promotionLevelName) {
        List<PriceMechanismActivityMaterial> materials = priceMechanismActivityMaterialMapper.selectDetail(actId, promotionLevelName);
        return materials;
    }


    @Override
    public Integer selectMaxIdToday() {

        Integer maxId = priceMechanismActivityMapper.selectMaxIdToday();
        maxId = maxId + 1;

//        SequenceGenerator.getSequence().set(maxId);

//        System.err.println(SequenceGenerator.getNextSequenceId());
        return maxId;
    }

    public Map<String, Object> grossMargin(MLLDto dto){
        String jsonString = JSON.toJSONString(dto);
        Map<String, Object> result = calculationServiceUtils.grossMargin(jsonString);
        return result;
    }


}