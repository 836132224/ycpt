package com.ruoyi.approval.instances.service;

import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.ApprovalStatusDTO;
import com.ruoyi.approval.instances.dto.InstanceNode;

import java.util.List;

public interface ICostEstimationApprovalInstanceDetailsService {

    int insertInstance(CostEstimationApprovalInstanceDetail instance);

    int insertTask(CostEstimationApprovalTask task);
    int insertTimeline(CostEstimationApprovalTimeline timeline);

    List<String> findExistInstanceCodes(List<String> instanceCodes);
    int saveAllInstances(List<CostEstimationApprovalInstanceDetail> instances);
    int saveAllTasks(List<CostEstimationApprovalTask> tasks);
    int saveAllTimelines(List<CostEstimationApprovalTimeline> timelines);

    List<InstanceNode> findByInstanceCode(String instanceCode);

    CostEstimationApprovalInstanceDetail selectApprovalData(String instanceId);

    public ApprovalStatusDTO getApprovalStatus(String instanceId);
}
