package com.ruoyi.flowable.listener;

import com.lark.oapi.Client;
import com.lark.oapi.service.im.v1.model.CreateMessageReq;
import com.lark.oapi.service.im.v1.model.CreateMessageReqBody;
import com.lark.oapi.service.im.v1.model.CreateMessageResp;
import com.ruoyi.common.utils.ApiWorkdayCalculator;
import com.ruoyi.common.utils.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.el.FixedValue;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.flowable.engine.impl.el.JuelExpression;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 飞书消息发送执行监听器
 */
@Slf4j
@Component
public class FeishuStartMsExecutionListener implements ExecutionListener {
    private String  appId = "cli_a76b450c2fe3100c";
    private String  appSecret =  "OnhtB20SMnTRFkiBjvE35cbo0Ku3behB";


    private FixedValue content;
    private FixedValue userIds;

    //审批编号
    private JuelExpression approvalNo;


    @Override
    public void notify(DelegateExecution execution) {
        try {
            String eventName = execution.getEventName();
            if (EVENTNAME_START.equals(eventName)) {
                // 流程启动时处理逻辑
                handleProcessStart(execution);
            } else if (EVENTNAME_END.equals(eventName)) {
                // 流程结束时处理逻辑

            }
        } catch (Exception e) {
            log.error("执行监听器处理失败", e);
        }
    }

    private void handleProcessStart(DelegateExecution execution) {

        log.info("流程启动监听 - 实例ID: {}, 定义ID: {}",
                 execution.getProcessInstanceId(), execution.getProcessDefinitionId());
        // 验证配置
        if (!validateFeishuConfig()) {
            log.warn("飞书配置未正确设置，跳过消息发送");
            return;
        }
        try {
            // 消息体
            String contentStr = content.getValue(execution).toString();
            // 获取用户ID列表
            String userIdsStr = userIds.getValue(execution).toString();
            if (userIdsStr == null || userIdsStr.trim().isEmpty()) {
                log.warn("未配置接收用户ID，跳过消息发送");
                return;
            }

            String[] userIdArray = userIdsStr.split(",");
            if (userIdArray.length == 0) {
                log.warn("用户ID列表为空，跳过消息发送");
                return;
            }

            // 审批编号
            String approvalNo1  = approvalNo.getValue(execution).toString();


            // 构造消息内容
            LocalDateTime localDateTime = DateUtils.toLocalDateTime(new Date());
            LocalDateTime tomorrow = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
            String submitTime = tomorrow.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            String msg = buildProcessUrl(contentStr,approvalNo1, submitTime);
            // 给每个用户发送消息
            int successCount = 0;
            int totalCount = userIdArray.length;

            for (String userId : userIdArray) {
                String trimmedUserId = userId.trim();
                if (!trimmedUserId.isEmpty()) {
                    try {
                        sendFeishuMessage(trimmedUserId, submitTime, msg);
                        successCount++;
                    } catch (Exception e) {
                        log.error("发送消息给用户 {} 失败: {}", trimmedUserId, e.getMessage());
                    }
                }
            }

            log.info("消息发送完成: 成功 {}/{}", successCount, totalCount);

        } catch (Exception e) {
            log.error("处理流程启动事件失败", e);
        }
    }

    private String buildProcessUrl(String contentStr, String approvalNo1, String submitTime) {



        // 构造流程详情URL
        String formatUrl = String.format("https://pricetest.xajuzi.com/flowable/task/detail?appNO=%s", approvalNo1);
        String replaceStr = contentStr.replace("${field102}", approvalNo1).replace("${now()}", submitTime).replace("${url}", formatUrl);

        return replaceStr;
    }

    /**
     * 验证飞书配置是否正确
     */
    private boolean validateFeishuConfig() {
        if (appId == null || appId.trim().isEmpty()) {
            log.error("飞书APP_ID未配置");
            return false;
        }
        if (appSecret == null || appSecret.trim().isEmpty()) {
            log.error("飞书APP_SECRET未配置");
            return false;
        }
        return true;
    }

    /**
     * 发送飞书消息的核心方法
     */
    private void sendFeishuMessage(String userId, String submitTime, String msg) {
        try {
            sendMessageViaRestApi(userId, submitTime, msg);
            log.info("成功发送飞书消息给用户: {}", userId);
        } catch (Exception e) {
            log.error("发送飞书消息给用户 {} 失败", userId, e);
            throw e; // 重新抛出异常以便上层处理
        }
    }
    /**
     * 通过REST API发送飞书消息
     */
    private void sendMessageViaRestApi(String userId, String submitTime, String msg) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
        Client client = Client.newBuilder(appId, appSecret).build();
        // 创建请求对象
        CreateMessageReq req = CreateMessageReq.newBuilder()
                .receiveIdType("user_id")
                .createMessageReqBody(CreateMessageReqBody.newBuilder()
                        .receiveId(userId)
                        .msgType("text")
                        .content("{\"text\":\"" + escapeJson(msg) + "\"}")
                        .build())
                .build();
        // 发起请求
        CreateMessageResp resp = null;
        try {
            resp = client.im().v1().message().create(req);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 处理服务端错误
        if (!resp.success()) {
            String errorMsg = String.format("飞书API调用失败 - code:%s, msg:%s, reqId:%s",
                    resp.getCode(), resp.getMsg(), resp.getRequestId());
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }

        log.debug("飞书消息发送成功 - 用户: {}, 请求ID: {}", userId, resp.getRequestId());
    }

    /**
     * 构建飞书消息内容
     */
    private String buildFeishuMessageContent(String userId, String submitTime, String url) {
        return String.format("您好！\n您有新的成本测算生产工时上报待提交。\n" +
                "请于 %s 前通过业财平台提交。\n" +
                "点击链接：%s 进行跳转\n" +
                "（这是一条自动通知，请勿回复）", submitTime, url);
    }

    /**
     * 转义JSON字符串中的特殊字符
     */
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}