package com.ruoyi.mechanismdata.main.service;

import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;

import java.util.List;
/**
 * 【请填写功能名称】Service接口
 * 
 * @author ruoyi
 * @date 2025-04-24
 */
public interface IPriceMechanismFillingService
{
    /**
     * 查询【请填写功能名称】
     * 
     * @param id 【请填写功能名称】主键
     * @return 【请填写功能名称】
     */
    public PriceMechanismFillingMain selectPriceMechanismFillingMainById(String id);

    /**
     * 查询【请填写功能名称】列表
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 【请填写功能名称】集合
     */
    public List<PriceMechanismFillingMain> selectPriceMechanismFillingMainList(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 新增【请填写功能名称】
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 结果
     */
    public int insertPriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 修改【请填写功能名称】
     * 
     * @param priceMechanismFillingMain 【请填写功能名称】
     * @return 结果
     */
    public int updatePriceMechanismFillingMain(PriceMechanismFillingMain priceMechanismFillingMain);

    /**
     * 批量删除【请填写功能名称】
     * 
     * @param ids 需要删除的【请填写功能名称】主键集合
     * @return 结果
     */
    public int deletePriceMechanismFillingMainByIds(Long[] ids);

    /**
     * 删除【请填写功能名称】信息
     * 
     * @param id 【请填写功能名称】主键
     * @return 结果
     */
    public int deletePriceMechanismFillingMainById(Long id);
}
