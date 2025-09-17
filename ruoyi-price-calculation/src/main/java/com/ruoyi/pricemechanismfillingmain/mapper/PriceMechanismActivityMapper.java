package com.ruoyi.pricemechanismfillingmain.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface PriceMechanismActivityMapper {
    /**
     * 查询机制活动列表
     *
     * @param priceMechanismActivity 机制活动
     * @return 机制活动集合
     */
    public List<PriceMechanismActivity> selectPriceMechanismActivityList(PriceMechanismActivity priceMechanismActivity);

    /**
     * 查询机制活动
     *
     * @param id 机制活动ID
     * @return 机制活动
     */
    public PriceMechanismActivity selectPriceMechanismActivityById(String id);

    /**
     * 新增机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    public int insertPriceMechanismActivity(PriceMechanismActivity priceMechanismActivity);

    /**
     * 修改机制活动
     *
     * @param priceMechanismActivity 机制活动
     * @return 结果
     */
    public int updatePriceMechanismActivity(PriceMechanismActivity priceMechanismActivity);

    /**
     * 删除机制活动
     *
     * @param id 机制活动ID
     * @return 结果
     */
    public int deletePriceMechanismActivityById(String id);

    /**
     * 批量删除机制活动
     *
     * @param ids 需要删除的数据ID
     * @return 结果
     */
    public int deletePriceMechanismActivityByIds(String[] ids);

    /**
     * 根据机制主表id查询机制活动列表数据
     * @param mechanismId
     * @return
     */
    List<PriceMechanismActivity> selectPriceMechanismActivityByMechanismId(String mechanismId);

    int deletePriceMechanismActivityByMechanismId(String mechanismId);


    // PriceMechanismActivityMapper.java
    List<PriceMechanismActivity> selectByMechanismIds(@Param("mechanismIds") List<String> mechanismIds);

    Integer selectMaxIdToday();

    List<PriceMechanismActivity> selectMainIdAndCreateTime(@Param("mechanismId") String mainId,
                                                           @Param("createTime") Date createTime);
}
