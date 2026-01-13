package com.ruoyi.pricegrossprotect.service;

import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;

import java.util.List;


/**
 * 毛保比例映射Service接口
 * 
 * @author ruoyi
 * @date 2025-10-17
 */
public interface IPriceGrossprotectPercentMappingService 
{
    /**
     * 查询毛保比例映射
     * 
     * @param customerCode 毛保比例映射主键
     * @return 毛保比例映射
     */
    public PriceGrossprotectPercentMapping selectPriceGrossprotectPercentMappingByCustomerCode(String customerCode);


    /**
     * 根据客户名称查询毛保比例映射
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
     * 批量删除毛保比例映射
     * 
     * @param customerCodes 需要删除的毛保比例映射主键集合
     * @return 结果
     */
    public int deletePriceGrossprotectPercentMappingByCustomerCodes(String[] customerCodes);

    /**
     * 删除毛保比例映射信息
     * 
     * @param customerCode 毛保比例映射主键
     * @return 结果
     */
    public int deletePriceGrossprotectPercentMappingByCustomerCode(String customerCode);

    /**
     * 导入毛保比例映射数据
     *
     * @param mappingList 毛保比例映射数据列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importMapping(List<PriceGrossprotectPercentMapping> mappingList, boolean updateSupport, String operName);

    /**
     * 根据客户编号批量查询毛保比例映射
     *
     * @param customerCodes 客户编号列表
     * @return 映射列表
     */
    List<PriceGrossprotectPercentMapping> selectBatchByCustomerCodes(List<String> customerCodes);

    /**
     * 根据客户名称批量查询毛保比例映射
     *
     * @param customerNames 客户编号列表
     * @return 映射列表
     */
    List<PriceGrossprotectPercentMapping> selectBatchByCustomerNames(List<String> customerNames);

}
