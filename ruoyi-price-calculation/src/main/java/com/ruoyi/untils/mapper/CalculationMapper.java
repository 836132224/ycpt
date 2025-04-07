package com.ruoyi.untils.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;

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
     * @param code
     * @return
     *
     */
    @DataSource(DataSourceType.SLAVE)
     Map<String,Object> selectMaterialByCode(String code);


}
