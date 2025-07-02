package com.ruoyi.cost.service.impl;

import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.cost.domain.CostEstimationProductFile;
import com.ruoyi.cost.mapper.CostEstimationProductMapper;
import com.ruoyi.cost.domain.CostEstimationProduct;
import com.ruoyi.cost.service.ICostEstimationProductService;

/**
 * 产品基本信息Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-07-01
 */
@Service
public class CostEstimationProductServiceImpl implements ICostEstimationProductService 
{
    @Autowired
    private CostEstimationProductMapper costEstimationProductMapper;

    /**
     * 查询产品基本信息
     * 
     * @param id 产品基本信息主键
     * @return 产品基本信息
     */
    @Override
    public CostEstimationProduct selectCostEstimationProductById(Long id)
    {
        return costEstimationProductMapper.selectCostEstimationProductById(id);
    }

    /**
     * 查询产品基本信息列表
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 产品基本信息
     */
    @Override
    public List<CostEstimationProduct> selectCostEstimationProductList(CostEstimationProduct costEstimationProduct)
    {
        return costEstimationProductMapper.selectCostEstimationProductList(costEstimationProduct);
    }

    /**
     * 新增产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    @Transactional
    @Override
    public int insertCostEstimationProduct(CostEstimationProduct costEstimationProduct)
    {
        costEstimationProduct.setCreateTime(DateUtils.getNowDate());
        int rows = costEstimationProductMapper.insertCostEstimationProduct(costEstimationProduct);
        insertCostEstimationProductFile(costEstimationProduct);
        return rows;
    }

    /**
     * 修改产品基本信息
     * 
     * @param costEstimationProduct 产品基本信息
     * @return 结果
     */
    @Transactional
    @Override
    public int updateCostEstimationProduct(CostEstimationProduct costEstimationProduct)
    {
        costEstimationProduct.setUpdateTime(DateUtils.getNowDate());
        costEstimationProductMapper.deleteCostEstimationProductFileByProductId(costEstimationProduct.getId());
        insertCostEstimationProductFile(costEstimationProduct);
        return costEstimationProductMapper.updateCostEstimationProduct(costEstimationProduct);
    }

    /**
     * 批量删除产品基本信息
     * 
     * @param ids 需要删除的产品基本信息主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteCostEstimationProductByIds(Long[] ids)
    {
        costEstimationProductMapper.deleteCostEstimationProductFileByProductIds(ids);
        return costEstimationProductMapper.deleteCostEstimationProductByIds(ids);
    }

    /**
     * 删除产品基本信息信息
     * 
     * @param id 产品基本信息主键
     * @return 结果
     */
    @Transactional
    @Override
    public int deleteCostEstimationProductById(Long id)
    {
        costEstimationProductMapper.deleteCostEstimationProductFileByProductId(id);
        return costEstimationProductMapper.deleteCostEstimationProductById(id);
    }

    /**
     * 新增产品基本信息附件信息
     * 
     * @param costEstimationProduct 产品基本信息对象
     */
    public void insertCostEstimationProductFile(CostEstimationProduct costEstimationProduct)
    {
        List<CostEstimationProductFile> costEstimationProductFileList = costEstimationProduct.getCostEstimationProductFileList();
        Long id = costEstimationProduct.getId();
        if (StringUtils.isNotNull(costEstimationProductFileList))
        {
            List<CostEstimationProductFile> list = new ArrayList<CostEstimationProductFile>();
            for (CostEstimationProductFile costEstimationProductFile : costEstimationProductFileList)
            {
                costEstimationProductFile.setProductId(id);
                list.add(costEstimationProductFile);
            }
            if (list.size() > 0)
            {
                costEstimationProductMapper.batchCostEstimationProductFile(list);
            }
        }
    }
}
