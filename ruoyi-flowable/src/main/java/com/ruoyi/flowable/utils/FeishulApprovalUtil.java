package com.ruoyi.flowable.utils;


import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.flowable.dto.BotMessageDTO;
import com.ruoyi.flowable.dto.InstanceDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;


@Slf4j
public class FeishulApprovalUtil {

    @Value("${app.appId}")
    private String appId;

    @Value("${app.appSecret}")
    private String appSecret;

    //自定义Code
    private  static final String approvalCode = "E3FE1B3B-4CAF-4EC8-A5AC-36F43D1031D6";

    private static final String FEISHU_API = "https://open.feishu.cn/open-apis";

    // 缓存租户令牌
    private static String tenantToken;
    // 令牌过期时间（默认2小时，实际以返回为准）
    private static long expireTime;
    // 锁
    private final ReentrantLock lock = new ReentrantLock();

    /**
     * 获取有效的租户令牌
     */
    public String getTenantAccessToken() {
        // 令牌未过期直接返回
        if (StringUtils.isNotBlank(tenantToken) && System.currentTimeMillis() < expireTime) {
            return tenantToken;
        }

        lock.lock();
        try {
            // 双重检查
            if (StringUtils.isNotBlank(tenantToken) && System.currentTimeMillis() < expireTime) {
                return tenantToken;
            }

            // 构建请求
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> params = new HashMap<>();
            params.put("app_id", appId);
            params.put("app_secret", appSecret);

            String url = FEISHU_API + "/auth/v3/tenant_access_token/internal";
            String response = HttpUtil.post(url, JSONUtil.toJsonStr(params));

            JSONObject responseJson = JSONUtil.parseObj(response);
            if (responseJson.getInt("code") == 0) {
                tenantToken = responseJson.getStr("tenant_access_token");
                // 过期时间：当前时间 + 有效期（秒）- 预留100秒
                expireTime = System.currentTimeMillis() + (responseJson.getLong("expire") - 100) * 1000;
                return tenantToken;
            } else {
                throw new RuntimeException("获取飞书令牌失败：" + responseJson.getStr("msg"));
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * 创建三方审批定义（只需调用一次）
     */
    public String createApprovalCode() {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("approval_name", "审批流程名");
            request.put("approval_code", approvalCode);

            // 审批节点配置
            Map<String, Object> nodeConfig = new HashMap<>();
            // 并行审批
            nodeConfig.put("type", "AND");
            // 外部节点
            nodeConfig.put("node_type", "EXTERNAL");

            List<Map<String, Object>> nodeList = new ArrayList<>();

            // 审批节点
            Map<String, Object> approveNode = new HashMap<>();
            approveNode.put("id", "APPROVE");
            approveNode.put("name", "审批节点");
            approveNode.put("node_type", "EXTERNAL");
            // 系统指定审批人
            approveNode.put("approver", "{\"type\":\"NONE\"}");
            nodeList.add(approveNode);

            // 抄送节点
            Map<String, Object> ccNode = new HashMap<>();
            ccNode.put("id", "CC");
            ccNode.put("name", "抄送节点");
            ccNode.put("node_type", "CC");
            ccNode.put("approver", "{\"type\":\"NONE\"}");
            nodeList.add(ccNode);

            nodeConfig.put("node_list", nodeList);
            request.put("node_config", nodeConfig);

            // 表单配置
            List<Map<String, Object>> formConfig = new ArrayList<>();
            //审批标题
            Map<String, Object> titleField = new HashMap<>();
            formConfig.add(titleField);

            //审批状态
            Map<String, Object> statusField = new HashMap<>();
            formConfig.add(statusField);

            request.put("form_config", formConfig);

            String url = FEISHU_API + "/approval/v4/external_approvals";
            String response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code") == 0) {
                String approvalCode = json.getJSONObject("data").getStr("approval_code");
                log.info("三方审批定义创建成功: {}", approvalCode);
                return approvalCode;
            }
            throw new RuntimeException("创建三方审批定义失败: " + response);

        } catch (Exception e) {
            log.error("创建三方审批定义异常", e);
            throw new RuntimeException("创建三方审批定义异常", e);
        }
    }

    /**
     * 同步三方审批实例（创建/更新）
     */
    public String syncApprovalCodeInstance(InstanceDTO instanceDTO) {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("approval_code", approvalCode);
            request.put("instance_code", instanceDTO.getInstanceCode());
            request.put("user_id", instanceDTO.getUserId());
            request.put("user_name", instanceDTO.getUserName());
            request.put("open_id", instanceDTO.getOpenId());
            request.put("department_id", instanceDTO.getDepartmentId());
            request.put("start_time", instanceDTO.getStartTime());
            request.put("end_time", instanceDTO.getEndTime());
            request.put("serial_number", instanceDTO.getSerialNumber());

            // 表单数据
            List<Map<String, Object>> formList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : instanceDTO.getFormData().entrySet()) {
                Map<String, Object> formItem = new HashMap<>();
                formItem.put("id", entry.getKey());
                formItem.put("type", "input");
                formItem.put("value", entry.getValue());
                formList.add(formItem);
            }
            request.put("form", formList);

            // 节点信息
            List<Map<String, Object>> tasks = new ArrayList<>();
            for (InstanceDTO.TaskNode task : instanceDTO.getTaskNodes()) {
                Map<String, Object> taskNode = new HashMap<>();
                taskNode.put("id", task.getId());
                taskNode.put("name", task.getName());
                taskNode.put("node_type", task.getNodeType());
                taskNode.put("custom_node_id", task.getCustomNodeId());
                taskNode.put("user_id", task.getUserId());
                taskNode.put("open_id", task.getOpenId());
                taskNode.put("status", task.getStatus());
                taskNode.put("start_time", task.getStartTime());
                taskNode.put("end_time", task.getEndTime());

                // 处理抄送节点
                if ("CC".equals(task.getNodeType())) {
                    List<Map<String, Object>> ccUsers = new ArrayList<>();
                    for (String ccUserId : task.getCcUsers()) {
                        Map<String, Object> ccUser = new HashMap<>();
                        ccUser.put("user_id", ccUserId);
                        ccUser.put("type", "CC");
                        ccUsers.add(ccUser);
                    }
                    taskNode.put("cc_list", ccUsers);
                }

                tasks.add(taskNode);
            }
            request.put("tasks", tasks);

            String url = FEISHU_API + "/approval/v4/external_instances";
            String response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code") == 0) {
                String instanceId = json.getJSONObject("data").getStr("instance_id");
                log.info("同步三方审批实例成功: {}", instanceId);
                return instanceId;
            }
            throw new RuntimeException("同步三方审批实例失败: " + response);

        } catch (Exception e) {
            log.error("同步三方审批实例异常", e);
            throw new RuntimeException("同步三方审批实例异常", e);
        }
    }

    /**
     * 校验三方审批实例
     */
    public boolean checkApprovalCodeInstance(String instanceCode) {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("instance_code", instanceCode);

            String url = FEISHU_API + "/approval/v4/external_instances/check";
            String response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            return json.getInt("code") == 0;

        } catch (Exception e) {
            log.error("校验三方审批实例异常", e);
            return false;
        }
    }

    /**
     * 发送审批Bot消息
     */
    public String sendBotMessage(BotMessageDTO messageDTO) {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("approval_code", messageDTO.getApprovalCode());
            request.put("instance_code", messageDTO.getInstanceCode());
            request.put("user_id", messageDTO.getUserId());
            request.put("open_id", messageDTO.getOpenId());
            request.put("msg_type", "interactive");

            // 构建卡片消息
            Map<String, Object> card = buildMessageCard(messageDTO);
            request.put("content", JSONUtil.toJsonStr(card));

            String url = "https://www.feishu.cn/approval/openapi/v1/message/send";
            String response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code") == 0) {
                String messageId = json.getJSONObject("data").getStr("message_id");
                log.info("发送审批Bot消息成功: {}", messageId);
                return messageId;
            }
            throw new RuntimeException("发送审批Bot消息失败: " + response);

        } catch (Exception e) {
            log.error("发送审批Bot消息异常", e);
            throw new RuntimeException("发送审批Bot消息异常", e);
        }
    }

    /**
     * 更新审批Bot消息
     */
    public void updateBotMessage(String messageId, BotMessageDTO messageDTO) {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("message_id", messageId);
            request.put("msg_type", "interactive");

            Map<String, Object> card = buildMessageCard(messageDTO);
            request.put("content", JSONUtil.toJsonStr(card));

            String url = "https://www.feishu.cn/approval/openapi/v1/message/update";
            HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute();

            log.info("更新审批Bot消息成功: {}", messageId);

        } catch (Exception e) {
            log.error("更新审批Bot消息异常", e);
        }
    }

    /**
     * 构建消息卡片（包含跳转链接）
     */
    private Map<String, Object> buildMessageCard(BotMessageDTO messageDTO) {
        Map<String, Object> card = new HashMap<>();

        // 卡片头部
        Map<String, Object> header = new HashMap<>();

        // 卡片内容
        List<Map<String, Object>> elements = new ArrayList<>();

        // 标题
        Map<String, Object> titleElement = new HashMap<>();
        titleElement.put("tag", "div");
        elements.add(titleElement);

        // 跳转按钮
        Map<String, Object> actionElement = new HashMap<>();
        actionElement.put("tag", "action");

        List<Map<String, Object>> actions = new ArrayList<>();
        Map<String, Object> button = new HashMap<>();
        button.put("tag", "button");
        button.put("type", "primary");
        actions.add(button);

        actionElement.put("actions", actions);
        elements.add(actionElement);

        // 审批状态
        Map<String, Object> statusElement = new HashMap<>();
        statusElement.put("tag", "note");

        List<Map<String, Object>> statusElements = new ArrayList<>();
        Map<String, Object> statusText = new HashMap<>();
        statusText.put("tag", "lark_md");
        statusText.put("content", String.format("**状态**: %s", messageDTO.getStatus()));
        statusElements.add(statusText);

        statusElement.put("elements", statusElements);
        elements.add(statusElement);

        card.put("header", header);
        card.put("elements", elements);

        return card;
    }

    /**
     * 发送抄送通知消息
     */
    public void sendCcNotification(String instanceCode, List<String> ccUserIds,
                                   String title, String content) {
        for (String userId : ccUserIds) {
            BotMessageDTO messageDTO = new BotMessageDTO();
            messageDTO.setUserId(userId);
            messageDTO.setTitle("抄送通知: " + title);
            messageDTO.setContent(content);
            messageDTO.setStatus("已抄送");
            messageDTO.setTaskUrl(buildProcessUrl(instanceCode));

            try {
                sendBotMessage(messageDTO);
            } catch (Exception e) {
                log.error("发送抄送通知失败，userId: {}", userId, e);
            }
        }
    }

    private String buildTaskUrl(String taskId) {
        return String.format("https://your-system.com/approval/task?taskId=%s", taskId);
    }

    private String buildProcessUrl(String instanceCode) {
        return String.format("https://your-system.com/approval/process?instanceCode=%s",
                instanceCode);
    }

}