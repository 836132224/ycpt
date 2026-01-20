package com.ruoyi.flowable.listener;

import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.impl.el.FixedValue;
import org.flowable.engine.delegate.TaskListener;
import org.flowable.task.service.delegate.DelegateTask;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@Slf4j
public class FeishuCCTaskListener implements TaskListener {
    //抄送人员
    private FixedValue ccUsers;

    private RedisCache redisCache = SpringUtil.getBean(RedisCache.class);
    //预留
    private FixedValue brach1;
    private FixedValue brach2;


    @Override
    public void notify(DelegateTask delegateTask) {
        try {
            String eventName = delegateTask.getEventName();
            if (EVENTNAME_COMPLETE.equals(eventName)) {
                Object brach1Value = brach1.getValue(delegateTask);
                if (Objects.nonNull(brach1Value)) {
                    redisCache.setCacheObject(delegateTask.getProcessInstanceId() + delegateTask.getName() + "brach1", ccUsers.getValue(delegateTask));
                }
                Object brach2Value = brach2.getValue(delegateTask);
                if (Objects.nonNull(brach2Value)) {
                    redisCache.setCacheObject(delegateTask.getProcessInstanceId() + delegateTask.getName() + "brach2", ccUsers.getValue(delegateTask));
                }

                Object ccUsersValue = ccUsers.getValue(delegateTask);
                if (Objects.nonNull(ccUsersValue)) {
                    redisCache.setCacheObject(delegateTask.getProcessInstanceId() + delegateTask.getName() + "ccUsers", ccUsers.getValue(delegateTask));
                }
            }
        } catch (Exception e) {
            log.error("监听器处理失败", e);
        }
    }
}