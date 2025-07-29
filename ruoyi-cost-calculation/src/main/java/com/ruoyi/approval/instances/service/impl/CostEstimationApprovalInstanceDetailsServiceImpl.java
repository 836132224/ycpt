package com.ruoyi.approval.instances.service.impl;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class CostEstimationApprovalInstanceDetailsServiceImpl implements ICostEstimationApprovalInstanceDetailsService {

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper instanceDetailsMapper;

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService instanceService;

    @Autowired
    private FeishuApprovalService approvalService;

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
            String nodeId = instanceId.get(i).getNodeId();
            instanceNode.setTaskId(taskId);
            instanceNode.setOpenId(openId);
            instanceNode.setInstanceCode(instanceCode);
            instanceNode.setNodeId(nodeId);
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

    @Override
    public CostEstimationApprovalInstanceDetail selectApprovalData(String instanceId) {
        CostEstimationApprovalInstanceDetail detail = instanceDetailsMapper.findByInstance(instanceId);
        List<CostEstimationApprovalTask> task = instanceDetailsMapper.findTaskByInstanceId(instanceId);
        List<CostEstimationApprovalTimeline> timelineList = instanceDetailsMapper.findTimelinesByInstanceId(instanceId);
        detail.setTaskList(task);
        detail.setTimelineList(timelineList);
        return detail;
    }

    public String saveApprovalData(String approvalCode){
        JSONObject result = approvalService.searchApprovalInstancesByCode(approvalCode);
        // 获取 result.getJSONObject("data") 对象
        JSONObject approval = result.getJSONObject("data");

        // 获取 instance_list 数组
        JSONArray instanceList = approval.getJSONArray("instance_list");

        // 遍历数组，提取每个 instance 的 code 字段
        for (int i = 0; i < instanceList.size(); i++) {
            JSONObject item = instanceList.getJSONObject(i);
            JSONObject jsonObject = item.getJSONObject("instance");
            String code = jsonObject.getString("code");
            JSONObject approvalStatus = approvalService.getApprovalStatus(code);
            JSONObject data = approvalStatus.getJSONObject("data");
            // 提取主表数据
            CostEstimationApprovalInstanceDetail instance = new CostEstimationApprovalInstanceDetail();
            instance.setApprovalCode(data.getString("approval_code"));
            instance.setApprovalName(data.getString("approval_name"));
            instance.setDepartmentId(data.getString("department_id"));
            instance.setEndTime(DateUtils.formatTimestamp(data.getLong("end_time")));
            instance.setForm(data.getString("form"));
            instance.setInstanceCode(data.getString("instance_code"));
            instance.setOpenId(data.getString("open_id"));
            instance.setReverted(data.getBoolean("reverted"));
            instance.setSerialNumber(data.getString("serial_number"));
            instance.setStartTime(DateUtils.formatTimestamp(data.getLong("start_time")));
            instance.setStatus(data.getString("status"));
            instance.setUserId(data.getString("user_id"));

            // 插入主表
            int num = instanceService.insertInstance(instance);

            // 插入任务列表
            JSONArray taskList = data.getJSONArray("task_list");
            for (int j = 0; j < taskList.size(); j++) {
                JSONObject taskJson = taskList.getJSONObject(j);
                CostEstimationApprovalTask task = new CostEstimationApprovalTask();
                task.setInstanceCode(instance.getInstanceCode());
                task.setTaskId(taskJson.getString("id"));
                task.setNodeId(taskJson.getString("node_id"));
                task.setNodeName(taskJson.getString("node_name"));
                task.setOpenId(taskJson.getString("open_id"));
                task.setStartTime(DateUtils.formatTimestamp(taskJson.getLong("start_time")));
                task.setEndTime(DateUtils.formatTimestamp(taskJson.getLong("end_time")));
                task.setStatus(taskJson.getString("status"));
                task.setType(taskJson.getString("type"));
                instanceService.insertTask(task);
            }
            System.out.println("Instance Code: " + code);
            System.out.println("审批状态："+approvalStatus);

        }
        return "成功插入审批实例数据";
    }


}
