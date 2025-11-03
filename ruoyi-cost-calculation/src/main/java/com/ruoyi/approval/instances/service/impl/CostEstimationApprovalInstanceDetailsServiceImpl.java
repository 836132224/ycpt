package com.ruoyi.approval.instances.service.impl;


import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.ApprovalStatusDTO;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.approval.instances.mapper.CostEstimationApprovalInstanceDetailMapper;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CostEstimationApprovalInstanceDetailsServiceImpl implements ICostEstimationApprovalInstanceDetailsService {

    @Autowired
    private CostEstimationApprovalInstanceDetailMapper instanceDetailsMapper;

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService instanceService;

    @Autowired
    private FeishuApprovalService approvalService;

    @Autowired
    private SysUserMapper sysUserMapper;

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


    /**
     * 获取审批当前状态 - 主要方法
     */
    @Override
    public ApprovalStatusDTO getApprovalStatus(String instanceId) {
        ApprovalStatusDTO result = new ApprovalStatusDTO();
        result.setInstanceId(instanceId);
        // 1. 从数据库查这个审批的所有任务
        List<CostEstimationApprovalTask> tasks = instanceDetailsMapper.selectTaskList(instanceId);
        for (int i = 0; i < tasks.size(); i++) {
            CostEstimationApprovalTask costEstimationApprovalTask = tasks.get(i);
            String openId = costEstimationApprovalTask.getOpenId();
            SysUser sysUser = sysUserMapper.selectUserByFeishuUserId(openId);
            String nickName = sysUser.getNickName();
            costEstimationApprovalTask.setNickName(nickName);
        }
        // 按startTime升序排序task列表
        tasks.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));
        result.setAllTasks(tasks);

        // 2. 分析当前状态
        result.setCurrentStatus(analyzeCurrentStatus(tasks));

        // 3. 获取当前处理人
        result.setCurrentHandlers(getCurrentHandlers(tasks));
        // 创建并添加开始节点
        if (!tasks.isEmpty()) {

            CostEstimationApprovalTask startTask = new CostEstimationApprovalTask();
            startTask.setNodeName("审批开始");
            startTask.setStatus("APPROVED");
            startTask.setStartTime(tasks.get(0).getStartTime());
            startTask.setEndTime(tasks.get(0).getStartTime());
            tasks.add(startTask);

            // 创建并添加结束节点
            CostEstimationApprovalTask endTask = new CostEstimationApprovalTask();
            endTask.setNodeName("审批结束");
            endTask.setStatus("END");
//            String lastEndTime = tasks.get(tasks.size() - 1).getEndTime();
//            endTask.setStartTime(lastEndTime);
//            endTask.setEndTime(lastEndTime);
            tasks.add(0,endTask);

        }
        return result;
    }



    /**
     * 分析当前状态
     */
    private String analyzeCurrentStatus(List<CostEstimationApprovalTask> tasks) {
        if (tasks.isEmpty()) {
            return "暂无审批数据";
        }

        // 按开始时间倒序，最新的在前面
        tasks.sort((a, b) -> b.getStartTime().compareTo(a.getStartTime()));

        // 先找待处理的任务
        for (CostEstimationApprovalTask task : tasks) {
            if ("PENDING".equals(task.getStatus())) {
                return "待审批 - " + task.getNodeName();
            }
            if ("PROCESSING".equals(task.getStatus())) {
                return "审批中 - " + task.getNodeName();
            }
        }

        // 如果都是已完成，检查最后一个任务的状态
        CostEstimationApprovalTask lastTask = tasks.get(0);
        if ("APPROVED".equals(lastTask.getStatus())) {
            return "审批通过";
        }
        if ("REJECTED".equals(lastTask.getStatus())) {
            return "审批拒绝";
        }
        if ("CANCELED".equals(lastTask.getStatus())) {
            return "审批取消";
        }

        return "审批完成";
    }

    /**
     * 获取当前处理人
     */
    private List<String> getCurrentHandlers(List<CostEstimationApprovalTask> tasks) {
        return tasks.stream()
                .filter(task -> "PENDING".equals(task.getStatus()) || "PROCESSING".equals(task.getStatus()))
                .map(CostEstimationApprovalTask::getOpenId)
                .filter(handler -> handler != null && !handler.isEmpty())
                .collect(Collectors.toList());
    }


}
