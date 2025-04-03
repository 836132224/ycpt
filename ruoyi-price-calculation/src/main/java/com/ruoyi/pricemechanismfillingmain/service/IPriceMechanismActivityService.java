package com.ruoyi.pricemechanismfillingmain.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;

import java.util.List;

public interface IPriceMechanismActivityService {

    /**
     * 查询机制活动列表
     *
     * @param priceMechanismActivity 机制活动
     * @return 机制活动集合
     */
    List<PriceMechanismActivity> selectPriceMechanismActivityList(PriceMechanismActivity priceMechanismActivity);

    /**
     * 查询机制活动
     *
     * @param id 机制活动ID
     * @return 机制活动
     */
    PriceMechanismActivity selectPriceMechanismActivityById(String id);

    /**
     * 新增机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    int insertPriceMechanismActivity(PriceMechanismActivity priceMechanismActivity);

    /**
     * 修改机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    int updatePriceMechanismActivity(PriceMechanismActivity priceMechanismActivity);

    /**
     * 删除机制活动
     *
     * @param id 机制活动ID
     * @return 结果
     */
    int deletePriceMechanismActivityById(String id);

    /**
     * 批量删除机制活动
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    int deletePriceMechanismActivityByIds(String[] ids);

    /**
     * 根据 mechanismId 查询 mechanismActivity
     * @param mechanismId mechanismId
     * @return mechanismActivity
     */
    AjaxResult selectPriceMechanismActivityByMechanismId(String mechanismId, String type);
}
