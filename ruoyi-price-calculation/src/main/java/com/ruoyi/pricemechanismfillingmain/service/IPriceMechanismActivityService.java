package com.ruoyi.pricemechanismfillingmain.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityMaterial;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismActivityDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingDto;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;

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


    public List<PriceMechanismActivity> calculatePriceMechanismActivity(PriceMechanismFillingRequestDto requestDto) throws JsonProcessingException;


    /**
     * 获取计算结果数据
     * @param priceMechanismFillingRequestDto
     * @return
     */
    AjaxResult selectPriceMechanismActivity(PriceMechanismFillingRequestDto priceMechanismFillingRequestDto) throws JsonProcessingException;

    /**
     * 根据机制id获取活动详情
     * @param mechanismId
     * @return
     */
    List<PriceMechanismActivity> selectActDetailByMechanismId(String mechanismId);

    /**
     * 根据活动id获取活动商品
     * @param actId
     * @return
     */
    List<PriceMechanismActivityMaterial> selectMaterialByActId(String actId,String promotionLevelName);

    Integer selectMaxIdToday();

}
