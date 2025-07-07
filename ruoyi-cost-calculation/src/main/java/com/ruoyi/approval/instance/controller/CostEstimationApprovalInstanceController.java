package com.ruoyi.approval.instance.controller;

import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approval.instance.domain.CostEstimationApprovalInstance;
import com.ruoyi.approval.instance.service.ICostEstimationApprovalInstanceService;
import com.ruoyi.common.IdGenerator;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.uuid.IdUtils;
import com.ruoyi.feishu.service.FeishuApprovalService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.persistence.Id;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping
@Slf4j
public class CostEstimationApprovalInstanceController extends BaseController {

    @Autowired
    private FeishuApprovalService approvalService;

    @Autowired
    private ICostEstimationApprovalInstanceService instanceService;


    @PostMapping("/saveApprovals")
    @Anonymous
    public AjaxResult saveApprovals(@RequestParam String approvalCode) {
        JSONObject result = approvalService.searchApprovalInstancesByCode(approvalCode);
        // 获取 result.getJSONObject("data") 对象
        JSONObject data = result.getJSONObject("data");

        // 获取 instance_list 数组
        JSONArray instanceList = data.getJSONArray("instance_list");

        // 遍历数组，提取每个 instance 的 code 字段
        for (int i = 0; i < instanceList.size(); i++) {
            JSONObject item = instanceList.getJSONObject(i);
            JSONObject instance = item.getJSONObject("instance");
            String code = instance.getString("code");
            JSONObject approvalStatus = approvalService.getApprovalStatus(code);
            System.out.println("Instance Code: " + code);
            System.out.println("审批状态："+approvalStatus);
        }

//        JSONArray instanceList = result.getJSONObject("data").getJSONArray("instance_list");
//
//        List<CostEstimationApprovalInstance> instances = new ArrayList<>();
//        for (int i = 0; i < instanceList.size(); i++) {
//            JSONObject item = instanceList.getJSONObject(i);
//
//            JSONObject approval = item.getJSONObject("approval");
//            JSONObject instance = item.getJSONObject("instance");
//
//            CostEstimationApprovalInstance entity = new CostEstimationApprovalInstance();
//            String id = IdUtils.generateSnowflakeId();
//            entity.setId(id); // 假设你有 ID 生成器
//            entity.setApprovalId(approval.getString("approval_id"));
//            entity.setApprovalCode(approval.getString("code"));
//            entity.setApprovalName(approval.getString("name"));
//            entity.setGroupName(item.getJSONObject("group").getString("name"));
//            entity.setInstanceCode(instance.getString("code"));
//            entity.setSerialId(instance.getString("serial_id"));
//
//            // 时间戳转成 yyyy-MM-dd HH:mm:ss 格式
//            entity.setStartTime(DateUtils.formatTimestamp(instance.getLong("start_time")));
//            entity.setEndTime(DateUtils.formatTimestamp(instance.getLong("end_time")));
//
//            entity.setStatus(instance.getString("status"));
//            entity.setUserId(instance.getString("user_id"));
//            entity.setTitle(instance.getString("title"));
//            entity.setExtra(JSONObject.parseObject(instance.getString("extra")));
//
//            instances.add(entity);
//        }
//
//        int count = instanceService.saveAll(instances);
//        return AjaxResult.success("成功保存 " + count + " 条审批实例");
        return AjaxResult.success("成功保存 " + result.getJSONObject("data").getJSONArray("instance_list").size() + " 条审批实例");
    }

    @Scheduled(cron = "0 0/5 * * * ?") // 每5分钟执行一次
    public void syncApprovalInstances() {
        String approvalCode = "3D43E545-7892-4BF4-B9B3-A681F2EA83F4";
        JSONObject result = approvalService.searchApprovalInstancesByCode(approvalCode);
        JSONArray instanceList = result.getJSONObject("data").getJSONArray("instance_list");

        List<CostEstimationApprovalInstance> instances = new ArrayList<>();
        List<String> instanceCodes = new ArrayList<>();

        for (int i = 0; i < instanceList.size(); i++) {
            JSONObject item = instanceList.getJSONObject(i);
            JSONObject approval = item.getJSONObject("approval");
            JSONObject instance = item.getJSONObject("instance");

            String instanceCode = instance.getString("code");
            instanceCodes.add(instanceCode);
        }

        // 查询已存在的 instance_code
        List<String> existCodes = instanceService.findExistInstanceCodes(instanceCodes);
        log.info("执行啦===^v^===超开心");
        for (int i = 0; i < instanceList.size(); i++) {
            JSONObject item = instanceList.getJSONObject(i);
            JSONObject approval = item.getJSONObject("approval");
            JSONObject instance = item.getJSONObject("instance");

            String instanceCode = instance.getString("code");

            if (existCodes.contains(instanceCode)) {
                continue; // 已存在，跳过插入
            }

            CostEstimationApprovalInstance entity = new CostEstimationApprovalInstance();
            String id = IdUtils.generateSnowflakeId();
            entity.setId(id);
            entity.setApprovalId(approval.getString("approval_id"));
            entity.setApprovalCode(approval.getString("code"));
            entity.setApprovalName(approval.getString("name"));
            entity.setGroupName(item.getJSONObject("group").getString("name"));
            entity.setInstanceCode(instance.getString("code"));
            entity.setSerialId(instance.getString("serial_id"));

            String startTime = DateUtils.formatTimestamp(instance.getLong("start_time"));
            String endTime = DateUtils.formatTimestamp(instance.getLong("end_time"));
            entity.setStartTime(startTime);
            entity.setEndTime(endTime);

            entity.setStatus(instance.getString("status"));
            entity.setUserId(instance.getString("user_id"));
            entity.setTitle(instance.getString("title"));
            entity.setExtra(JSONObject.parseObject(instance.getString("extra")));

            instances.add(entity);
        }

        if (!instances.isEmpty()) {
            instanceService.saveAll(instances);
        }
    }


}
