package com.ruoyi.approval.instances.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cost/details")
public class CostEstimationApprovalInstanceDetailsController extends BaseController {

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService instanceService;

    @Autowired
    private FeishuApprovalService approvalService;


    @PostMapping("/saveApprovals")
    @Anonymous
    public AjaxResult saveApprovals(@RequestParam String approvalCode) {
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
            instanceService.insertInstance(instance);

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

            // 插入时间线
            JSONArray timelineList = data.getJSONArray("timeline");
            for (int k = 0; k < timelineList.size(); k++) {
                JSONObject timeJson = timelineList.getJSONObject(k);
                CostEstimationApprovalTimeline timeline = new CostEstimationApprovalTimeline();
                timeline.setInstanceCode(instance.getInstanceCode());
                timeline.setCreateTime(DateUtils.formatTimestamp(timeJson.getLong("create_time")));
                timeline.setType(timeJson.getString("type"));
                timeline.setNodeKey(timeJson.getString("node_key"));
                timeline.setTaskId(timeJson.getString("task_id"));
                timeline.setOpenId(timeJson.getString("open_id"));
                timeline.setUserId(timeJson.getString("user_id"));
                instanceService.insertTimeline(timeline);
            }
            System.out.println("Instance Code: " + code);
            System.out.println("审批状态："+approvalStatus);
        }
        return AjaxResult.success("成功保存审批实例及关联数据");
    }

}
