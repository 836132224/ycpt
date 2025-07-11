package com.ruoyi.approval.instances.service.impl;


import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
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

    @Override
    public List<InstanceNode> findByInstanceCode(String instanceCode) {
        List<InstanceNode> instanceNodes = new ArrayList<>();
        List<CostEstimationApprovalTask> instanceId = instanceDetailsMapper.findTaskByInstanceId(instanceCode);
        for (int i = 0; i < instanceId.size(); i++) {
            InstanceNode instanceNode = new InstanceNode();
            String taskId = instanceId.get(i).getTaskId();
            String openId = instanceId.get(i).getOpenId();
            instanceNode.setTaskId(taskId);
            instanceNode.setOpenId(openId);
            instanceNode.setInstanceCode(instanceCode);
            instanceNodes.add(instanceNode);
        }
        List<CostEstimationApprovalTimeline> timelinesList = instanceDetailsMapper.findTimelinesByInstanceId(instanceCode);
        for (int i = 0; i < timelinesList.size(); i++) {
          InstanceNode instanceNode = new InstanceNode();
          String taskId = timelinesList.get(i).getTaskId();
          String openId = timelinesList.get(i).getOpenId();
          instanceNode.setTaskId(taskId);
          instanceNode.setOpenId(openId);
          instanceNode.setInstanceCode(instanceCode);
          instanceNodes.add(instanceNode);
        }
        return instanceNodes;
    }


}
