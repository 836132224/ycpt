package com.ruoyi.pricemechanismfillingmain.service.impl;


import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMaterialMapper;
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
    public List<PriceMechanismActivity> selectPriceMechanismActivityByMechanismId(String mechanismId) {
        //根据机制id获取机制活动列表
        List<PriceMechanismActivity> priceMechanismActivityList = priceMechanismActivityMapper.selectPriceMechanismActivityByMechanismId(mechanismId);
        List<PriceMechanismActivity> activityList = new ArrayList<>();
        for (PriceMechanismActivity priceMechanismActivity : priceMechanismActivityList) {
            String id = priceMechanismActivity.getId();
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

            activityList.add(priceMechanismActivity);
        }
        return activityList;
    }
}
