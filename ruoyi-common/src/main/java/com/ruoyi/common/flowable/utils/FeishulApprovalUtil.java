package com.ruoyi.common.flowable.utils;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.ruoyi.common.flowable.dto.BotMessageDTO;
import com.ruoyi.common.flowable.dto.InstanceDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;


@Slf4j
@Component
public class FeishulApprovalUtil {

    @Value("${app.appId}")
    private String appId;

    @Value("${app.appSecret}")
    private String appSecret;

    private String approvalCode="FCDDA8B1-3663-4B25-A737-1C9E6E79AD87";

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
            request.put("approval_name", "成本测算审批流测试");
            request.put("approval_code", approvalCode);
            request.put("group_code", "work_group");
            request.put("external", new JSONObject());

            String url = FEISHU_API + "/approval/v4/external_approvals";
            String response = HttpUtil.createPost(url)
                    .header("Authorization", "Bearer " + token)
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(request))
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            if (json.getInt("code") == 0) {
                approvalCode = json.getJSONObject("data").getStr("approval_code");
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
    public String syncInstance(InstanceDTO instanceDTO) {
        try {
            String token = getTenantAccessToken();

            Map<String, Object> request = new HashMap<>();
            request.put("approval_code", approvalCode);
            request.put("status", instanceDTO.getStatus());
            request.put("instance_id", instanceDTO.getInstanceId());
            request.put("user_id", instanceDTO.getUserId());
            request.put("user_name", instanceDTO.getUserName());
            request.put("start_time", instanceDTO.getStartTime());
            request.put("end_time", instanceDTO.getEndTime());
            request.put("update_time", System.currentTimeMillis());
            request.put("display_method", "BROWSER");
            request.put("update_mode", "REPLACE");

            // 审批实例链接信息
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("pc_link", instanceDTO.getPcUrl());
            request.put("links", jsonObject);

            // 国际化文案
            List<Map<String, Object>> i8nList = new ArrayList<>();
            Map<String, Object> i8nItem = new HashMap<>();
            i8nItem.put("locale", "zh-CN");
            i8nItem.put("is_default", true);
            List<Map<String, Object>> textList = new ArrayList<>();
            Map<String, Object> textItem = new HashMap<>();
            textItem.put("key", "@i18n@1");
            textItem.put("value", "people");
            textList.add(textItem);
            i8nItem.put("texts", textList);
            i8nList.add(i8nItem);
            request.put("i18n_resources", i8nList);

            // 表单数据
            List<Map<String, Object>> formList = new ArrayList<>();
            for (Map.Entry<String, Object> entry : instanceDTO.getFormData().entrySet()) {
                Map<String, Object> formItem = new HashMap<>();
                formItem.put("value", entry.getKey() + ":" + entry.getValue());
                formList.add(formItem);
            }
            request.put("form", formList);

            // 普通节点信息
            List<Map<String, Object>> tasks = new ArrayList<>();
            for (InstanceDTO.TaskNode task : instanceDTO.getTaskNodes()) {
                Map<String, Object> taskNode = new HashMap<>();
                taskNode.put("task_id", task.getId());
                taskNode.put("user_id", task.getUserId());
                taskNode.put("title", instanceDTO.getTitle());
                JSONObject jsonObj = new JSONObject();
                jsonObj.put("pc_link", instanceDTO.getPcUrl());
                taskNode.put("links", jsonObj);
                taskNode.put("status", task.getStatus());
                taskNode.put("create_time", task.getStartTime());
                taskNode.put("update_time", System.currentTimeMillis());
                taskNode.put("end_time", 0L);
                tasks.add(taskNode);
            }
            request.put("task_list", tasks);

            // 抄送节点
            List<Map<String, Object>> ccUsers = new ArrayList<>();
            // 处理抄送节点
            if (CollectionUtil.isNotEmpty(instanceDTO.getCcUsers())) {
                for (String ccUserId : instanceDTO.getCcUsers()) {
                    Map<String, Object> ccUser = new HashMap<>();
                    ccUser.put("title", instanceDTO.getTitle());
                    ccUser.put("cc_id", UUID.randomUUID().toString());
                    ccUser.put("user_id", ccUserId);
                    ccUser.put("read_status", "UNREAD");
                    ccUser.put("create_time", System.currentTimeMillis());
                    ccUser.put("update_time", System.currentTimeMillis());
                    JSONObject jsonObj = new JSONObject();
                    jsonObj.put("pc_link", instanceDTO.getPcUrl());
                    ccUser.put("links", jsonObj);
                    ccUsers.add(ccUser);
                }
            }
            request.put("cc_list", ccUsers);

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
            request.put("template_id", "1021");
            request.put("user_id", messageDTO.getUserId());
            request.put("uuid", messageDTO.getUuid());
            request.put("custom_title", "@i18n@1");
            request.put("custom_content", "@i18n@2");

            //操作区
            List<Map<String, Object>> actionList = new ArrayList<>();
            Map<String, Object> actionItem = new HashMap<>();
            actionItem.put("action_name", "@i18n@3");
            actionItem.put("url", messageDTO.getTaskUrl());
            actionItem.put("android_url", messageDTO.getTaskUrl());
            actionItem.put("ios_url", messageDTO.getTaskUrl());
            actionItem.put("pc_url", messageDTO.getTaskUrl());
            actionList.add(actionItem);
            request.put("actions", actionList);
            // 国际化文案
            List<Map<String, Object>> i8nList = new ArrayList<>();
            Map<String, Object> i8nItem = new HashMap<>();
            i8nItem.put("locale", "zh-CN");
            i8nItem.put("is_default", true);
            Map<String, Object> textItem = new HashMap<>();
            textItem.put("@i18n@1", messageDTO.getTitle());
            textItem.put("@i18n@2", messageDTO.getContent());
            textItem.put("@i18n@3", "操作");
            i8nItem.put("texts",textItem);
            i8nList.add(i8nItem);
            request.put("i18n_resources", i8nList);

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