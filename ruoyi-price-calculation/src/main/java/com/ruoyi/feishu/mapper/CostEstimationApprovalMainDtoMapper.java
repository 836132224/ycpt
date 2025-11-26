package com.ruoyi.feishu.mapper;

import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Mapper;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalMainDtoMapper {

    /**
     * 根据审批编号更新主数据yumi审批状态
     * @param instanceCode
     * @return
     */
    int updateDef2ByInstanceCode(String instanceCode);

}
