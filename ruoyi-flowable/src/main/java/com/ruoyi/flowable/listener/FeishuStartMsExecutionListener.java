package com.ruoyi.flowable.listener;

import com.lark.oapi.Client;
import com.lark.oapi.service.im.v1.model.CreateMessageReq;
import com.lark.oapi.service.im.v1.model.CreateMessageReqBody;
import com.lark.oapi.service.im.v1.model.CreateMessageResp;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.ApiWorkdayCalculator;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SpringUtil;
import com.ruoyi.flowable.config.AppConfig;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.el.FixedValue;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.flowable.engine.impl.el.JuelExpression;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.sql.DataSource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 *
 * 飞书消息发送执行监听器
 */
@Slf4j
@Component
public class FeishuStartMsExecutionListener implements ExecutionListener {
    private String  appId = "cli_a76b450c2fe3100c";
    private String  appSecret =  "OnhtB20SMnTRFkiBjvE35cbo0Ku3behB";
    private JuelExpression subUserId;
    private FixedValue content;
    private FixedValue userIds;

    //审批编号
    private JuelExpression approvalNo;


    private AppConfig appConfig = SpringUtil.getBean(AppConfig.class);
    private SysUserMapper sysUserMapper = SpringUtil.getBean(SysUserMapper.class);
    private static Client feishuClient; // 单例Client
    private static Executor feishuMsgExecutor; // 静态线程池

    /**
     * 无参构造函数 - Flowable反射实例化需要
     */
    public FeishuStartMsExecutionListener() {
        // Spring会在构造函数后调用@PostConstruct方法进行初始化
    }

    /**
     * 初始化单例Client和线程池 - Spring注入后执行
     */
    @PostConstruct
    public void init() {
        if (feishuClient == null) {
            feishuClient = Client.newBuilder(appId, appSecret).build();
        }
        if (feishuMsgExecutor == null) {
            feishuMsgExecutor = (Executor) SpringUtil.getBean("feishuMsgExecutor");
        }
    }



    @Override
    @Async("feishuMsgExecutor")
    public void notify(DelegateExecution execution) {
        try {
            String eventName = execution.getEventName();
            if (EVENTNAME_START.equals(eventName)) {
                // 流程启动时异步处理逻辑
                handleProcessStartAsync(execution);
            } else if (EVENTNAME_END.equals(eventName)) {
                // 流程结束时处理逻辑
                // 可以在这里添加其他异步处理
            }
        } catch (Exception e) {
            log.error("执行监听器异步处理失败", e);
        }
    }

