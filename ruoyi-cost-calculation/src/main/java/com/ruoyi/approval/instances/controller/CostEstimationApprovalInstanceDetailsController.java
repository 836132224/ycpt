package com.ruoyi.approval.instances.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.detail.domain.CostEstimationApprovalDetails;
import com.ruoyi.approval.detail.service.ICostEstimationApprovalDetailsService;
import com.ruoyi.approval.flow.domain.CostEstimationApprovalDetailsFlow;
import com.ruoyi.approval.flow.service.ICostEstimationApprovalDetailsFlowService;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalInstanceDetail;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTask;
import com.ruoyi.approval.instances.domain.CostEstimationApprovalTimeline;
import com.ruoyi.approval.instances.dto.ApprovalNode;
import com.ruoyi.approval.instances.dto.ApprovalStatusDTO;
import com.ruoyi.approval.instances.dto.InstanceNode;
import com.ruoyi.approval.instances.service.ICostEstimationApprovalInstanceDetailsService;
import com.ruoyi.approval.main.domain.CostEstimationApprovalMain;
import com.ruoyi.approval.main.service.ICostEstimationApprovalMainService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.parameters.P;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("/cost/details")
@Slf4j
public class CostEstimationApprovalInstanceDetailsController extends BaseController {

    @Autowired
    private ICostEstimationApprovalInstanceDetailsService instanceService;

    @Autowired
    private FeishuApprovalService approvalService;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private ICostEstimationApprovalMainService costEstimationApprovalMainService;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ICostEstimationApprovalDetailsService costEstimationApprovalDetailsService;

    @Autowired
    private ICostEstimationApprovalDetailsFlowService flowService;


