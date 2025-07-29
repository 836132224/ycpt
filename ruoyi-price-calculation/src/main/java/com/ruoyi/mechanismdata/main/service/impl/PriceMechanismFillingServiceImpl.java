package com.ruoyi.mechanismdata.main.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.mechanismdata.main.service.IPriceMechanismFillingService;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 【请填写功能名称】Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-04-24
 */
@Service
public class PriceMechanismFillingServiceImpl implements IPriceMechanismFillingService
{
    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    @Override
    public PriceMechanismFillingMain selectPriceMechanismFillingMainById(String id)
    {
        return priceMechanismFillingMainMapper.selectPriceMechanismFillingMainById(id);
    }

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 【请填写功能名称】
     */
    @Override
    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain)
    {
        return priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
    }

    /**
     * 新增【请填写功能名称】
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int insertPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain)
    {
        priceMechanismFillingMain.setCreateTime(DateUtils.getNowDate());
        return priceMechanismFillingMainMapper.insertPriceMechanismFillingMain(priceMechanismFillingMain);
    }

    /**
     * 修改【请填写功能名称】
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 结果
     */
    @Override
    public int updatePriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain)
    {
        priceMechanismFillingMain.setUpdateTime(DateUtils.getNowDate());
        return priceMechanismFillingMainMapper.updatePriceMechanismFillingMain(priceMechanismFillingMain);
    }

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deletePriceMechanismFillingMainByIds(Long[] ids)
    {
        return priceMechanismFillingMainMapper.deletePriceMechanismFillingMainByIds(ids);
    }

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    @Override
    public int deletePriceMechanismFillingMainById(Long id)
    {
        return priceMechanismFillingMainMapper.deletePriceMechanismFillingMainById(id);
    }
}
