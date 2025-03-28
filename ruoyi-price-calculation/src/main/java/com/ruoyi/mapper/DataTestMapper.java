package com.ruoyi.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.domain.DataTest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DataTestMapper {

    @DataSource(DataSourceType.SLAVE)
    int addDataTest(DataTest dataTest);

}
