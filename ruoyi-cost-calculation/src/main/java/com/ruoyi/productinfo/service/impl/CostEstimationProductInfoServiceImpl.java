package com.ruoyi.productinfo.service.impl;

import java.util.List;

import com.ruoyi.productinfo.domain.CostEstimationProductInfo;
import com.ruoyi.productinfo.mapper.CostEstimationProductInfoMapper;
import com.ruoyi.productinfo.service.ICostEstimationProductInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 成本估算产品信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
@Service
public class CostEstimationProductInfoServiceImpl implements ICostEstimationProductInfoService
{
    @Autowired
    private CostEstimationProductInfoMapper costEstimationProductInfoMapper;

    /**
     * 查询成本估算产品信息
     * 
     * @param productCategory 成本估算产品信息主键
     * @return 成本估算产品信息
     */
    @Override
    public CostEstimationProductInfo selectCostEstimationProductInfoByProductCategory(String productCategory)
    {
        return costEstimationProductInfoMapper.selectCostEstimationProductInfoByProductCategory(productCategory);
    }

    /**
     * 查询成本估算产品信息列表
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 成本估算产品信息
     */
    @Override
    public List<CostEstimationProductInfo> selectCostEstimationProductInfoList(CostEstimationProductInfo costEstimationProductInfo)
    {
        return costEstimationProductInfoMapper.selectCostEstimationProductInfoList(costEstimationProductInfo);
    }

    /**
     * 新增成本估算产品信息
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 结果
     */
    @Override
    public int insertCostEstimationProductInfo(CostEstimationProductInfo costEstimationProductInfo)
    {
        return costEstimationProductInfoMapper.insertCostEstimationProductInfo(costEstimationProductInfo);
    }

    /**
     * 修改成本估算产品信息
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 结果
     */
    @Override
    public int updateCostEstimationProductInfo(CostEstimationProductInfo costEstimationProductInfo)
    {
        return costEstimationProductInfoMapper.updateCostEstimationProductInfo(costEstimationProductInfo);
    }

    /**
     * 批量删除成本估算产品信息
     * 
     * @param productCategorys 需要删除的成本估算产品信息主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationProductInfoByProductCategorys(String[] productCategorys)
    {
        return costEstimationProductInfoMapper.deleteCostEstimationProductInfoByProductCategorys(productCategorys);
    }

    /**
     * 删除成本估算产品信息信息
     * 
     * @param productCategory 成本估算产品信息主键
     * @return 结果
     */
    @Override
    public int deleteCostEstimationProductInfoByProductCategory(String productCategory)
    {
        return costEstimationProductInfoMapper.deleteCostEstimationProductInfoByProductCategory(productCategory);
    }
}
