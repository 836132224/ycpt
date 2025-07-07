package com.ruoyi.approval.instance.service;

import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ICostEstimationApprovalInstanceService {
    int saveAll(List<CostEstimationApprovalInstance> instances);
    List<CostEstimationApprovalInstance> findByApprovalCode(String approvalCode);

    List<String> findExistInstanceCodes(@Param("list") List<String> instanceCodes);
}
