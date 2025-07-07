package com.ruoyi.approval.instances.service.impl;


import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CostEstimationApprovalInstanceDetailsServiceImpl implements ICostEstimationApprovalInstanceDetailsService {

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper instanceDetailsMapper;

    @Override
    public int insertInstance(CostEstimationApprovalInstanceDetail instance) {
        return instanceDetailsMapper.insertInstance(instance);
    }

    @Override
    public int insertTask(CostEstimationApprovalTask task) {
        return instanceDetailsMapper.insertTask(task);
    }

    @Override
    public int insertTimeline(CostEstimationApprovalTimeline timeline) {
        return instanceDetailsMapper.insertTimeline(timeline);
    }

    @Override
    public List<String> findExistInstanceCodes(List<String> instanceCodes) {
        return instanceDetailsMapper.findExistInstanceCodes(instanceCodes);
    }

    @Override
    public int saveAllInstances(List<CostEstimationApprovalInstanceDetail> instances) {
        return instanceDetailsMapper.saveAllInstances(instances);
    }

    @Override
    public int saveAllTasks(List<CostEstimationApprovalTask> tasks) {
        return instanceDetailsMapper.saveAllTasks(tasks);
    }

    @Override
    public int saveAllTimelines(List<CostEstimationApprovalTimeline> timelines) {
        return instanceDetailsMapper.saveAllTimelines(timelines);
    }
}
