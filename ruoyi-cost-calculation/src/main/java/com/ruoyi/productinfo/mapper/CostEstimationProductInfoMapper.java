package com.ruoyi.productinfo.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.productinfo.domain.CostEstimationProductInfo;

import java.util.List;


/**
 * 成本估算产品信息Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-09
 */
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationProductInfoMapper 
{
    /**
     * 查询成本估算产品信息
     * 
     * @param productCategory 成本估算产品信息主键
     * @return 成本估算产品信息
     */
    public CostEstimationProductInfo selectCostEstimationProductInfoByProductCategory(String productCategory);

    /**
     * 查询成本估算产品信息列表
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 成本估算产品信息集合
     */
    public List<CostEstimationProductInfo> selectCostEstimationProductInfoList(CostEstimationProductInfo costEstimationProductInfo);

    /**
     * 新增成本估算产品信息
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 结果
     */
    public int insertCostEstimationProductInfo(CostEstimationProductInfo costEstimationProductInfo);

    /**
     * 修改成本估算产品信息
     * 
     * @param costEstimationProductInfo 成本估算产品信息
     * @return 结果
     */
    public int updateCostEstimationProductInfo(CostEstimationProductInfo costEstimationProductInfo);

    /**
     * 删除成本估算产品信息
     * 
     * @param productCategory 成本估算产品信息主键
     * @return 结果
     */
    public int deleteCostEstimationProductInfoByProductCategory(String productCategory);

    /**
     * 批量删除成本估算产品信息
     * 
     * @param productCategorys 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCostEstimationProductInfoByProductCategorys(String[] productCategorys);
}
