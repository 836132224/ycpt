package com.ruoyi.bipcustomer.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
@DataSource(DataSourceType.MASTER)
public interface BipCustomerMapper {

    List<Map<String,Object>> selectByCustomerCode(@Param("customerName") String customerName);

    /**
     * 获取物料列表
     * @return
     */
    List<Map<String,Object>> selectMaterList(@Param("materialCode") String materialCode);

}
