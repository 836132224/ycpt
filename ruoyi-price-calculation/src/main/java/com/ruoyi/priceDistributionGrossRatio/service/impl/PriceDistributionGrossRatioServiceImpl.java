package com.ruoyi.priceDistributionGrossRatio.service.impl;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.priceDistributionGrossRatio.domain.PriceDistributionGrossRatio;
import com.ruoyi.priceDistributionGrossRatio.mapper.PriceDistributionGrossRatioMapper;
import com.ruoyi.priceDistributionGrossRatio.service.IPriceDistributionGrossRatioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分销毛保比例映射Service业务层处理
 *
 * @author ruoyi
 * @date 2026-02-04
 */
@Service
public class PriceDistributionGrossRatioServiceImpl implements IPriceDistributionGrossRatioService {
    @Autowired
    private PriceDistributionGrossRatioMapper priceDistributionGrossRatioMapper;

    /**
     * 查询分销毛保比例映射
     *
     * @param id 分销毛保比例映射主键
     * @return 分销毛保比例映射
     */
    @Override
    public PriceDistributionGrossRatio selectPriceDistributionGrossRatioById(Long id) {
        return priceDistributionGrossRatioMapper.selectPriceDistributionGrossRatioById(id);
    }

    /**
     * 查询分销毛保比例映射列表
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 分销毛保比例映射
     */
    @Override
    public List<PriceDistributionGrossRatio> selectPriceDistributionGrossRatioList(PriceDistributionGrossRatio priceDistributionGrossRatio) {
        return priceDistributionGrossRatioMapper.selectPriceDistributionGrossRatioList(priceDistributionGrossRatio);
    }

    /**
     * 新增分销毛保比例映射
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 结果
     */
    @Override
    public int insertPriceDistributionGrossRatio(PriceDistributionGrossRatio priceDistributionGrossRatio) {
        priceDistributionGrossRatio.setDelFlag(0L);
        priceDistributionGrossRatio.setCreateBy(SecurityUtils.getUsername());
        priceDistributionGrossRatio.setCreateTime(DateUtils.getNowDate());
        return priceDistributionGrossRatioMapper.insertPriceDistributionGrossRatio(priceDistributionGrossRatio);
    }


    /**
     * 修改分销毛保比例映射
     *
     * @param priceDistributionGrossRatio 分销毛保比例映射
     * @return 结果
     */
    @Override
    public int updatePriceDistributionGrossRatio(PriceDistributionGrossRatio priceDistributionGrossRatio) {
        priceDistributionGrossRatio.setUpdateBy(SecurityUtils.getUsername());
        priceDistributionGrossRatio.setUpdateTime(DateUtils.getNowDate());
        return priceDistributionGrossRatioMapper.updatePriceDistributionGrossRatio(priceDistributionGrossRatio);
    }

    /**
     * 批量删除分销毛保比例映射
     *
     * @param ids 需要删除的分销毛保比例映射主键
     * @return 结果
     */
    @Override
    public int deletePriceDistributionGrossRatioByIds(Long[] ids) {
        return priceDistributionGrossRatioMapper.deletePriceDistributionGrossRatioByIds(ids);
    }

    /**
     * 删除分销毛保比例映射信息
     *
     * @param id 分销毛保比例映射主键
     * @return 结果
     */
    @Override
    public int deletePriceDistributionGrossRatioById(Long id) {
        return priceDistributionGrossRatioMapper.deletePriceDistributionGrossRatioById(id);
    }

    /**
     * 导入分销毛保比例映射数据
     *
     * @param mappingList   分销毛保比例映射数据列表
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName      操作用户
     * @return 结果
     */
    @Override
    public String importMapping(List<PriceDistributionGrossRatio> mappingList, boolean updateSupport, String operName) {
        if (mappingList == null || mappingList.size() == 0) {
            throw new RuntimeException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();

        for (PriceDistributionGrossRatio mapping : mappingList) {
            try {
                // 判断是否存在
                PriceDistributionGrossRatio existingMapping = priceDistributionGrossRatioMapper.selectPriceDistributionGrossRatioByCustomerName(mapping.getCustomerName());
                if (existingMapping == null) {
                    // 不存在则新增
                    mapping.setCreateBy(operName);
                    priceDistributionGrossRatioMapper.insertPriceDistributionGrossRatio(mapping);
                    successNum++;
                } else if (updateSupport) {
                    // 存在且允许更新则修改
                    mapping.setUpdateBy(operName);
                    priceDistributionGrossRatioMapper.updatePriceDistributionGrossRatio(mapping);
                    successNum++;
                } else {
                    failureNum++;
                    failureMsg.append("<br/>第" + (successNum + failureNum) + "行客户" + mapping.getCustomerName() + "已存在");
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
}