    /**
     * 获取线下价格管理原始数据
     * @param instanceCode
     * @return
     */
    @PostMapping("/getInstanceData")
    @Anonymous
    public AjaxResult getInstanceData(@RequestParam String instanceCode) {
            JSONObject instanceData = approvalService.searchApprovalInstances(instanceCode);
            log.info("获取的实例数据: {}", instanceData);
            if (instanceData == null) {
                return AjaxResult.error("获取失败: 实例数据为空");
            }
            JSONObject approval = instanceData.getJSONObject("data");
            CostEstimationApprovalInstanceDetail instance = new CostEstimationApprovalInstanceDetail();
            instance.setApprovalCode(approval.getString("approval_code"));
            instance.setApprovalName(approval.getString("approval_name"));
            instance.setDepartmentId(approval.getString("department_id"));
            instance.setEndTime(approval.getString("end_time"));
            instance.setForm(approval.getString("form"));
            instance.setInstanceCode(approval.getString("instance_code"));
            instance.setOpenId(approval.getString("open_id"));
            instance.setReverted(approval.getBoolean("reverted"));
            instance.setSerialNumber(approval.getString("serial_number"));
            instance.setStartTime(approval.getString("start_time"));
            instance.setStatus(approval.getString("status"));

            // 插入主表
            instanceService.insertInstance(instance);
            // 获取 instance_list 数组
            JSONArray taskList = approval.getJSONArray("task_list");
            for (int i = 0; i < taskList.size(); i++) {
                String openId = taskList.getJSONObject(i).getString("open_id");
                String nodeId = taskList.getJSONObject(i).getString("node_id");
                String status = taskList.getJSONObject(i).getString("status");
                CostEstimationApprovalTask task = new CostEstimationApprovalTask();
                task.setInstanceCode(instanceCode);
                task.setTaskId(taskList.getJSONObject(i).getString("id"));
                task.setNodeId(taskList.getJSONObject(i).getString("node_id"));
                task.setNodeName(taskList.getJSONObject(i).getString("node_name"));
                task.setOpenId(taskList.getJSONObject(i).getString("open_id"));
                String startTime = DateUtils.formatTimestamp(Long.valueOf(taskList.getJSONObject(i).getString("start_time")));
                task.setStartTime(startTime);
                String endTime = DateUtils.formatTimestamp(Long.valueOf(taskList.getJSONObject(i).getString("end_time")));
                task.setEndTime(endTime);
                task.setStatus(taskList.getJSONObject(i).getString("status"));
                task.setType(taskList.getJSONObject(i).getString("type"));
                instanceService.insertTask(task);
            }
            // 插入时间线
            JSONArray timelineList = approval.getJSONArray("timeline");
            for (int k = 0; k < timelineList.size(); k++) {
                JSONObject timeJson = timelineList.getJSONObject(k);
                String openId = timeJson.getString("open_id");
                String type = timeJson.getString("type");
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
            return AjaxResult.success("获取成功", instanceData);
    }


    @PostMapping("/getInstance")
    @Anonymous
    public AjaxResult getInstance(@RequestParam String instanceCode){
        JSONObject jsonObject = approvalService.searchApprovalInstances(instanceCode);
        JSONObject approval = jsonObject.getJSONObject("data");
        CostEstimationApprovalInstanceDetail instance = new CostEstimationApprovalInstanceDetail();
        instance.setApprovalCode(approval.getString("approval_code"));
        instance.setApprovalName(approval.getString("approval_name"));
        instance.setDepartmentId(approval.getString("department_id"));
        instance.setEndTime(approval.getString("end_time"));
        instance.setForm(approval.getString("form"));
        instance.setInstanceCode(approval.getString("instance_code"));
        instance.setOpenId(approval.getString("open_id"));
        instance.setReverted(approval.getBoolean("reverted"));
        instance.setSerialNumber(approval.getString("serial_number"));
        instance.setStartTime(approval.getString("start_time"));
        instance.setStatus(approval.getString("status"));

        // 插入主表
        instanceService.insertInstance(instance);
        costEstimationApprovalMainService.updateByInstanceCode(instance);

        // 获取 instance_list 数组
        JSONArray taskList = approval.getJSONArray("task_list");
        for (int i = 0; i < taskList.size(); i++) {
            String openId = taskList.getJSONObject(i).getString("open_id");
            String nodeId = taskList.getJSONObject(i).getString("node_id");
            String status = taskList.getJSONObject(i).getString("status");
            CostEstimationApprovalTask task = new CostEstimationApprovalTask();
            task.setInstanceCode(instanceCode);
            task.setTaskId(taskList.getJSONObject(i).getString("id"));
            task.setNodeId(taskList.getJSONObject(i).getString("node_id"));
            task.setNodeName(taskList.getJSONObject(i).getString("node_name"));
            task.setOpenId(taskList.getJSONObject(i).getString("open_id"));
            String startTime = DateUtils.formatTimestamp(Long.valueOf(taskList.getJSONObject(i).getString("start_time")));
            task.setStartTime(startTime);
            String endTime = DateUtils.formatTimestamp(Long.valueOf(taskList.getJSONObject(i).getString("end_time")));
            task.setEndTime(endTime);
            task.setStatus(taskList.getJSONObject(i).getString("status"));
            task.setType(taskList.getJSONObject(i).getString("type"));
            if(status.equals("DONE") &&(nodeId.equals("35271bfe3d60add6afa196b684643248")|| nodeId.equals("2d22f3ce1f10d7e872ddef0135db8c8d")
            || nodeId.equals("642da83a24acf6fd8fcbdf3b3f85d053") || nodeId.equals("b01dda645e3d5c1c576af4b3ff2605e8")
            || nodeId.equals("27105dc3bbdfe564c6aba773b4742b6a"))){
                //查询审批所对应的明细数据
                CostEstimationApprovalMain main = costEstimationApprovalMainService.selectByInstanceCode(instanceCode);
                Long id = main.getId();
                List<CostEstimationApprovalDetails> details = costEstimationApprovalDetailsService.selectByMainId(id);
                for (int j = 0; j < details.size(); j++) {
                    Long detailId = details.get(j).getId();
                    //通过会计节点获取审批业务节点node
                    ApprovalNode node = costEstimationApprovalDetailsService.selectWorkhorseByLeader(nodeId);
                    CostEstimationApprovalDetailsFlow flow = new CostEstimationApprovalDetailsFlow();
                    flow.setApprovalDetailsId(detailId);

//                    CostEstimationApprovalDetailsFlow detailsFlow = flowService.selectDetailsFlow(flow);
                    String workhorseNode = node.getWorkhorseNode();
                    flow.setDef2(workhorseNode);
                    flow.setApprovalStatus(0L);
                    log.info("flow:{}", flow);
                    int result = flowService.updateStatus(flow);
                    if (result <= 0) {
                        throw new RuntimeException("审批人节点撤回状态更新失败,请联系财务信息部李旗！");
                    }
                }
            }
            instanceService.insertTask(task);

            System.out.println("Instance Code: " + instanceCode);
            System.out.println("审批实例数据："+ instance);
        }

        // 插入时间线
        JSONArray timelineList = approval.getJSONArray("timeline");
        for (int k = 0; k < timelineList.size(); k++) {
            JSONObject timeJson = timelineList.getJSONObject(k);
            String openId = timeJson.getString("open_id");
            String type = timeJson.getString("type");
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
        return AjaxResult.success(jsonObject);
    }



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

            costEstimationApprovalMainService.updateByInstanceCode(instance);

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

//            // 插入时间线
//            JSONArray timelineList = data.getJSONArray("timeline");
//            for (int k = 0; k < timelineList.size(); k++) {
//                JSONObject timeJson = timelineList.getJSONObject(k);
//                CostEstimationApprovalTimeline timeline = new CostEstimationApprovalTimeline();
//                timeline.setInstanceCode(instance.getInstanceCode());
//                timeline.setCreateTime(DateUtils.formatTimestamp(timeJson.getLong("create_time")));
//                timeline.setType(timeJson.getString("type"));
//                timeline.setNodeKey(timeJson.getString("node_key"));
//                timeline.setTaskId(timeJson.getString("task_id"));
//                timeline.setOpenId(timeJson.getString("open_id"));
//                timeline.setUserId(timeJson.getString("user_id"));
//                instanceService.insertTimeline(timeline);
//            }
            System.out.println("Instance Code: " + code);
            System.out.println("审批状态："+approvalStatus);
        }
        return AjaxResult.success("成功保存审批实例及关联数据");
    }




