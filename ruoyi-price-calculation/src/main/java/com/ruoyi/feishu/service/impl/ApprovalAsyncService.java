package com.ruoyi.feishu.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class ApprovalAsyncService {

    @Autowired
    private RestTemplate restTemplate;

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
}
