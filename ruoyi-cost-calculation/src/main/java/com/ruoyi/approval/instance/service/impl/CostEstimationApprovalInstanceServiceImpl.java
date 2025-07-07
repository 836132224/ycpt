package com.ruoyi.approval.instance.service.impl;

import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import com.ruoyi.approval.instance.mapper.CostEstimationApprovalInstanceMapper;
import com.ruoyi.approval.instance.service.ICostEstimationApprovalInstanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class CostEstimationApprovalInstanceServiceImpl implements ICostEstimationApprovalInstanceService {

    @Autowired
    private CostEstimationApprovalInstanceMapper approvalInstanceMapper;

    @Override
    public int saveAll(List<CostEstimationApprovalInstance> instances) {
        return approvalInstanceMapper.insertBatch(instances);
    }

    @Override
    public List<CostEstimationApprovalInstance> findByApprovalCode(String approvalCode) {
        return approvalInstanceMapper.selectInstancesByApprovalCode(approvalCode);
    }

    @Override
    public List<String> findExistInstanceCodes(List<String> instanceCodes) {
        return approvalInstanceMapper.findExistInstanceCodes(instanceCodes);
    }
}
