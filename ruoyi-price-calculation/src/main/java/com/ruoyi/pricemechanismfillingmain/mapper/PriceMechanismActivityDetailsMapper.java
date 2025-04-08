package com.ruoyi.pricemechanismfillingmain.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivityDetails;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


/**
 * 机制活动详情表Mapper接口
 * 
 * @author ruoyi
 * @date 2025-04-08
 */
@Mapper
@DataSource(DataSourceType.SLAVE)
public interface PriceMechanismActivityDetailsMapper 
{
    /**
     * 查询机制活动详情表
     * 
     * @param id 机制活动详情表主键
     * @return 机制活动详情表
     */
    public PriceMechanismActivityDetails selectPriceMechanismActivityDetailsById(String id);

    /**
     * 查询机制活动详情表列表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 机制活动详情表集合
     */
    public List<PriceMechanismActivityDetails> selectPriceMechanismActivityDetailsList(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 新增机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    public int insertPriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 修改机制活动详情表
     * 
     * @param priceMechanismActivityDetails 机制活动详情表
     * @return 结果
     */
    public int updatePriceMechanismActivityDetails(PriceMechanismActivityDetails priceMechanismActivityDetails);

    /**
     * 删除机制活动详情表
     * 
     * @param id 机制活动详情表主键
     * @return 结果
     */
    public int deletePriceMechanismActivityDetailsById(String id);

    /**
     * 批量删除机制活动详情表
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deletePriceMechanismActivityDetailsByIds(String[] ids);

    /**
     * 根据机制活动id查询机制活动
     * @param activityId
     * @return
     */
    List<PriceMechanismActivityDetails> selectInfoById(String activityId);

    int deleteByActId(String activityId);
}
