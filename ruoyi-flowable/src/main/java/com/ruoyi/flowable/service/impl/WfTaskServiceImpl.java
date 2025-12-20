package com.ruoyi.flowable.service.impl;

import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.service.IWfTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

;

/**
 * @author KonBAI
 * @createTime 2022/3/10 00:12
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class WfTaskServiceImpl extends FlowServiceFactory implements IWfTaskService {


    @Override
    public void complete(WfTaskBo task) {

    }

    @Override
    public void taskReject(WfTaskBo taskBo) {

    }

    @Override
    public void taskReturn(WfTaskBo bo) {

    }

    @Override
    public List<FlowElement> findReturnTaskList(WfTaskBo bo) {
        return Collections.emptyList();
    }

    @Override
    public void deleteTask(WfTaskBo bo) {

    }

    @Override
    public void claim(WfTaskBo bo) {

    }

    @Override
    public void unClaim(WfTaskBo bo) {

    }

    @Override
    public void delegateTask(WfTaskBo bo) {

    }

    @Override
    public void transferTask(WfTaskBo bo) {

    }

    @Override
    public void stopProcess(WfTaskBo bo) {

    }

    @Override
    public void revokeProcess(WfTaskBo bo) {

    }

    @Override
    public InputStream diagram(String processId) {
        return null;
    }

    @Override
    public Map<String, Object> getProcessVariables(String taskId) {
        return Collections.emptyMap();
    }

    @Override
    public void startFirstTask(ProcessInstance processInstance, Map<String, Object> variables) {

    }
}
