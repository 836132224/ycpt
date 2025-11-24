package com.ruoyi.feishu.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonParser;
import com.lark.oapi.Client;
import com.lark.oapi.core.utils.Jsons;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReq;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserReqBody;
import com.lark.oapi.service.contact.v3.model.BatchGetIdUserResp;
import com.lark.oapi.service.contact.v3.model.UserContactInfo;
import com.ruoyi.api.feishu.FeishuApprovalApi;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.FeishuApiException;
import com.ruoyi.common.utils.ApprovalNumberUtil;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.dto.ApprovalBotMessageDTO;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.mapper.PriceContractApplicationMainMapper;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismFillingMain;
import com.ruoyi.pricemechanismfillingmain.mapper.PriceMechanismFillingMainMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class FeishuApprovalServiceImpl implements FeishuApprovalService {

    @Autowired
    private FeishuConfig feishuConfig;

    private static final String FEISHU_API = "https://open.feishu.cn/open-apis";

    // 飞书API配置
    private static final String FEISHU_API_URL = "https://open.feishu.cn/open-apis/approval/v4/instances/";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private PriceMechanismFillingMainMapper priceMechanismFillingMainMapper;

    private FeishuApprovalApi  feishuApprovalApi;


    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    private static final String WITHDRAW_URL =
            "https://open.feishu.cn/open-apis/corehr/v2/process_withdraw/{process_id}";

    //退回审批
    private static final String SPECIFIED_ROLLBACK_URL =
            "https://open.feishu.cn/open-apis/approval/v4/instances/specified_rollback";

    private String feishuApiUrl = "https://open.feishu.cn/open-apis";

    @Autowired
    private ApprovalNumberUtil approvalNumberUtil;

    @Autowired
    private PriceContractApplicationMainMapper priceContractApplicationMainMapper;

    /**
     * 调用飞书API通用方法
     */
    @Override
    public String callFeishuApi(String url, HttpMethod method,
                                Object body, String accessToken) {
        try {
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            headers.setContentType(MediaType.APPLICATION_JSON);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    method,
                    new HttpEntity<>(body, headers),
                    String.class
            );

            // 处理响应
            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            } else {
                throw new RuntimeException("飞书接口调用失败: " + response.getBody());
            }
        } catch (Exception e) {
            throw new RuntimeException("调用飞书API异常: " + e.getMessage());
        }
    }

    @Override
    public boolean cancelApprovalInstance(String approvalCode, String instanceCode, String userId) {
        try {
            String accessToken = getAccessToken();
            String url = "https://www.feishu.cn/approval/openapi/v2/instance/cancel";

            // 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + accessToken);

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("approval_code", approvalCode);
            requestBody.put("instance_code", instanceCode);
            requestBody.put("user_id", userId);

            // 创建请求实体
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            // 发送POST请求
            ResponseEntity<String> responseEntity = restTemplate.postForEntity(
                    url,
                    requestEntity,
                    String.class
            );

            // 处理响应
            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                return true;
//                String responseBody = responseEntity.getBody();
//                Map<String, Object> responseMap = objectMapper.readValue(responseBody, Map.class);
//                boolean result = "success".equalsIgnoreCase((String) responseMap.get("result"));
//                return result;
            } else {
                log.error("飞书审批撤回失败，状态码：{}，响应：{}",
                        responseEntity.getStatusCodeValue(),
                        responseEntity.getBody());
                return false;
            }
        } catch (Exception e) {
            log.error("撤回审批实例失败", e);
            return false;
        }
    }


    /**
     * 退回审批实例
     * @param instanceCode 审批实例ID
     * @param userId 操作人ID
     * @param reason 退回原因
     * @return 是否退回成功
     */
    @Override
    public boolean rollbackApprovalInstance(String instanceCode,
                                            String taskId,
                                            String userId,
                                            String[] nodeKey) {
        try {
            // 1. 获取访问令牌
            String accessToken = getAccessToken();

            // 2. 获取审批实例详情（用于获取taskId和taskDefKey）

            // 3. 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("user_id", userId);
            requestBody.put("task_id", taskId); // 取第一个任务
            requestBody.put("reason", "系统退回");
            requestBody.put("task_def_key_list", nodeKey); // 退回至当前节点

            // 4. 构建请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + accessToken);

            // 5. 发送请求
            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(
                    SPECIFIED_ROLLBACK_URL, requestEntity, String.class);

            // 6. 处理响应
            if (response.getStatusCode().is2xxSuccessful()) {
                JsonNode rootNode = objectMapper.readTree(response.getBody());
                return rootNode.path("code").asInt() == 0;
            } else {
                log.error("退回审批失败，状态码：{}，响应：{}",
                        response.getStatusCodeValue(), response.getBody());
                return false;
            }
        } catch (Exception e) {
            log.error("退回审批实例异常", e);
            return false;
        }
    }


    // 缓存令牌及其过期时间
    private final ConcurrentHashMap<String, TokenInfo> tokenCache = new ConcurrentHashMap<>();

    private static class TokenInfo {
        String token;
        long expireTime;

        TokenInfo(String token, long expireTime) {
            this.token = token;
            this.expireTime = expireTime;
        }
    }

    @Override
    public JSONObject sendBotMessage(ApprovalBotMessageDTO dto) {
        JSONObject request = new JSONObject();
        request.put("approval_code", dto.getApprovalCode());
        request.put("node_id", dto.getNodeId());
        request.put("user_id", dto.getUserId());
        request.put("msg_type", dto.getMsgType());
        request.put("content", dto.getContent());

        return feishuApprovalApi.createBotMessage("Bearer " + getAccessToken(), request);
    }


    /**
     * 更新审批 Bot 消息
     */
    @Override
    public JSONObject updateBotMessage(String messageId, JSONObject newContent) {
        JSONObject request = new JSONObject();
        request.put("message_id", messageId);
        request.put("content", newContent);
        return feishuApprovalApi.updateBotMessage("Bearer " + getAccessToken(), request);
    }

    /**
     * 获取飞书应用访问令牌
     */
    @Override
    public String getAccessToken() {
        String cacheKey = "tenant_access_token";
        TokenInfo tokenInfo = tokenCache.get(cacheKey);
        if (tokenInfo != null && tokenInfo.expireTime > System.currentTimeMillis()) {
            return tokenInfo.token;
        }

        // 重新获取令牌
        String url = FEISHU_API + "/auth/v3/tenant_access_token/internal/";
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        Map<String, Object> body = new HashMap<>();
        body.put("app_id", feishuConfig.getAppId());
        body.put("app_secret", feishuConfig.getAppSecret());
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

        if (response.getStatusCode() == HttpStatus.OK) {
            Map<String, Object> responseBody = response.getBody();
            if (responseBody.containsKey("tenant_access_token") && responseBody.containsKey("expire")) {
                String tenantAccessToken = responseBody.get("tenant_access_token").toString();
                long expire = Long.parseLong(responseBody.get("expire").toString());
                long expireTime = System.currentTimeMillis() + (expire - 60) * 1000; // 提前1分钟过期
                tokenCache.put(cacheKey, new TokenInfo(tenantAccessToken, expireTime));
                return tenantAccessToken;
            }
        }
        log.error("Failed to get access token from Feishu API");
        return "error";
    }

    /**
     * 根据审批实例ID查询状态
     */
    public JSONObject getApprovalStatus(String instanceId) {
        String newUrl = FEISHU_API_URL+instanceId;
        String ACCESS_TOKEN = getAccessToken();
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + ACCESS_TOKEN); // 注意 Bearer 后有一个空格
        String response = HttpUtils.sendGet(newUrl, headers); // 确保 sendGet 方法支持 headers
        return JSONObject.parseObject(response);
    }


    /**
     * 提交审批实例
     */
    @Override
    public JSONObject submitApproval(String userId, String formData) {
        String url = FEISHU_API + "/approval/v4/instances";
        String token = getAccessToken();
        Map<String, Object> params = new HashMap<>();
        params.put("approval_code", feishuConfig.getApprovalCode());
        params.put("user_id", userId);
        params.put("form", formData);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");

        String response = HttpUtils.sendPostWithHeaders(url, JSON.toJSONString(params), headers);
        return JSONObject.parseObject(response);
    }


    /**
     * 提交审批实例
     */
    @Override
    public JSONObject submitXxApproval(String userId, String formData) {
        String url = FEISHU_API + "/approval/v4/instances";
        String token = getAccessToken();
        Map<String, Object> params = new HashMap<>();
        params.put("approval_code", feishuConfig.getApprovalCodeXX());
        params.put("user_id", userId);
        params.put("form", formData);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");

        String response = HttpUtils.sendPostWithHeaders(url, JSON.toJSONString(params), headers);
        return JSONObject.parseObject(response);
    }

    @Override
    public JSONObject submitCBApproval(String userId, String formData) {
        String url = FEISHU_API + "/approval/v4/instances";
        String token = getAccessToken();
        Map<String, Object> params = new HashMap<>();
        params.put("approval_code", feishuConfig.getApprovalCodeNew());
        params.put("user_id", userId);
        params.put("form", formData);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");

        String response = HttpUtils.sendPostWithHeaders(url, JSON.toJSONString(params), headers);
        return JSONObject.parseObject(response);
    }

    /**
     * 调用飞书API通用方法
     * @param url 完整API地址
     * @param method HTTP方法
     * @param requestBody 请求体对象
     * @param accessToken 访问凭证
     * @param maxRetries 最大重试次数（默认3次）
     * @return 飞书API响应数据
     */
    public JSONObject callFeishuApi(String url, HttpMethod method,
                                    Object requestBody, String accessToken,
                                    int maxRetries) throws FeishuApiException {

        // 1. 参数校验
        if (StringUtils.isBlank(url)) {
            throw new IllegalArgumentException("API地址不能为空");
        }
        if (StringUtils.isBlank(accessToken)) {
            throw new IllegalArgumentException("accessToken不能为空");
        }

        int retryCount = 0;
        while (true) {
            try {
                // 2. 构建请求头
                HttpHeaders headers = new HttpHeaders();
                headers.set("Authorization", "Bearer " + accessToken);
                headers.setContentType(MediaType.APPLICATION_JSON);

                // 3. 序列化请求体
                String requestBodyStr = requestBody != null ?
                        JSON.toJSONString(requestBody) : null;

                // 4. 记录请求日志
                log.info("飞书API请求 => URL: {}, Method: {}, Body: {}",
                        url, method, requestBodyStr);

                // 5. 发送请求
                ResponseEntity<String> response = restTemplate.exchange(
                        url,
                        method,
                        new HttpEntity<>(requestBodyStr, headers),
                        String.class
                );

                // 6. 处理响应
                JSONObject result = JSON.parseObject(response.getBody());
                log.debug("飞书API响应 <= Code: {}, Body: {}",
                        response.getStatusCode(), result);

                // 7. 检查业务错误码
                if (result.containsKey("code") && result.getInteger("code") != 0) {
                    throw new FeishuApiException(
                            result.getInteger("code"),
                            result.getString("msg")
                    );
                }

                return result;

            } catch (HttpClientErrorException e) {
                // 8. 处理401错误（token失效）
                if (e.getStatusCode() == HttpStatus.UNAUTHORIZED && retryCount < maxRetries) {
                    retryCount++;
                    accessToken = refreshAccessToken(); // 需实现token刷新逻辑
                    log.warn("Token失效，尝试第{}次刷新重试", retryCount);
                    continue;
                }
                throw new FeishuApiException(
                        e.getRawStatusCode(),
                        "HTTP请求失败: " + e.getResponseBodyAsString()
                );

            } catch (Exception e) {
                if (retryCount < maxRetries) {
                    retryCount++;
                    log.warn("系统异常，尝试第{}次重试", retryCount);
                    try {
                        Thread.sleep(1000 * retryCount); // 指数退避
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                    }
                    continue;
                }
                throw new FeishuApiException(-1, "调用飞书API异常: " + e.getMessage());
            }
        }
    }

    @Override
    public List<JSONObject> getPotentialTasks(String instanceCode) {
        String url = String.format("%s/approval/v4/instances/get?instance_code=%s&show_all=true",
                feishuApiUrl, instanceCode);

        JSONObject response = callFeishuApi(url, HttpMethod.GET, null, getAccessToken(),3);
        return response.getJSONObject("data")
                .getJSONArray("task_list") // 包含未激活的潜在任务
                .toJavaList(JSONObject.class);
    }


    @Override
    public JSONObject submitFormData(Map<String, Object> params) {
        //填充飞书审批表单
        JSONArray formData = new JSONArray();
        String approvalNo = String.valueOf(params.get("approvalNo"));
//        String approvalNo = approvalNumberUtil.generate();
        String userId = SecurityUtils.getUserId();
        //审批编号
        JSONObject typeObject = new JSONObject();
        typeObject.put("id", "widget17609551483010001");
        typeObject.put("name", "审批编号");
        typeObject.put("type", "input");
        typeObject.put("value", approvalNo);
        formData.add(typeObject);


        //渠道
        String channelValue = String.valueOf(params.get("channel"));
        JSONObject channel = new JSONObject();
        channel.put("id", "widget17623113142140001");
        channel.put("name", "渠道");
        channel.put("type", "radioV2");
        String value = "";
        if(channelValue.equals("线上分销")){
            value = "mhlenktk-8mnvnp6othw-0";
        }else if(channelValue.equals("京东")){
            value = "mhlenktk-5qmw68t6fa3-0";
        }else if(channelValue.equals("CS/KA")){
            value = "mhlenktk-1aed1me14aij-0";
        }
        //TODO 待完善
        // 1、接口获取对应的数据
        channel.put("value", value);
        formData.add(channel);

        //终端销售渠道
//        String saleChannelValue = String.valueOf(params.get("terminalSalesArea"));
//        String saleChannelValue = "境内";
//        JSONObject saleChannel = new JSONObject();
//        saleChannel.put("id", "widget17610087768940001");
//        saleChannel.put("name", "终端销售渠道");
//        saleChannel.put("type", "input");
//        saleChannel.put("value", saleChannelValue);
//        formData.add(saleChannel);

        //跳转链接
        JSONObject urlObject = new JSONObject();
        String url = String.valueOf(params.get("url"));
        urlObject.put("id", "widget17609551602520001");
        urlObject.put("name", "跳转链接");
        urlObject.put("type", "input");
        urlObject.put("value", url);
        formData.add(urlObject);

        String form = JSONArray.toJSONString(formData);
        // 提交审批
        JSONObject jsonObject = submitXxApproval(userId, form);
        PriceContractApplicationMain priceContractApplicationMain = new PriceContractApplicationMain();
        priceContractApplicationMain.setApproveNo(approvalNo);
        priceContractApplicationMain.setFinalJudgmentResult("1");
        int updateResult = priceContractApplicationMainMapper.updateStatus(priceContractApplicationMain);
        if (updateResult > 0){
            log.info("更新成功");
            return jsonObject;
        }else {
            log.info("更新失败");
            jsonObject.put("错误信息","审批状态更新失败");
            return jsonObject;
        }

    }

    /**
     * 提交新成本预估审批
     * @param userId
     * @param form
     * @return
     */
    @Override
    public JSONObject submitYxApproval(String userId, String formData) {
        String url = FEISHU_API + "/approval/v4/instances";
        String token = getAccessToken();
        Map<String, Object> params = new HashMap<>();
        params.put("approval_code", feishuConfig.getApprovalCodeNewCB());
        params.put("user_id", userId);
        params.put("form", formData);

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");

        String response = HttpUtils.sendPostWithHeaders(url, JSON.toJSONString(params), headers);
        return JSONObject.parseObject(response);
    }

    // Token刷新方法
    private String refreshAccessToken() {
        String url = feishuApiUrl + "/auth/v3/tenant_access_token/internal";

        Map<String, String> body = new HashMap<>();
        body.put("app_id", feishuConfig.getAppId());
        body.put("app_secret", feishuConfig.getAppSecret());

        JSONObject response = restTemplate.postForObject(
                url,
                new HttpEntity<>(body),
                JSONObject.class
        );

        if (response == null || !response.containsKey("tenant_access_token")) {
            throw new RuntimeException("刷新accessToken失败");
        }
        return response.getString("tenant_access_token");
    }


    /**
     * 根据手机号获取飞书用户ID
     */
    @Override
    public String getUserIdByMobile(String mobile) throws Exception {
        // 构建client
        Client client = Client.newBuilder(feishuConfig.getAppId(), feishuConfig.getAppSecret()).build();

        // 创建请求对象
        BatchGetIdUserReq req = BatchGetIdUserReq.newBuilder()
                .userIdType("user_id")
                .batchGetIdUserReqBody(BatchGetIdUserReqBody.newBuilder()
                        .mobiles(new String[]{mobile})
                        .includeResigned(true)
                        .build())
                .build();

        // 发起请求
        BatchGetIdUserResp resp = client.contact().v3().user().batchGetId(req);

        // 处理服务端错误
        if (!resp.success()) {
            throw new Exception(String.format("code:%s,msg:%s,reqId:%s, resp:%s",
                    resp.getCode(), resp.getMsg(), resp.getRequestId(),
                    Jsons.createGSON(true, false).
                            toJson(JsonParser.parseString(new String(resp.getRawResponse().getBody(), StandardCharsets.UTF_8)))));
        }

        // 业务数据处理
        UserContactInfo[] userList = resp.getData().getUserList();
        for (UserContactInfo userContactInfo : userList) {
            String userId = userContactInfo.getUserId();
            log.info("飞书用户id", userId);
            return userId;
        }

        return "获取用户id失败";
    }

    @Override
    public String getApprovalDefinition() {
        String approvalCode = feishuConfig.getApprovalCode();
        String url = FEISHU_API + "/approval/v4/approvals/" + approvalCode;
        String token = getAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + token);
        headers.set("Content-Type", "application/json");

        RequestEntity<Void> request = new RequestEntity<>(headers, HttpMethod.GET, URI.create(url));
        ResponseEntity<String> response = restTemplate.exchange(request, String.class);

        if (response.getStatusCode() == org.springframework.http.HttpStatus.OK) {
            String responseBody = response.getBody();

            JSONObject jsonObject = JSONObject.parseObject(responseBody);
            JSONObject data = jsonObject.getJSONObject("data");
            String form = data.get("form").toString();
            return form;
        } else {
            log.error("Failed to get approval definition from Feishu API, status code: {}", response.getStatusCode());
            return null;
        }
    }

    public JSONObject buildForm(String formDefinition, Map<String, Object> formData) {
        JSONArray formFields = JSONArray.parseArray(formDefinition);
        JSONObject form = new JSONObject();

        for (int i = 0; i < formFields.size(); i++) {
            JSONObject field = formFields.getJSONObject(i);
            String id = field.getString("id");
            String type = field.getString("type");

            if (formData.containsKey(id)) {
                Object value = formData.get(id);
                if ("radioV2".equals(type)) {
                    form.put(id, new JSONArray(Collections.singletonList(value)));
                } else {
                    form.put(id, value);
                }
            } else {
                log.warn("Form data missing for field id: {}", id);
            }
        }

        return form;
    }


    /**
     * 同步审批状态到业务表
     */
    public int syncApprovalStatus(String instanceId) {
        JSONObject result = getApprovalStatus(instanceId);
        if(Objects.isNull(result)){
            return 0;
        }
        if (result.getInteger("code") == 0) {
            String status = result.getJSONObject("data").getString("status");
            System.out.println("审批状态：" + status);
            if (status.equals("PENDING")){
                int approvalStatus = 2;
                return approvalStatus;
            }else if (status.equals("APPROVED")){
                int approvalStatus = 3;
                return approvalStatus;
            }else if (status.equals("REJECTED")){
                int approvalStatus = 4;
                return approvalStatus;
            }else if (status.equals("CANCELED")){
                int approvalStatus = 1;
                return approvalStatus;
            }else if (status.equals("DELETED")){
                int approvalStatus = 5;
                return approvalStatus;
            }else {
                int approvalStatus = 0;
                return approvalStatus;
            }
        }else {
            return 0;
        }
    }

    @Override
    public JSONObject searchApprovalInstances(String instanceCode) {
        JSONObject approvalInstance = getApprovalStatus(instanceCode);
        return approvalInstance;

    }

    @Override
    public void syncAllPendingApprovals() {
        PriceMechanismFillingMain priceMechanismFillingMain = new PriceMechanismFillingMain();
        List<PriceMechanismFillingMain> priceMechanismFillingMains = priceMechanismFillingMainMapper.selectPriceMechanismFillingMainList(priceMechanismFillingMain);
        for (PriceMechanismFillingMain mechanismFillingMain : priceMechanismFillingMains) {
            PriceMechanismFillingMain main = new PriceMechanismFillingMain();
            main.setId(mechanismFillingMain.getId());
            String approvalProcessId = mechanismFillingMain.getApprovalProcessId();
            int i = syncApprovalStatus(approvalProcessId);
            String approvalResult = "";
            if(i == 1 || i == 3 || i == 4 || i == 5){
                 approvalResult = "已结束";
            }else if(i == 2){
                 approvalResult = "进行中";
            }else {
                 approvalResult = "未发起";
            }
            main.setApprovalResult(approvalResult);
            main.setMechanismStatus(i);
            int result = priceMechanismFillingMainMapper.updatePriceMechanismFillingMain(main);
        }
    }

    @Override
    public JSONObject searchApprovalInstancesByCode(String approvalCode) {
        String url = FEISHU_API + "/approval/v4/instances/query"; // 修正为query接口
        try {
            // 1. 获取accessToken
            String accessToken = getAccessToken();
            if(StringUtils.isEmpty(accessToken)) {
                throw new RuntimeException("获取accessToken失败");
            }

            // 2. 构造请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("approval_code", approvalCode);

            params.put("page_size", 100); // 使用文档要求的分页参数

            // 3. 设置请求头
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + accessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");

            // 4. 发送POST请求并记录日志
            log.info("飞书审批查询请求参数：{}", JSON.toJSONString(params));
            String response = HttpUtils.sendPostWithHeaders(url, JSON.toJSONString(params), headers);
            log.info("飞书审批查询响应：{}", response);

            // 5. 处理响应
            JSONObject result = JSON.parseObject(response);
            if(result.getInteger("code") != null && result.getInteger("code") != 0) {
                handleErrorResponse(result); // 专用错误处理方法
            }
            return result;
        } catch (Exception e) {
            log.error("查询审批实例异常", e);
            throw new RuntimeException("查询审批实例失败：" + e.getMessage());
        }
    }

    @Override
    public JSONObject searchDetail(String approvalCode) {
        // 正确构造URL（approval_code作为路径参数）
        String url = FEISHU_API + "/approval/v4/approvals/" + approvalCode;

        try {
            // 1. 获取accessToken
            String accessToken = getAccessToken();
            if(StringUtils.isEmpty(accessToken)) {
                throw new RuntimeException("获取accessToken失败");
            }

            // 2. 设置请求头
            Map<String, String> headers = new HashMap<>();
            headers.put("Authorization", "Bearer " + accessToken);
            headers.put("Content-Type", "application/json; charset=utf-8");

            // 3. 发送GET请求
            log.info("飞书审批查询请求URL：{}", url);
            String response = HttpUtils.sendGetWithHeaders(url, headers); // 改为GET方法
            log.info("飞书审批查询响应：{}", response);

            // 4. 处理响应
            JSONObject result = JSON.parseObject(response);
            if(result.getInteger("code") != null && result.getInteger("code") != 0) {
                handleErrorResponse(result);
            }
            return result;
        } catch (Exception e) {
            log.error("查询审批实例异常", e);
            throw new RuntimeException("查询审批实例失败：" + e.getMessage());
        }
    }

    // 时间转换方法（确保返回13位毫秒时间戳）
    private long parseTimeToMillis(String timeStr) {
        try {
            if(timeStr.matches("\\d{10}")) { // 秒级时间戳
                return Long.parseLong(timeStr) * 1000;
            } else if(timeStr.matches("\\d{13}")) { // 毫秒级时间戳
                return Long.parseLong(timeStr);
            }
            // 日期字符串解析
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            return sdf.parse(timeStr).getTime();
        } catch (Exception e) {
            throw new IllegalArgumentException("时间格式不正确：" + timeStr);
        }
    }

    // 专用错误处理方法
    private void handleErrorResponse(JSONObject result) {
        int code = result.getInteger("code");
        String msg = result.getString("msg");

        switch(code) {
            case 1390001:
                throw new RuntimeException("参数错误：" + msg +
                        " 参考文档：https://go.feishu.cn/s/6b85NXelg03");
            case 1390002:
                throw new RuntimeException("审批定义不存在，请检查approval_code：" +
                        " 获取方式参考：https://go.feishu.cn/s/6bvRScYPY03#8151e0ae");
            case 1390003:
                throw new RuntimeException("审批实例不存在：" + msg);
            case 1395001:
                throw new RuntimeException("服务内部错误，请重试：" + msg);
            default:
                throw new RuntimeException("飞书接口返回错误[" + code + "]：" + msg);
        }
    }


    /**
     * 获取审批实例详情
     */
    @Override
    public Map<String, Object> getApprovalInstance(String instanceId) {
        String url = feishuConfig.getApprovalApi() + "/instances/" + instanceId;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + getAccessToken());

        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                url, HttpMethod.GET, entity, Map.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return (Map<String, Object>) response.getBody().get("data");
        }

        throw new RuntimeException("Failed to get approval instance");
    }

    @Override
    public String withdrawProcess(String processId, String userId, String accessToken) {
        // 1. 构建请求体
        Map<String, Object> body = new HashMap<>();
        body.put("user_id", userId);
        body.put("reason", "API撤回操作");
        body.put("system_user", false);

        // 2. 设置请求头
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 3. 发送请求
        RestTemplate restTemplate = new RestTemplate();
        ResponseEntity<String> response = restTemplate.exchange(
                WITHDRAW_URL.replace("{process_id}", processId),
                HttpMethod.PUT,
                new HttpEntity<>(body, headers),
                String.class
        );

        // 4. 处理响应
        if (response.getStatusCode().is2xxSuccessful()) {
            return response.getBody();
        } else {
            throw new RuntimeException("撤回失败: " + response.getBody());
        }
    }

}
