package com.ruoyi.flowable.listener;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.el.FixedValue;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Slf4j
public class FeishuCCExecutionListener implements ExecutionListener {

    private RedisCache redisCache = SpringUtil.getBean(RedisCache.class);
    //抄送人员
    private FixedValue ccUsers;
    //预留
    private FixedValue brach1;
    private FixedValue brach2;


    @Override
    public void notify(DelegateExecution execution) {
        String eventName = execution.getEventName();
        if (EVENTNAME_START.equals(eventName)) {
            Object ccUsersValue = ccUsers.getValue(execution);
            if (Objects.nonNull(ccUsersValue)) {
                redisCache.setCacheObject(execution.getProcessInstanceId() + "-ccUsers", ccUsers.getValue(execution));
            }
            Object brach1Value = brach1.getValue(execution);
            if (Objects.nonNull(brach1Value)) {
                redisCache.setCacheObject(execution.getProcessInstanceId() + "-brach1", brach1.getValue(execution));
            }
            Object brach2Value = brach2.getValue(execution);
            if (Objects.nonNull(brach2Value)) {
                redisCache.setCacheObject(execution.getProcessInstanceId() + "-brach2", brach2.getValue(execution));
            }
        }
    }

}