    @PostMapping("/subScribe")
    @Anonymous
    public AjaxResult subscribeApproval() {
        String approvalCode = feishuConfig.getApprovalCodeNew();
        // 1. 获取token
        String token = approvalService.getAccessToken();
        if (StringUtils.isEmpty(token)) {
            return AjaxResult.error("获取飞书token失败");
        }

        // 2. 设置请求头和URL
        String url = "https://open.feishu.cn/open-apis/approval/v4/approvals/" + approvalCode + "/subscribe";

        // 3. 构建请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 4. 发送请求（空body用HttpEntity包装）
        HttpEntity<String> requestEntity = new HttpEntity<>("{}", headers);
        ResponseEntity<String> responseEntity = restTemplate.postForEntity(url, requestEntity, String.class);

        // 5. 处理响应
        String responseBody = responseEntity.getBody();
        if (responseBody.contains("\"code\":0")) {
            log.info("审批订阅成功 | approvalCode: {}", approvalCode);
            return AjaxResult.success("订阅成功");
        } else {
            log.error("审批订阅失败 | approvalCode: {}, response: {}", approvalCode, responseBody);
            return AjaxResult.error("订阅失败: " + responseBody);
        }
    }

    /**
     * 获取审批进度
     * @param instanceCode
     * @return
     */
    @GetMapping("/getProgress")
    public AjaxResult getProgress(String instanceCode) {
        if (StringUtils.isEmpty(instanceCode)){
            return AjaxResult.error("审批实例code为空");
        }
        ApprovalStatusDTO approvalStatus = instanceService.getApprovalStatus(instanceCode);
        return AjaxResult.success(approvalStatus);
    }


}
