package com.ruoyi.pricemechanismfillingmain.service.impl;

import java.math.BigDecimal;
import java.util.*;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityDetails;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDetailsDto;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityDetailsMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.method.P;
import org.springframework.stereotype.Service;


/**
 * 机制活动详情表Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-04-08
 */
@Service
public class PriceMechanismActivityDetailsServiceImpl implements IPriceMechanismActivityDetailsService
{
    @Autowired
    private PriceMechanismActivityDetailsMapper priceMechanismActivityDetailsMapper;

    /**
     * 查询机制活动详情表
     * 
     * @param id 机制活动详情表主键
     * @return 机制活动详情表
     */
    @Override
    public PriceMechanismActivityDetails selectPriceMechanismActivityDetailsById(String id)
    {
        return priceMechanismActivityDetailsMapper.selectPriceMechanismActivityDetailsById(id);
    }

    /**
     * 查询机制活动详情表列表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 机制活动详情表
     */
    @Override
    public List<PriceMechanismActivityDetails> selectPriceMechanismActivityDetailsList(PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        return priceMechanismActivityDetailsMapper.selectPriceMechanismActivityDetailsList(priceMechanismActivityDetails);
    }

    /**
     * 新增机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    @Override
    public int insertPriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        String id = UUID.randomUUID().toString().replace("-", "");
        priceMechanismActivityDetails.setId(id);
        priceMechanismActivityDetails.setCreateTime(DateUtils.getNowDate());
//        priceMechanismActivityDetails.setCreateBy(SecurityUtils.getUsername());
        return priceMechanismActivityDetailsMapper.insertPriceMechanismActivityDetails(priceMechanismActivityDetails);
    }

    /**
     * 修改机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    @Override
    public int updatePriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails)
    {
        priceMechanismActivityDetails.setUpdateTime(DateUtils.getNowDate());
        return priceMechanismActivityDetailsMapper.updatePriceMechanismActivityDetails(priceMechanismActivityDetails);
    }

    /**
     * 批量删除机制活动详情表
     * 
     * @param ids 需要删除的机制活动详情表主键
     * @return 结果
     */
    @Override
    public int deletePriceMechanismActivityDetailsByIds(String[] ids)
    {
        return priceMechanismActivityDetailsMapper.deletePriceMechanismActivityDetailsByIds(ids);
    }

    /**
     * 删除机制活动详情表信息
     * 
     * @param id 机制活动详情表主键
     * @return 结果
     */
    @Override
    public int deletePriceMechanismActivityDetailsById(String id)
    {
        return priceMechanismActivityDetailsMapper.deletePriceMechanismActivityDetailsById(id);
    }

    /**
     * 插入机制活动详情表
     *
     * @param priceMechanismActivityDetailsDto 机制活动详情表
     * @return 结果
     */
    @Override
    public String insertActivityDetails(PriceMechanismActivityDetailsDto priceMechanismActivityDetailsDto) {
        // 机制活动id
        String activityId = priceMechanismActivityDetailsDto.getActivityId();
        PriceMechanismActivityDetailsDto activity = selectByActivityId(activityId);
        if(Objects.nonNull(activity)){
            int i = priceMechanismActivityDetailsMapper.deleteByActId(activityId);
        }
        // 88VIP活动详情
        Long has88Vip = priceMechanismActivityDetailsDto.getHas88Vip();

        // 跨店满减活动详情
        List<PriceMechanismActivityDetails> crossStoreList = priceMechanismActivityDetailsDto.getCrossStoreList();
        for (PriceMechanismActivityDetails crossStore : crossStoreList) {
            crossStore.setActivityId(activityId);
            crossStore.setHas88vip(has88Vip);
            insertPriceMechanismActivityDetails(crossStore);
        }

        // 优惠券活动详情
        List<PriceMechanismActivityDetails> couponList = priceMechanismActivityDetailsDto.getCouponList();
        for (PriceMechanismActivityDetails coupon : couponList) {
            coupon.setActivityId(activityId);
            coupon.setHas88vip(has88Vip);
            insertPriceMechanismActivityDetails(coupon);
        }

        // 红包活动详情
        List<PriceMechanismActivityDetails> redEnvelopeList = priceMechanismActivityDetailsDto.getRedEnvelopeList();
        for (PriceMechanismActivityDetails redEnvelope : redEnvelopeList) {
            redEnvelope.setActivityId(activityId);
            redEnvelope.setHas88vip(has88Vip);
            insertPriceMechanismActivityDetails(redEnvelope);
        }

        // 购物金活动详情
        List<PriceMechanismActivityDetails> shoppingGoldList = priceMechanismActivityDetailsDto.getShoppingGoldList();
        for (PriceMechanismActivityDetails shoppingGold : shoppingGoldList) {
            shoppingGold.setActivityId(activityId);
            shoppingGold.setHas88vip(has88Vip);
            insertPriceMechanismActivityDetails(shoppingGold);
        }
        return "数据插入成功";
    }

    /**
     * 活动优惠维护数据回显
     * @param activityId
     * @return
     */
    @Override
    public PriceMechanismActivityDetailsDto selectByActivityId(String activityId) {
        // 查询原始数据
        List<PriceMechanismActivityDetails> priceMechanismActivityDetails =
                priceMechanismActivityDetailsMapper.selectInfoById(activityId);

        // 初始化 DTO
        PriceMechanismActivityDetailsDto dto = new PriceMechanismActivityDetailsDto();
        dto.setActivityId(activityId);

        // 初始化分类列表
        List<PriceMechanismActivityDetails> crossStoreList = new ArrayList<>();
        List<PriceMechanismActivityDetails> couponList = new ArrayList<>();
        List<PriceMechanismActivityDetails> redEnvelopeList = new ArrayList<>();
        List<PriceMechanismActivityDetails> shoppingGoldList = new ArrayList<>();

        // 遍历并分类数据
        for (PriceMechanismActivityDetails detail : priceMechanismActivityDetails) {
            // 使用工具方法判断非零值
            if (isNonZero(detail.getActivityCrossStoreFull()) &&
                    isNonZero(detail.getActivityCrossStoreReduction())) {
                crossStoreList.add(detail);
            }
            if (isNonZero(detail.getActivityCoupon())) {
                couponList.add(detail);
            }
            if (isNonZero(detail.getActivityRedEnvelope())) {
                redEnvelopeList.add(detail);
            }
            if (isNonZero(detail.getActivityShoppingGoldRecharge()) &&
                    isNonZero(detail.getActivityShoppingGoldEarned())) {
                shoppingGoldList.add(detail);
            }
        }

        // 设置分类结果到 DTO
        dto.setCrossStoreList(crossStoreList);
        dto.setCouponList(couponList);
        dto.setRedEnvelopeList(redEnvelopeList);
        dto.setShoppingGoldList(shoppingGoldList);

        // 设置 has88Vip 标志（假设所有记录的 has88vip 相同）
        if (!priceMechanismActivityDetails.isEmpty()) {
            dto.setHas88Vip(priceMechanismActivityDetails.get(0).getHas88vip());
        }

        return dto;
    }

    /**
     * 判断 BigDecimal 是否非空且不等于零
     */
    public static boolean isNonZero(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) != 0;
    }
}
