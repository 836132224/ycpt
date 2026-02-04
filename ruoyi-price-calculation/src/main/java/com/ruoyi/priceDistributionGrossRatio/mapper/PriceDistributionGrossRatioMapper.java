package com.ruoyi.priceDistributionGrossRatio.mapper;

import com.ruoyi.priceDistributionGrossRatio.domain.PriceDistributionGrossRatio;

import java.util.List;

/**
 * 分销毛保比例映射Mapper接口
 *
 * @author ruoyi
 * @date 2026-02-04
 */
public interface PriceDistributionGrossRatioMapper {
    /**
     * 查询分销毛保比例映射
     *
     * @param id 分销毛保比例映射主键
     * @return 分销毛保比例映射
     */
    public PriceDistributionGrossRatio selectPriceDistributionGrossRatioById(Long id);

    /**
     * 查询分销毛保比例映射列表
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 分销毛保比例映射集合
     */
    public List<PriceDistributionGrossRatio> selectPriceDistributionGrossRatioList(PriceDistributionGrossRatio priceDistributionGrossRatio);

    /**
     * 新增分销毛保比例映射
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 结果
     */
    public int insertPriceDistributionGrossRatio(PriceDistributionGrossRatio priceDistributionGrossRatio);

    /**
     * 修改分销毛保比例映射
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 结果
     */
    public int updatePriceDistributionGrossRatio(PriceDistributionGrossRatio priceDistributionGrossRatio);

    /**
     * 删除分销毛保比例映射
     *
     * @param id 分销毛保比例映射主键
     * @return 结果
     */
    public int deletePriceDistributionGrossRatioById(Long id);

    /**
     * 批量删除分销毛保比例映射
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceDistributionGrossRatioByIds(Long[] ids);

    PriceDistributionGrossRatio selectPriceDistributionGrossRatioByCustomerName(String customerName);

}
