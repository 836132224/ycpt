package com.ruoyi.feishu.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.approvallog.domain.PriceApprovalLog;
import com.ruoyi.approvallog.service.IPriceApprovalLogService;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.feishu.config.FeishuConfig;
import com.ruoyi.feishu.dto.FeishuEvent;
import com.ruoyi.feishu.service.FeishuApprovalService;
import com.ruoyi.pricecontract.domain.PriceContractApplicationMain;
import com.ruoyi.pricecontract.service.IPriceContractApplicationMainService;
import com.ruoyi.pricecontractson.domain.PriceContractApplicationSon;
import com.ruoyi.pricecontractson.service.IPriceContractApplicationSonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ApprovalAsyncService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private FeishuConfig feishuConfig;

    @Autowired
    private FeishuApprovalService feishuApprovalService;

    @Autowired
    private IPriceContractApplicationMainService priceContractApplicationMainService;

    @Autowired
    private IPriceContractApplicationSonService priceContractApplicationSonService;

    @Autowired
    private IPriceApprovalLogService priceApprovalLogService;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public void delayCallSaveApprovals(String url, MultiValueMap<String, String> params) {
        scheduler.schedule(() -> {
            try {
                ResponseEntity<String> result = restTemplate.postForEntity(url, params, String.class);
                System.out.println("调用 saveApprovals 接口返回：" + result.getBody());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }, 2, TimeUnit.MINUTES); // 延迟10秒执行
    }


    @Async
    public void asyncProcessNewApprovalCode(FeishuEvent request) {
        try {
            log.info("开始异步处理新审批代码逻辑");
            Thread.sleep(20000); // 等待20秒
            String approvalCode = request.getEvent().getApproval_code();
            String instanceCode = request.getEvent().getInstance_code();
            log.info("处理新审批代码: approvalCode={}, instanceCode={}", approvalCode, instanceCode);

            String approvalCodeNew = feishuConfig.getApprovalCodeNew();
            String instanceId = request.getEvent().getInstance_code();
            // 构造请求参数
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("instanceCode", instanceId);

            //正式环境
            String url = feishuConfig.getProdUrl();
            //测试环境
            String testUrl = feishuConfig.getTestUrl();

            ResponseEntity<String> result = restTemplate.postForEntity(url, params, String.class);
            log.info("调用正式环境接口返回：" + result.getBody());
            ResponseEntity<String> testResult = restTemplate.postForEntity(testUrl, params, String.class);
            log.info("调用测试环境接口返回：" + testResult.getBody());

            log.info("异步处理新审批代码逻辑完成");
        } catch (Exception e) {
            log.error("异步处理新审批代码逻辑时发生异常", e);
        }
    }

    @Async
    public void asynXX(FeishuEvent request) {
        try {
            log.info("开始异步处理新审批代码逻辑");
            Thread.sleep(2000); // 等待2秒
            String approvalCode = request.getEvent().getApproval_code();
            String instanceCode = request.getEvent().getInstance_code();
            log.info("处理新审批代码: approvalCode={}, instanceCode={}", approvalCode, instanceCode);

            String instanceId = request.getEvent().getInstance_code();
            Date now = DateUtils.getNowDate();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String nowTime = sdf.format(now);

            // 构造请求参数
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("instanceCode", instanceId);
            JSONObject json = feishuApprovalService.getApprovalStatus(instanceCode);
            String status = json.getJSONObject("data").getString("status");
            PriceContractApplicationMain main = new PriceContractApplicationMain();
            main.setDef1(instanceId);

            if (status.equals("PENDING")){
                main.setFinalJudgmentResult("0");
                int result = priceContractApplicationMainService.updateStatusByDef1(main);
            }else if (status.equals("APPROVED")){
                main.setFinalJudgmentResult("1");
                main.setDef5(nowTime);
                int result = priceContractApplicationMainService.updateStatusByDef1(main);
            }else if (status.equals("REJECTED")){
                main.setFinalJudgmentResult("2");
                main.setDef5(nowTime);
                int result = priceContractApplicationMainService.updateStatusByDef1(main);
            }else if (status.equals("CANCELED")){
                main.setFinalJudgmentResult("3");
                main.setDef5(nowTime);
                int result = priceContractApplicationMainService.updateStatusByDef1(main);
            }else if (status.equals("DELETED")){
                main.setFinalJudgmentResult("4");
                main.setDef5(nowTime);
                int result = priceContractApplicationMainService.updateStatusByDef1(main);
            }
            //正式环境
            String url = feishuConfig.getXxprodUrl();
            //测试环境
            String testUrl = feishuConfig.getXxprodUrl();

            ResponseEntity<String> result = restTemplate.postForEntity(url, params, String.class);
            log.info("调用正式环境接口返回：" + result.getBody());
            ResponseEntity<String> testResult = restTemplate.postForEntity(testUrl, params, String.class);
            log.info("调用测试环境接口返回：" + testResult.getBody());

            log.info("异步处理新审批代码逻辑完成");
        } catch (Exception e) {
            log.error("异步处理新审批代码逻辑时发生异常", e);
        }
    }

    @Async
    public void asynDS(FeishuEvent request) {
        try {
            log.info("开始异步处理新审批代码逻辑");
            Thread.sleep(2000); // 等待2秒
            String approvalCode = request.getEvent().getApproval_code();
            String instanceCode = request.getEvent().getInstance_code();
            log.info("处理新审批代码: approvalCode={}, instanceCode={}", approvalCode, instanceCode);

            String approvalCodeXx = feishuConfig.getApprovalCodeXX();
            String instanceId = request.getEvent().getInstance_code();
            Date now = DateUtils.getNowDate();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            String nowTime = sdf.format(now);

            // 构造请求参数
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("instanceCode", instanceId);
            //正式环境
            String url = feishuConfig.getXxprodUrl();
            //测试环境
            String testUrl = feishuConfig.getXxprodUrl();
            ResponseEntity<String> result = restTemplate.postForEntity(url, params, String.class);
            log.info("调用正式环境接口返回：" + result.getBody());
            ResponseEntity<String> testResult = restTemplate.postForEntity(testUrl, params, String.class);
            log.info("调用测试环境接口返回：" + testResult.getBody());

            log.info("异步处理新审批代码逻辑完成");
        } catch (Exception e) {
            log.error("异步处理新审批代码逻辑时发生异常", e);
        }
    }

    /**
     * 异步处理成本测算新审批流事件
     * @param request
     */
    @Async
    public void asyncProcessNewApprovalCodeNewCB(FeishuEvent request) {
        try {
            log.info("开始异步处理新审批代码逻辑");
            Thread.sleep(20000); // 等待20秒
            String approvalCode = request.getEvent().getApproval_code();
            String instanceCode = request.getEvent().getInstance_code();
            log.info("处理新审批代码: approvalCode={}, instanceCode={}", approvalCode, instanceCode);
            String instanceId = request.getEvent().getInstance_code();
            // 构造请求参数
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("instanceCode", instanceId);

            //正式环境
            String url = feishuConfig.getXxprodUrl();
            //测试环境
            String testUrl = feishuConfig.getXxtestUrl();

            ResponseEntity<String> result = restTemplate.postForEntity(url, params, String.class);
            log.info("调用正式环境接口返回：" + result.getBody());
            ResponseEntity<String> testResult = restTemplate.postForEntity(testUrl, params, String.class);
            log.info("调用测试环境接口返回：" + testResult.getBody());

            log.info("异步处理新审批代码逻辑完成");
        } catch (Exception e) {
            log.error("异步处理新审批代码逻辑时发生异常", e);
        }
    }
}
