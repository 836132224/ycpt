package com.ruoyi.pricecontractgrandson.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontractgrandson.domain.PriceContractApplicationGrandson;
import com.ruoyi.pricecontractgrandson.mapper.PriceContractApplicationGrandsonMapper;
import com.ruoyi.pricecontractgrandson.service.IPriceContractApplicationGrandsonService;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.ruoyi.common.utils.PageUtils.startPage;

/**
 * 合同价格申请商品明细Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-10-20
 */
@Service
public class PriceContractApplicationGrandsonServiceImpl implements IPriceContractApplicationGrandsonService 
{
    @Autowired
    private PriceContractApplicationGrandsonMapper priceContractApplicationGrandsonMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 查询合同价格申请商品明细
     * 
     * @param id 合同价格申请商品明细主键
     * @return 合同价格申请商品明细
     */
    @Override
    public PriceContractApplicationGrandson selectPriceContractApplicationGrandsonById(Long id)
    {
        return priceContractApplicationGrandsonMapper.selectPriceContractApplicationGrandsonById(id);
    }

    /**
     * 查询合同价格申请商品明细列表
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 合同价格申请商品明细
     */
    @Override
    public List<PriceContractApplicationGrandson> selectPriceContractApplicationGrandsonList(PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        return priceContractApplicationGrandsonMapper.selectPriceContractApplicationGrandsonList(priceContractApplicationGrandson);
    }

    /**
     * 新增合同价格申请商品明细
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 结果
     */
    @Override
    public int insertPriceContractApplicationGrandson(PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        // 设置创建人和创建时间
        priceContractApplicationGrandson.setCreateBy(SecurityUtils.getUsername());
        priceContractApplicationGrandson.setCreateTime(DateUtils.getNowDate());
        // 设置更新人和更新时间
        priceContractApplicationGrandson.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationGrandson.setUpdateTime(DateUtils.getNowDate());

        if (priceContractApplicationGrandson.getId() == null || priceContractApplicationGrandson.getId().equals(0L)) {
            priceContractApplicationGrandson.setId(IdUtil.getSnowflakeNextId());
        }

        return priceContractApplicationGrandsonMapper.insertPriceContractApplicationGrandson(priceContractApplicationGrandson);
    }

    /**
     * 修改合同价格申请商品明细
     * 
     * @param priceContractApplicationGrandson 合同价格申请商品明细
     * @return 结果
     */
    @Override
    public int updatePriceContractApplicationGrandson(PriceContractApplicationGrandson priceContractApplicationGrandson)
    {
        // 设置更新人和更新时间
        priceContractApplicationGrandson.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationGrandson.setUpdateTime(DateUtils.getNowDate());

        return priceContractApplicationGrandsonMapper.updatePriceContractApplicationGrandson(priceContractApplicationGrandson);
    }

    /**
     * 批量删除合同价格申请商品明细
     * 
     * @param ids 需要删除的合同价格申请商品明细主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationGrandsonByIds(Long[] ids)
    {
        return priceContractApplicationGrandsonMapper.deletePriceContractApplicationGrandsonByIds(ids);
    }

    /**
     * 删除合同价格申请商品明细信息
     * 
     * @param id 合同价格申请商品明细主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationGrandsonById(Long id)
    {
        return priceContractApplicationGrandsonMapper.deletePriceContractApplicationGrandsonById(id);
    }

    @Override
    public int deletePriceContractApplicationGrandsonBySonId(Long sonId) {
        return priceContractApplicationGrandsonMapper.deletePriceContractApplicationGrandsonBySonId(sonId);
    }

    @Override
    public int deletePriceContractApplicationGrandsonByParentId(Long parentId) {
        return priceContractApplicationGrandsonMapper.deletePriceContractApplicationGrandsonByParentId(parentId);
    }

    @Override
    public List<PriceContractApplicationGrandson> selectdetailList(PriceContractApplicationGrandson priceContractApplicationGrandson) {
        return priceContractApplicationGrandsonMapper.selectdetailList(priceContractApplicationGrandson);
    }

    @Override
    public List<PriceContractApplicationGrandson> selectBySonIdsAndNature(List<Long> sonIds, String productNature) {
        return priceContractApplicationGrandsonMapper.selectBySonIdsAndNature(sonIds, productNature);
    }

    @Override
    public List<Long> selectSonIdList(PriceContractApplicationGrandson queryParam) {
        return priceContractApplicationGrandsonMapper.selectSonIdList(queryParam);
    }

    @Override
    public List<PriceContractApplicationGrandson> selectBySonIdBatch(List<PriceContractApplicationGrandson> queryResult) {
        return priceContractApplicationGrandsonMapper.selectBySonIdBatch(queryResult);
    }
}
