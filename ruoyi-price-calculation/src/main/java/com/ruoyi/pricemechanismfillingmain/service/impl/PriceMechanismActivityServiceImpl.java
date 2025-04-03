package com.ruoyi.pricemechanismfillingmain.service.impl;


import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class PriceMechanismActivityServiceImpl implements IPriceMechanismActivityService {

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

    @Autowired
    private PriceMechanismActivityMaterialMapper priceMechanismActivityMaterialMapper;
    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    /**
     * 查询机制活动列表
     *
     * @param priceMechanismActivity 机制活动
     * @return 机制活动集合
     */
    @Override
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
    public AjaxResult selectPriceMechanismActivityByMechanismId(String mechanismId, String type) {
        // 根据机制ID获取机制主数据
        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(mechanismId);
        // 如果机制主数据不存在，返回错误信息
        if (priceMechanismFillingMain == null) {
            return AjaxResult.error("机制主数据不存在");
        }

        // 获取机制类型
        Integer mechanismType = priceMechanismFillingMain.getMechanismType();
        // 根据机制ID获取机制活动列表
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        // 如果机制活动列表不存在或为空，返回错误信息
        if (priceMechanismActivityList == null || priceMechanismActivityList.isEmpty()) {
            return AjaxResult.error("机制活动数据不存在");
        }

        // 初始化活动列表
        List<PriceMechanismActivity> activityList = new ArrayList<>();
        // 遍历每个机制活动
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            // 获取机制活动ID
            String id = priceMechanismActivity.getId();
            // 根据机制活动ID获取机制商品列表
            List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
            // 如果机制商品列表不存在或为空，返回错误信息
            if (priceMechanismActivityMaterialList == null || priceMechanismActivityMaterialList.isEmpty()) {
                return AjaxResult.error("机制商品数据不存在");
            }

            // 计算零售总价
            BigDecimal retailTotalPriceSum = calculateRetailTotalPrice(priceMechanismActivityMaterialList);

            // 获取机制页面标价和直播价
            BigDecimal pagePrice = priceMechanismActivity.getPagePrice();
            BigDecimal livePrice = priceMechanismActivity.getLivePrice();

            // 判断零售总价是否和页面标价相等
            boolean isRetailTotalPriceEqualPagePrice = comparePrices(retailTotalPriceSum, pagePrice);
            // 判断零售总价是否和直播价相等
            boolean isRetailTotalPriceEqualLivePrice = comparePrices(retailTotalPriceSum, livePrice);

            // 根据机制类型和活动类型进行不同的处理
            if ((mechanismType == 0 && type.equals("0")) || (mechanismType == 1 && type.equals("0"))) {
                // 如果零售总价和直播价不相等，返回错误信息
                if (!isRetailTotalPriceEqualLivePrice) {
                    String msg = "机制名称为" + priceMechanismActivity.getActivityName() + "零售总价和直播价不符合，请检查";
                    return AjaxResult.error(msg);
                }
                // 处理带有促销活动的机制活动
                processActivityWithPromotions(priceMechanismActivity, retailTotalPriceSum, livePrice);
            } else if ((mechanismType == 0 && type.equals("1")) || (mechanismType == 1 && type.equals("1"))) {
                // 如果零售总价和页面标价不相等，返回错误信息
                if (!isRetailTotalPriceEqualPagePrice) {
                    String msg = "机制名称为" + priceMechanismActivity.getActivityName() + "零售总价和页面价不符合，请检查";
                    return AjaxResult.error(msg);
                }
                // 处理无促销活动的机制活动
                processActivityWithoutPromotions(priceMechanismActivity, retailTotalPriceSum, livePrice);
            } else {
                // 如果机制类型和活动类型不匹配，返回错误信息
                return AjaxResult.error("业务异常,请联系技术人员");
            }

            // 将处理后的机制活动添加到活动列表中
            activityList.add(priceMechanismActivity);
        }

        // 返回成功结果，包含处理后的机制活动列表
        return AjaxResult.success(activityList);
    }

    /**
     * 计算零售总价
     *
     * @param priceMechanismActivityMaterialList 机制商品列表
     * @return 零售总价
     */
    private BigDecimal calculateRetailTotalPrice(List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList) {
        BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
        // 遍历每个机制商品
        for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
            // 获取机制商品零售总价
            BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
            // 如果零售总价不为null，则累加到零售总价和中
            if (retailTotalPrice != null) {
                retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice);
            }
        }
        return retailTotalPriceSum;
    }

    /**
     * 比较两个价格是否相等
     *
     * @param price1 第一个价格
     * @param price2 第二个价格
     * @return 如果价格相等返回true，否则返回false
     */
    private boolean comparePrices(BigDecimal price1, BigDecimal price2) {
        // 如果任一价格为null，则返回false
        if (price1 == null || price2 == null) {
            return false;
        }
        // 比较两个价格是否相等
        return price1.compareTo(price2) == 0;
    }

    /**
     * 处理带有促销活动的机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @param retailTotalPriceSum 零售总价
     * @param livePrice 直播价
     */
    private void processActivityWithPromotions(PriceMechanismActivity priceMechanismActivity, BigDecimal retailTotalPriceSum, BigDecimal livePrice) {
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
        BigDecimal packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);

        // 7. 顾客最低到手价
        BigDecimal minPurchasePrice = finalPrice;

        // 8. 直播价税后收入
        BigDecimal liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

        // 9. 直播价最终评定结果
        String liveFinalEvaluationResult = liveStreamingRevenueAfterTax.compareTo(priceMechanismActivity.getLowestPostTaxIncome()) >= 0 ? "通过" : "不通过";

        // 10. 最低价税后收入
        BigDecimal lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

        // 11. 最低价最终评定结果
        String lowestFinalEvaluationResult = lowestPostTaxIncome.compareTo(priceMechanismActivity.getLowestPostTaxIncome()) >= 0 ? "通过" : "不通过";

        // 设置计算后的值到 priceMechanismActivity 对象中
        priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
        priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
        priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
        priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
        priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
        priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
    }

    /**
     * 处理无促销活动的机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @param retailTotalPriceSum 零售总价
     * @param livePrice 直播价
     */
    private void processActivityWithoutPromotions(PriceMechanismActivity priceMechanismActivity, BigDecimal retailTotalPriceSum, BigDecimal livePrice) {
        // 套装折扣率
        BigDecimal packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);

        // 顾客最低到手价
        BigDecimal minPurchasePrice = livePrice;

        // 定义税率
        BigDecimal taxRate = new BigDecimal("0.13");

        // 8. 直播价税后收入
        BigDecimal liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

        // 9. 直播价最终评定结果
        String liveFinalEvaluationResult = liveStreamingRevenueAfterTax.compareTo(priceMechanismActivity.getLowestPostTaxIncome()) >= 0 ? "通过" : "不通过";

        // 10. 最低价税后收入
        BigDecimal lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);

        // 11. 最低价最终评定结果
        String lowestFinalEvaluationResult = lowestPostTaxIncome.compareTo(priceMechanismActivity.getLowestPostTaxIncome()) >= 0 ? "通过" : "不通过";

        // 设置计算后的值到 priceMechanismActivity 对象中
        priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
        priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
        priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
        priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
        priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
        priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
    }



