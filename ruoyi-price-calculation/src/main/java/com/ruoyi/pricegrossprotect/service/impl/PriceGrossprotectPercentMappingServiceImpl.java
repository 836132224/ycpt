package com.ruoyi.pricegrossprotect.service.impl;

import java.util.Collections;
import java.util.List;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.pricegrossprotect.domain.PriceGrossprotectPercentMapping;
import com.ruoyi.pricegrossprotect.mapper.PriceGrossprotectPercentMappingMapper;
import com.ruoyi.pricegrossprotect.service.IPriceGrossprotectPercentMappingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 毛保比例映射Service业务层处理
 * 
 * @author ruoyi
 * @date 2025-10-17
 */
@Service
public class PriceGrossprotectPercentMappingServiceImpl implements IPriceGrossprotectPercentMappingService
{
    @Autowired
    private PriceGrossprotectPercentMappingMapper priceGrossprotectPercentMappingMapper;

    /**
     * 查询毛保比例映射
     * 
     * @param customerCode 毛保比例映射主键
     * @return 毛保比例映射
     */
    @Override
    public PriceGrossprotectPercentMapping selectPriceGrossprotectPercentMappingByCustomerCode(String customerCode)
    {
        return priceGrossprotectPercentMappingMapper.selectPriceGrossprotectPercentMappingByCustomerCode(customerCode);
    }

    /**
     * 根据客户名称查询毛保比例映射
     *
     * @param customerName 客户名称
     * @return 映射列表
     */
    @Override
    public PriceGrossprotectPercentMapping selectPriceGrossprotectPercentMappingByCustomerName(String customerName) {
        return priceGrossprotectPercentMappingMapper.selectPriceGrossprotectPercentMappingByCustomerName(customerName);
    }

    /**
     * 查询毛保比例映射列表
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 毛保比例映射
     */
    @Override
    public List<PriceGrossprotectPercentMapping> selectPriceGrossprotectPercentMappingList(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        return priceGrossprotectPercentMappingMapper.selectPriceGrossprotectPercentMappingList(priceGrossprotectPercentMapping);
    }

    /**
     * 新增毛保比例映射
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 结果
     */
    @Override
    public int insertPriceGrossprotectPercentMapping(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        priceGrossprotectPercentMapping.setCreateTime(DateUtils.getNowDate());
        return priceGrossprotectPercentMappingMapper.insertPriceGrossprotectPercentMapping(priceGrossprotectPercentMapping);
    }

    /**
     * 修改毛保比例映射
     * 
     * @param priceGrossprotectPercentMapping 毛保比例映射
     * @return 结果
     */
    @Override
    public int updatePriceGrossprotectPercentMapping(PriceGrossprotectPercentMapping priceGrossprotectPercentMapping)
    {
        priceGrossprotectPercentMapping.setUpdateTime(DateUtils.getNowDate());
        return priceGrossprotectPercentMappingMapper.updatePriceGrossprotectPercentMapping(priceGrossprotectPercentMapping);
    }

    /**
     * 批量删除毛保比例映射
     * 
     * @param customerCodes 需要删除的毛保比例映射主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossprotectPercentMappingByCustomerCodes(String[] customerCodes)
    {
        return priceGrossprotectPercentMappingMapper.deletePriceGrossprotectPercentMappingByCustomerCodes(customerCodes);
    }

    /**
     * 删除毛保比例映射信息
     * 
     * @param customerCode 毛保比例映射主键
     * @return 结果
     */
    @Override
    public int deletePriceGrossprotectPercentMappingByCustomerCode(String customerCode)
    {
        return priceGrossprotectPercentMappingMapper.deletePriceGrossprotectPercentMappingByCustomerCode(customerCode);
    }

    /**
     * 导入毛保比例映射数据
     *
     * @param mappingList 毛保比例映射数据列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Override
    public String importMapping(List<PriceGrossprotectPercentMapping> mappingList, boolean updateSupport, String operName) {
        if (mappingList == null || mappingList.size() == 0) {
            throw new RuntimeException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (PriceGrossprotectPercentMapping mapping : mappingList) {
            try {
                // 验证数据
                if (mapping.getCustomerCode() == null || mapping.getCustomerCode().isEmpty()) {
                    failureNum++;
                    failureMsg.append("<br/>第" + (successNum + failureNum) + "行客户编码为空");
                    continue;
                }

                // 判断是否存在
                PriceGrossprotectPercentMapping existingMapping = priceGrossprotectPercentMappingMapper.selectPriceGrossprotectPercentMappingByCustomerCode(mapping.getCustomerCode());
                if (existingMapping == null) {
                    // 不存在则新增
                    mapping.setCreateBy(operName);
                    priceGrossprotectPercentMappingMapper.insertPriceGrossprotectPercentMapping(mapping);
                    successNum++;
                } else if (updateSupport) {
                    // 存在且允许更新则修改
                    mapping.setUpdateBy(operName);
                    priceGrossprotectPercentMappingMapper.updatePriceGrossprotectPercentMapping(mapping);
                    successNum++;
                } else {
                    failureNum++;
                    failureMsg.append("<br/>第" + (successNum + failureNum) + "行客户编码" + mapping.getCustomerCode() + "已存在");
                }
            } catch (Exception e) {
                failureNum++;
                String msg = "<br/>第" + (successNum + failureNum) + "行导入失败：";
                failureMsg.append(msg + e.getMessage());
            }
        }

        if (failureNum > 0) {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new RuntimeException(failureMsg.toString());
        } else {
            successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条");
            return successMsg.toString();
        }
    }

    @Override
    public List<PriceGrossprotectPercentMapping> selectBatchByCustomerCodes(List<String> customerCodes) {
        List<PriceGrossprotectPercentMapping> mappings = priceGrossprotectPercentMappingMapper.selectBatchByCustomerCodes(customerCodes);
        return mappings;
    }

    @Override
    public List<PriceGrossprotectPercentMapping> selectBatchByCustomerNames(List<String> customerNames) {
        List<PriceGrossprotectPercentMapping> mappings = priceGrossprotectPercentMappingMapper.selectBatchByCustomerNames(customerNames);
        return mappings;
    }
}