    /**
     * 异步处理流程启动事件
     */
    private void handleProcessStartAsync(DelegateExecution execution) {
        // 完全异步，不等待结果
        CompletableFuture.runAsync(() -> {
            try {
                handleProcessStart(execution);
            } catch (Exception e) {
                log.error("异步处理流程启动事件失败", e);
            }
        }, feishuMsgExecutor);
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
            // 审批编号
            String approvalNo1  = approvalNo.getValue(execution).toString();
            // 消息体
            String contentStr = content.getValue(execution).toString();
            // 获取用户ID列表
            String userIdsStr = userIds.getValue(execution).toString();
            //发起人ID
            String subUserIds =subUserId!=null? subUserId.getValue(execution).toString():"";

            // 构造消息内容
            LocalDateTime localDateTime = DateUtils.toLocalDateTime(new Date());
            LocalDateTime tomorrow = ApiWorkdayCalculator.calculateTPlusOneWorkday(localDateTime);
            String submitTime = tomorrow.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            //根据发起人ID获取用户信息
            SysUser sysUser = sysUserMapper.selectUserById(subUserIds);



            if (userIdsStr == null || userIdsStr.trim().isEmpty()) {
                log.warn("未配置接收用户ID，跳过消息发送");
                return;
            }

            String[] userIdArray = userIdsStr.split(",");
            if (userIdArray.length == 0) {
                log.warn("用户ID列表为空，跳过消息发送");
                return;
            }

            // 预构建消息内容
            String msg = sysUser != null ?
                buildProcessUrl(contentStr, approvalNo1, submitTime, sysUser) :
                buildProcessUrl(contentStr, approvalNo1, submitTime);

            // 异步发送所有消息（完全不等待结果，最快返回）
            int totalCount = userIdArray.length;
            for (String userId : userIdArray) {
                String trimmedUserId = userId.trim();
                if (!trimmedUserId.isEmpty()) {
                    CompletableFuture.runAsync(() -> {
                        try {
                            sendFeishuMessage(trimmedUserId, msg);
                        } catch (Exception e) {
                            log.error("发送消息给用户 {} 失败: {}", trimmedUserId, e.getMessage());
                        }
                    }, feishuMsgExecutor);
                }
            }

            log.info("异步消息发送任务已提交，总用户数: {}", totalCount);

        } catch (Exception e) {
            log.error("处理流程启动事件失败", e);
        }
    }

    private String buildProcessUrl(String contentStr, String approvalNo1, String submitTime) {
        // 构造流程详情URL

        try {
            String formatUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format(
                                    appConfig.getPrefixUrl()+"cost/approval-item/approval/%s",
                                    approvalNo1
                            ),
                            StandardCharsets.UTF_8.toString()
                    )
            );
            String replaceStr = contentStr.replace("${field102}", approvalNo1).replace("${now()}", submitTime).replace("${url}", formatUrl);
            return replaceStr;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }

    private String buildProcessUrl(String contentStr, String approvalNo1,String submitTime, SysUser sysUser) {
        // 构造流程详情URL
        try {
            String formatUrl = String.format(
                    "https://applink.feishu.cn/client/web_url/open?app_id=cli_a76b450c2fe3100c&url=%s",
                    URLEncoder.encode(
                            String.format(
                                    appConfig.getPrefixUrl()+"/cost/approval-item/approval/%s",
                                    approvalNo1
                            ),
                            StandardCharsets.UTF_8.toString()
                    )
            );


            log.info("准备查询从库获取产品名称，审批单号: {}", approvalNo1);

            // 直接使用从库数据源执行查询
            javax.sql.DataSource slaveDataSource = (DataSource) SpringUtil.getBean("slaveDataSource");
            java.sql.Connection conn = null;
            String productNames = null;

            try {
                conn = slaveDataSource.getConnection();
                java.sql.PreparedStatement pstmt = conn.prepareStatement(
                    "SELECT GROUP_CONCAT(d.product_name) AS productNames " +
                    "FROM cost_estimation_approval_details d " +
                    "INNER JOIN cost_estimation_approval_main m ON d.approval_id = m.id " +
                    "WHERE m.approval_no = ?");
                pstmt.setString(1, approvalNo1);
                java.sql.ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    productNames = rs.getString("productNames");
                }
                rs.close();
                pstmt.close();
                log.info("从库查询结果 - 产品名称: {}", productNames);
            } catch (Exception e) {
                log.error("从库查询失败: {}", e.getMessage());
                log.info("使用主库查询结果 - 产品名称: {}", productNames);
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (java.sql.SQLException e) {
                        log.error("关闭数据库连接失败: {}", e.getMessage());
                    }
                }
            }
            String replaceStr = contentStr.replace("${subUser}", sysUser.getNickName()).replace("${products}", productNames).replace("${now()}", submitTime).replace("${url}", formatUrl);

            return replaceStr;
        } catch (UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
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
    private void sendFeishuMessage(String userId, String msg) {
        try {
            sendMessageViaRestApi(userId, msg);
            log.info("成功发送飞书消息给用户: {}", userId);
        } catch (Exception e) {
            log.error("发送飞书消息给用户 {} 失败", userId, e);
            // 异步处理中不抛出异常，只记录日志
        }
    }

    /**
     * 通过REST API发送飞书消息
     */
    private void sendMessageViaRestApi(String userId, String msg) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("用户ID不能为空");
        }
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
            resp = feishuClient.im().v1().message().create(req);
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