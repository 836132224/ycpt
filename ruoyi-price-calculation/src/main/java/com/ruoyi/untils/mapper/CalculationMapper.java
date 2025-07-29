package com.ruoyi.untils.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 
 *
 *
 */

public interface CalculationMapper
{
    /**
     * 根据code获取物料信息
     * @param mechanismType
     * @param codes
     * @param promotionLevel
     * @return
     *
     */
    @DataSource(DataSourceType.SLAVE)
    List<Map<String,Object>> selectMaterialByCode(@Param("mechanismType") String mechanismType,@Param("codes") String codes, @Param("promotionLevel")String promotionLevel);


    /**
     * 根据物料及促销等级获取二手控价信息
     * @param codes
     * @param promotionLevel
     * @return
     */
    @DataSource(DataSourceType.SLAVE)
    List<Map<String,Object>> selectSecondHandMaterialConfig(@Param("codes") String codes, @Param("promotionLevel")String promotionLevel);





}
