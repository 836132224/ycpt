package com.ruoyi.pricecontractson.service.impl;

import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.mapper.PriceContractApplicationSonMapper;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 合同价格申请子Service业务层处理
 * 
 * @author 殷瑜泰
 * @date 2025-10-16
 */
@Service
public class PriceContractApplicationSonServiceImpl implements IPriceContractApplicationSonService 
{
    @Autowired
    private PriceContractApplicationSonMapper priceContractApplicationSonMapper;

    /**
     * 查询合同价格申请子
     * 
     * @param id 合同价格申请子主键
     * @return 合同价格申请子
     */
    @Override
    public PriceContractApplicationSon selectPriceContractApplicationSonById(Long id)
    {
        return priceContractApplicationSonMapper.selectPriceContractApplicationSonById(id);
    }

    /**
     * 查询合同价格申请子列表
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 合同价格申请子
     */
    @Override
    public List<PriceContractApplicationSon> selectPriceContractApplicationSonList(PriceContractApplicationSon priceContractApplicationSon)
    {
        return priceContractApplicationSonMapper.selectPriceContractApplicationSonList(priceContractApplicationSon);
    }

    /**
     * 新增合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    @Override
    public int insertPriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon)
    {
        // 设置创建人和创建时间
        priceContractApplicationSon.setCreateBy(SecurityUtils.getUsername());
        priceContractApplicationSon.setCreateTime(DateUtils.getNowDate());

        // 设置更新人和更新时间
        priceContractApplicationSon.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationSon.setUpdateTime(DateUtils.getNowDate());

        //设置主键ID
        if (priceContractApplicationSon.getId() == null || priceContractApplicationSon.getId().equals(0L)) {
            priceContractApplicationSon.setId(IdUtil.getSnowflakeNextId());
        }

        //插入合同价格申请子信息 -- 机制明细
        return priceContractApplicationSonMapper.insertPriceContractApplicationSon(priceContractApplicationSon);
    }

    /**
     * 修改合同价格申请子
     * 
     * @param priceContractApplicationSon 合同价格申请子
     * @return 结果
     */
    @Override
    public int updatePriceContractApplicationSon(PriceContractApplicationSon priceContractApplicationSon)
    {
        priceContractApplicationSon.setUpdateBy(SecurityUtils.getUsername());
        priceContractApplicationSon.setUpdateTime(DateUtils.getNowDate());
        return priceContractApplicationSonMapper.updatePriceContractApplicationSon(priceContractApplicationSon);
    }

    /**
     * 批量删除合同价格申请子
     * 
     * @param ids 需要删除的合同价格申请子主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationSonByIds(Long[] ids)
    {
        return priceContractApplicationSonMapper.deletePriceContractApplicationSonByIds(ids);
    }

    /**
     * 删除合同价格申请子信息
     * 
     * @param id 合同价格申请子主键
     * @return 结果
     */
    @Override
    public int deletePriceContractApplicationSonById(Long id)
    {
        return priceContractApplicationSonMapper.deletePriceContractApplicationSonById(id);
    }

    @Override
    public List<PriceContractApplicationSon> selectByMainId(Long id) {
       return priceContractApplicationSonMapper.selectByMainId(id);
    }
}