//    /**
//     * 获取达播填写页面返回数据（原始版）
//     * @param mechanismId mechanismId
//     * @param type
//     * @return
//     */
//    @Override
//    public AjaxResult selectPriceMechanismActivityByMechanismId(String mechanismId, String type) {
//        PriceMechanismFillingMain priceMechanismFillingMain = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(mechanismId);
//        Integer mechanismType = priceMechanismFillingMain.getMechanismType();
//        if (mechanismType == 0 && type.equals("0")) {
//            List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
//            List<PriceMechanismActivity> activityList = new ArrayList<>();
//            for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
//                String id = priceMechanismActivity.getId();
//                // 根据机制id获取机制商品列表
//                List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
//                // 零售总价
//                BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
//                for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
//                    // 获取机制商品零售总价
//                    BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
//                    if (retailTotalPrice != null) {
//                        retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice); // 累加零售总价
//                    }
//                }
//
//                // 获取机制直播价（当前最近价）
//                BigDecimal livePrice = priceMechanismActivity.getLivePrice();
//                // 跨店满
//                BigDecimal activityCrossStoreFull = priceMechanismActivity.getActivityCrossStoreFull();
//                // 跨店减
//                BigDecimal activityCrossStoreReduction = priceMechanismActivity.getActivityCrossStoreReduction();
//                // 优惠券
//                BigDecimal activityCoupon = priceMechanismActivity.getActivityCoupon();
//                // 红包
//                BigDecimal activityRedEnvelope = priceMechanismActivity.getActivityRedEnvelope();
//                // 充值购物金
//                BigDecimal activityShoppingGoldRecharge = priceMechanismActivity.getActivityShoppingGoldRecharge();
//                // 所得购物金
//                BigDecimal activityShoppingGoldEarned = priceMechanismActivity.getActivityShoppingGoldEarned();
//                // 是否为88VIP（0是88vip,1不是88vip），88vip在之前价格基础上再打95折
//                Integer has88vip = priceMechanismActivity.getHas88vip();
//                // 套装折扣率
//                BigDecimal packageDiscountRate = priceMechanismActivity.getPackageDiscountRate();
//                // 顾客最低到手价
//                BigDecimal minPurchasePrice = priceMechanismActivity.getMinPurchasePrice();
//                // 直播价税后收入
//                BigDecimal liveStreamingRevenueAfterTax = priceMechanismActivity.getLiveStreamingRevenueAfterTax();
//                // 直播价最终评定结果
//                String liveFinalEvaluationResult = priceMechanismActivity.getLiveFinalEvaluationResult();
//                // 最低价税后收入
//                BigDecimal lowestPostTaxIncome = priceMechanismActivity.getLowestPostTaxIncome();
//                // 最低价最终评定结果
//                String lowestFinalEvaluationResult = priceMechanismActivity.getLowestFinalEvaluationResult();
//
//                // 定义税率
//                BigDecimal taxRate = new BigDecimal("0.13");
//
//                // 1. 满减
//                BigDecimal maxFullReduction = BigDecimal.ZERO;
//                if (activityCrossStoreFull != null && activityCrossStoreFull.compareTo(BigDecimal.ZERO) > 0 && activityCrossStoreReduction != null) {
//                    BigDecimal fullReduction = livePrice.divide(activityCrossStoreFull, 0, BigDecimal.ROUND_DOWN).multiply(activityCrossStoreReduction);
//                    maxFullReduction = fullReduction;
//                }
//
//                BigDecimal priceAfterFullReduction = livePrice.subtract(maxFullReduction);
//
//                // 2. 优惠券
//                BigDecimal priceAfterCoupons = priceAfterFullReduction;
//                if (activityCoupon != null) {
//                    priceAfterCoupons = priceAfterCoupons.subtract(activityCoupon);
//                    if (priceAfterCoupons.compareTo(BigDecimal.ZERO) < 0) {
//                        priceAfterCoupons = BigDecimal.ZERO;
//                    }
//                }
//
//                // 3. 折扣
//                BigDecimal priceAfterDiscount = priceAfterCoupons;
//                if (has88vip != null && has88vip == 0) { // 88VIP
//                    priceAfterDiscount = priceAfterDiscount.multiply(new BigDecimal("0.95"));
//                }
//
//                // 4. 购物金
//                BigDecimal maxShoppingGold = BigDecimal.ZERO;
//                if (activityShoppingGoldRecharge != null) {
//                    maxShoppingGold = activityShoppingGoldRecharge;
//                }
//                if (activityShoppingGoldEarned != null && activityShoppingGoldEarned.compareTo(maxShoppingGold) > 0) {
//                    maxShoppingGold = activityShoppingGoldEarned;
//                }
//
//                BigDecimal priceAfterShoppingGold = priceAfterDiscount.subtract(maxShoppingGold);
//                if (priceAfterShoppingGold.compareTo(BigDecimal.ZERO) < 0) {
//                    priceAfterShoppingGold = BigDecimal.ZERO;
//                }
//
//                // 5. 红包
//                BigDecimal finalPrice = priceAfterShoppingGold;
//                if (activityRedEnvelope != null) {
//                    finalPrice = priceAfterShoppingGold.subtract(activityRedEnvelope);
//                    if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
//                        finalPrice = BigDecimal.ZERO;
//                    }
//                }
//
//                // 6. 套装折扣率
//                packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);
//
//                // 7. 顾客最低到手价
//                minPurchasePrice = finalPrice;
//
//                // 8. 直播价税后收入
//                liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                // 9. 直播价最终评定结果
//                if (liveStreamingRevenueAfterTax.compareTo(lowestPostTaxIncome) >= 0) {
//                    liveFinalEvaluationResult = "通过";
//                } else {
//                    liveFinalEvaluationResult = "不通过";
//                }
//
//                // 10. 最低价税后收入
//                lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                // 11. 最低价最终评定结果
//                if (lowestPostTaxIncome.compareTo(lowestPostTaxIncome) >= 0) {
//                    lowestFinalEvaluationResult = "通过";
//                } else {
//                    lowestFinalEvaluationResult = "不通过";
//                }
//
//                // 设置计算后的值到 priceMechanismActivity 对象中
//                priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
//                priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
//                priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
//                priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
//                priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
//                priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
//
//                activityList.add(priceMechanismActivity);
//                return AjaxResult.success(activityList);
//            }
//
//
//        }
//        //达播无活动
//        else if (mechanismType == 0 && type.equals("1")) {
//            List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
//            List<PriceMechanismActivity> activityList = new ArrayList<>();
//            for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
//                String id = priceMechanismActivity.getId();
//                // 根据机制id获取机制商品列表
//                List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
//                // 零售总价
//                BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
//                for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
//                    // 获取机制商品零售总价
//                    BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
//                    if (retailTotalPrice != null) {
//                        retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice); // 累加零售总价
//                    }
//                }
//
//                // 获取机制页面标价
//                BigDecimal pagePrice = priceMechanismActivity.getPagePrice();
//                // 获取机制直播价（当前最低价）
//                BigDecimal livePrice = priceMechanismActivity.getLivePrice();
//                if (livePrice.compareTo(pagePrice) == 0) {
//                    // 套装折扣率
//                    BigDecimal packageDiscountRate = priceMechanismActivity.getPackageDiscountRate();
//                    // 顾客最低到手价
//                    BigDecimal minPurchasePrice = pagePrice;
//                    // 直播价税后收入
//                    BigDecimal liveStreamingRevenueAfterTax = priceMechanismActivity.getLiveStreamingRevenueAfterTax();
//                    // 直播价最终评定结果
//                    String liveFinalEvaluationResult = priceMechanismActivity.getLiveFinalEvaluationResult();
//                    // 最低价税后收入
//                    BigDecimal lowestPostTaxIncome = priceMechanismActivity.getLowestPostTaxIncome();
//                    // 最低价最终评定结果
//                    String lowestFinalEvaluationResult = priceMechanismActivity.getLowestFinalEvaluationResult();
//
//                    // 定义税率
//                    BigDecimal taxRate = new BigDecimal("0.13");
//
//                    // 6. 套装折扣率
//                    packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 8. 直播价税后收入
//                    liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 9. 直播价最终评定结果
//                    if (liveStreamingRevenueAfterTax.compareTo(lowestPostTaxIncome) >= 0) {
//                        liveFinalEvaluationResult = "通过";
//                    } else {
//                        liveFinalEvaluationResult = "不通过";
//                    }
//
//                    // 10. 最低价税后收入
//                    lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 11. 最低价最终评定结果
//                    if (lowestPostTaxIncome.compareTo(lowestPostTaxIncome) >= 0) {
//                        lowestFinalEvaluationResult = "通过";
//                    } else {
//                        lowestFinalEvaluationResult = "不通过";
//                    }
//
//                    // 设置计算后的值到 priceMechanismActivity 对象中
//                    priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
//                    priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
//                    priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
//                    priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
//                    priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
//                    priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
//
//                    activityList.add(priceMechanismActivity);
//                    return AjaxResult.success(activityList);
//                }else{
//                    String msg = "机制名称为"+priceMechanismActivity.getActivityName()+"页面价和顾客到手价不符合，并没有参加任何活动，请检查";
//                    return AjaxResult.error(msg);
//                }
//            }
//        }
//        //自播有活动
//        else if(mechanismType == 1 && type.equals("0")){
//            List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
//            List<PriceMechanismActivity> activityList = new ArrayList<>();
//            for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
//                String id = priceMechanismActivity.getId();
//                // 根据机制id获取机制商品列表
//                List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
//                // 零售总价
//                BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
//                for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
//                    // 获取机制商品零售总价
//                    BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
//                    if (retailTotalPrice != null) {
//                        retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice); // 累加零售总价
//                    }
//                }
//
//                // 获取机制直播价（当前最近价）
//                BigDecimal livePrice = priceMechanismActivity.getLivePrice();
//                // 跨店满
//                BigDecimal activityCrossStoreFull = priceMechanismActivity.getActivityCrossStoreFull();
//                // 跨店减
//                BigDecimal activityCrossStoreReduction = priceMechanismActivity.getActivityCrossStoreReduction();
//                // 优惠券
//                BigDecimal activityCoupon = priceMechanismActivity.getActivityCoupon();
//                // 红包
//                BigDecimal activityRedEnvelope = priceMechanismActivity.getActivityRedEnvelope();
//                // 充值购物金
//                BigDecimal activityShoppingGoldRecharge = priceMechanismActivity.getActivityShoppingGoldRecharge();
//                // 所得购物金
//                BigDecimal activityShoppingGoldEarned = priceMechanismActivity.getActivityShoppingGoldEarned();
//                // 是否为88VIP（0是88vip,1不是88vip），88vip在之前价格基础上再打95折
//                Integer has88vip = priceMechanismActivity.getHas88vip();
//                // 套装折扣率
//                BigDecimal packageDiscountRate = priceMechanismActivity.getPackageDiscountRate();
//                // 顾客最低到手价
//                BigDecimal minPurchasePrice = priceMechanismActivity.getMinPurchasePrice();
//                // 直播价税后收入
//                BigDecimal liveStreamingRevenueAfterTax = priceMechanismActivity.getLiveStreamingRevenueAfterTax();
//                // 直播价最终评定结果
//                String liveFinalEvaluationResult = priceMechanismActivity.getLiveFinalEvaluationResult();
//                // 最低价税后收入
//                BigDecimal lowestPostTaxIncome = priceMechanismActivity.getLowestPostTaxIncome();
//                // 最低价最终评定结果
//                String lowestFinalEvaluationResult = priceMechanismActivity.getLowestFinalEvaluationResult();
//
//                // 定义税率
//                BigDecimal taxRate = new BigDecimal("0.13");
//
//                // 1. 满减
//                BigDecimal maxFullReduction = BigDecimal.ZERO;
//                if (activityCrossStoreFull != null && activityCrossStoreFull.compareTo(BigDecimal.ZERO) > 0 && activityCrossStoreReduction != null) {
//                    BigDecimal fullReduction = livePrice.divide(activityCrossStoreFull, 0, BigDecimal.ROUND_DOWN).multiply(activityCrossStoreReduction);
//                    maxFullReduction = fullReduction;
//                }
//
//                BigDecimal priceAfterFullReduction = livePrice.subtract(maxFullReduction);
//
//                // 2. 优惠券
//                BigDecimal priceAfterCoupons = priceAfterFullReduction;
//                if (activityCoupon != null) {
//                    priceAfterCoupons = priceAfterCoupons.subtract(activityCoupon);
//                    if (priceAfterCoupons.compareTo(BigDecimal.ZERO) < 0) {
//                        priceAfterCoupons = BigDecimal.ZERO;
//                    }
//                }
//
//                // 3. 折扣
//                BigDecimal priceAfterDiscount = priceAfterCoupons;
//                if (has88vip != null && has88vip == 0) { // 88VIP
//                    priceAfterDiscount = priceAfterDiscount.multiply(new BigDecimal("0.95"));
//                }
//
//                // 4. 购物金
//                BigDecimal maxShoppingGold = BigDecimal.ZERO;
//                if (activityShoppingGoldRecharge != null) {
//                    maxShoppingGold = activityShoppingGoldRecharge;
//                }
//                if (activityShoppingGoldEarned != null && activityShoppingGoldEarned.compareTo(maxShoppingGold) > 0) {
//                    maxShoppingGold = activityShoppingGoldEarned;
//                }
//
//                BigDecimal priceAfterShoppingGold = priceAfterDiscount.subtract(maxShoppingGold);
//                if (priceAfterShoppingGold.compareTo(BigDecimal.ZERO) < 0) {
//                    priceAfterShoppingGold = BigDecimal.ZERO;
//                }
//
//                // 5. 红包
//                BigDecimal finalPrice = priceAfterShoppingGold;
//                if (activityRedEnvelope != null) {
//                    finalPrice = priceAfterShoppingGold.subtract(activityRedEnvelope);
//                    if (finalPrice.compareTo(BigDecimal.ZERO) < 0) {
//                        finalPrice = BigDecimal.ZERO;
//                    }
//                }
//
//                // 6. 套装折扣率
//                packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);
//
//                // 7. 顾客最低到手价
//                minPurchasePrice = finalPrice;
//
//                // 8. 直播价税后收入
//                liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                // 9. 直播价最终评定结果
//                if (liveStreamingRevenueAfterTax.compareTo(lowestPostTaxIncome) >= 0) {
//                    liveFinalEvaluationResult = "通过";
//                } else {
//                    liveFinalEvaluationResult = "不通过";
//                }
//
//                // 10. 最低价税后收入
//                lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                // 11. 最低价最终评定结果
//                if (lowestPostTaxIncome.compareTo(lowestPostTaxIncome) >= 0) {
//                    lowestFinalEvaluationResult = "通过";
//                } else {
//                    lowestFinalEvaluationResult = "不通过";
//                }
//
//                // 设置计算后的值到 priceMechanismActivity 对象中
//                priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
//                priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
//                priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
//                priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
//                priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
//                priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
//
//                activityList.add(priceMechanismActivity);
//                return AjaxResult.success(activityList);
//            }
//        }
//        //自播无活动
//        else if(mechanismType == 1 && type.equals("1")){
//            List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
//            List<PriceMechanismActivity> activityList = new ArrayList<>();
//            for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
//                String id = priceMechanismActivity.getId();
//                // 根据机制id获取机制商品列表
//                List<PriceMechanismActivityMaterial> priceMechanismActivityMaterialList = priceMechanismActivityMaterialMapper.selectByForeignKey(id);
//                // 零售总价
//                BigDecimal retailTotalPriceSum = BigDecimal.ZERO; // 初始化零售总价和为0
//                for (PriceMechanismActivityMaterial priceMechanismActivityMaterial : priceMechanismActivityMaterialList) {
//                    // 获取机制商品零售总价
//                    BigDecimal retailTotalPrice = priceMechanismActivityMaterial.getRetailTotalPrice();
//                    if (retailTotalPrice != null) {
//                        retailTotalPriceSum = retailTotalPriceSum.add(retailTotalPrice); // 累加零售总价
//                    }
//                }
//
//                // 获取机制页面标价
//                BigDecimal pagePrice = priceMechanismActivity.getPagePrice();
//                // 获取机制直播价（当前最低价）
//                BigDecimal livePrice = priceMechanismActivity.getLivePrice();
//                if (livePrice.compareTo(pagePrice) == 0) {
//                    // 套装折扣率
//                    BigDecimal packageDiscountRate = priceMechanismActivity.getPackageDiscountRate();
//                    // 顾客最低到手价
//                    BigDecimal minPurchasePrice = pagePrice;
//                    // 直播价税后收入
//                    BigDecimal liveStreamingRevenueAfterTax = priceMechanismActivity.getLiveStreamingRevenueAfterTax();
//                    // 直播价最终评定结果
//                    String liveFinalEvaluationResult = priceMechanismActivity.getLiveFinalEvaluationResult();
//                    // 最低价税后收入
//                    BigDecimal lowestPostTaxIncome = priceMechanismActivity.getLowestPostTaxIncome();
//                    // 最低价最终评定结果
//                    String lowestFinalEvaluationResult = priceMechanismActivity.getLowestFinalEvaluationResult();
//
//                    // 定义税率
//                    BigDecimal taxRate = new BigDecimal("0.13");
//
//                    // 6. 套装折扣率
//                    packageDiscountRate = livePrice.divide(retailTotalPriceSum, 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 8. 直播价税后收入
//                    liveStreamingRevenueAfterTax = livePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 9. 直播价最终评定结果
//                    if (liveStreamingRevenueAfterTax.compareTo(lowestPostTaxIncome) >= 0) {
//                        liveFinalEvaluationResult = "通过";
//                    } else {
//                        liveFinalEvaluationResult = "不通过";
//                    }
//
//                    // 10. 最低价税后收入
//                    lowestPostTaxIncome = minPurchasePrice.divide(taxRate.add(BigDecimal.ONE), 4, BigDecimal.ROUND_HALF_UP);
//
//                    // 11. 最低价最终评定结果
//                    if (lowestPostTaxIncome.compareTo(lowestPostTaxIncome) >= 0) {
//                        lowestFinalEvaluationResult = "通过";
//                    } else {
//                        lowestFinalEvaluationResult = "不通过";
//                    }
//
//                    // 设置计算后的值到 priceMechanismActivity 对象中
//                    priceMechanismActivity.setPackageDiscountRate(packageDiscountRate);
//                    priceMechanismActivity.setMinPurchasePrice(minPurchasePrice);
//                    priceMechanismActivity.setLiveStreamingRevenueAfterTax(liveStreamingRevenueAfterTax);
//                    priceMechanismActivity.setLiveFinalEvaluationResult(liveFinalEvaluationResult);
//                    priceMechanismActivity.setLowestPostTaxIncome(lowestPostTaxIncome);
//                    priceMechanismActivity.setLowestFinalEvaluationResult(lowestFinalEvaluationResult);
//
//                    activityList.add(priceMechanismActivity);
//                    return AjaxResult.success(activityList);
//                }else{
//                    String msg = "机制名称为"+priceMechanismActivity.getActivityName()+"页面价和顾客到手价不符合，并没有参加任何活动，请检查";
//                    return AjaxResult.error(msg);
//                }
//            }
//        }
//        return AjaxResult.error("业务异常,请联系技术人员");
//    }




}
