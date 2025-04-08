package com.ruoyi.pricemechanismfillingmain.service;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityDetails;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDetailsDto;

import java.util.List;

/**
 * 机制活动详情表Service接口
 * 
 * @author ruoyi
 * @date 2025-04-08
 */
public interface IPriceMechanismActivityDetailsService 
{
    /**
     * 查询机制活动详情表
     * 
     * @param id 机制活动详情表主键
     * @return 机制活动详情表
     */
    public PriceMechanismActivityDetails selectPriceMechanismActivityDetailsById(String id);

    /**
     * 查询机制活动详情表列表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 机制活动详情表集合
     */
    public List<PriceMechanismActivityDetails> selectPriceMechanismActivityDetailsList(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 新增机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    public int insertPriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 修改机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    public int updatePriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 批量删除机制活动详情表
     * 
     * @param ids 需要删除的机制活动详情表主键集合
     * @return 结果
     */
    public int deletePriceMechanismActivityDetailsByIds(String[] ids);

    /**
     * 删除机制活动详情表信息
     * 
     * @param id 机制活动详情表主键
     * @return 结果
     */
    public int deletePriceMechanismActivityDetailsById(String id);

    /**
     * 批量插入机制活动详情表
     * @param priceMechanismActivityDetails
     * @return
     */
    String insertActivityDetails(PriceMechanismActivityDetailsDto priceMechanismActivityDetails);

    PriceMechanismActivityDetailsDto selectByActivityId(String activityId);
}
