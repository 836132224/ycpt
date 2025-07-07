package com.ruoyi.approval.instance.mapper;

import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import com.ruoyi.common.annotation.DataSource;
import com.ruoyi.common.enums.DataSourceType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
@DataSource(DataSourceType.SLAVE)
public interface CostEstimationApprovalInstanceMapper {
    int insertBatch(@Param("list") List<CostEstimationApprovalInstance> instances);
    List<CostEstimationApprovalInstance> selectInstancesByApprovalCode(@Param("approvalCode") String approvalCode);

    // 新增方法：根据 instanceCode 查询是否存在
    List<String> findExistInstanceCodes(@Param("list") List<String> instanceCodes);

}
