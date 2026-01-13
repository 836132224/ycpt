package com.ruoyi.pricegrossprotect.mapper;

import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;
import org.apache.ibatis.annotations.Param;

import java.util.List;


/**
 * 毛保比例映射Mapper接口
 * 
 * @author ruoyi
 * @date 2025-10-17
 */
public interface PriceGrossprotectPercentMappingMapper 
{
    /**
     * 查询毛保比例映射
     *
     * @param customerCode 毛保比例映射主键
     * @return 毛保比例映射
     */
    public PriceGrossprotectPercentMapping selectPriceGrossprotectPercentMappingByCustomerCode(String customerCode);

    /**
     * 查询毛保比例映射
     *
     * @param customerName 毛保比例映射主键
     * @return 毛保比例映射
     */
    public PriceGrossprotectPercentMapping selectPriceGrossprotectPercentMappingByCustomerName(String customerName);

    /**
     * 查询毛保比例映射列表
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 毛保比例映射集合
     */
    public List<PriceGrossprotectPercentMapping> selectPriceGrossprotectPercentMappingList(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping);

    /**
     * 新增毛保比例映射
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 结果
     */
    public int insertPriceGrossprotectPercentMapping(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping);

    /**
     * 修改毛保比例映射
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 结果
     */
    public int updatePriceGrossprotectPercentMapping(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping);

    /**
     * 删除毛保比例映射
     * 
     * @param customerCode 毛保比例映射主键
     * @return 结果
     */
    public int deletePriceGrossprotectPercentMappingByCustomerCode(String customerCode);

    /**
     * 批量删除毛保比例映射
     * 
     * @param customerCodes 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceGrossprotectPercentMappingByCustomerCodes(String[] customerCodes);

    /**
     * 批量查询毛保比例映射
     *
     * @param customerCodes 需要查询的数据主键集合
     * @return 结果
     */
    List<PriceGrossprotectPercentMapping> selectBatchByCustomerCodes(@Param("customerCodes") List<String> customerCodes);

    /**
     * 根据客户编码批量查询毛保比例映射
     *
     * @param customerNames 需要查询的数据主键集合
     * @return 结果
     */
    List<PriceGrossprotectPercentMapping> selectBatchByCustomerNames(@Param("customerNames") List<String> customerNames);
}
