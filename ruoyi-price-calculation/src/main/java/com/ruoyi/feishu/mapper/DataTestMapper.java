package com.ruoyi.feishu.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import com.ruoyi.feishu.domain.DataTest;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DataTestMapper {

    @DataSource(DataSourceType.SLAVE)
    int addDataTest(DataTest dataTest);

}
