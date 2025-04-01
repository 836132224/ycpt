package com.ruoyi.pricemechanismfillingmain.service.impl;


import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismActivityMapper;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PriceMechanismActivityServiceImpl implements IPriceMechanismActivityService {

    @Autowired
    private PriceMechanismActivityMapper priceMechanismActivityMapper;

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
        return priceMechanismActivityMapper.selectPriceMechanismActivityById(id);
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
}
