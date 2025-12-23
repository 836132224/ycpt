package com.ruoyi.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.flowable.common.constant.TaskConstants;
import com.ruoyi.flowable.common.enums.FlowComment;
import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.TaskUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.Map;

;

/**
 *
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


    /**
     * 启动流程实例的第一个任务，如果第一个用户任务为发起人，则自动完成任务
     * 
     * @param processInstance 流程实例对象，包含流程实例的基本信息
     * @param variables 流程变量，用于在任务完成时传递参数
     */
    @Override
    public void startFirstTask(ProcessInstance processInstance, Map<String, Object> variables) {
        // 查询当前流程实例的所有任务
        List<Task> tasks = taskService.createTaskQuery().processInstanceId(processInstance.getProcessInstanceId()).list();
        // 如果存在任务，则检查是否为发起人任务并自动完成
        if (CollUtil.isNotEmpty(tasks)) {
            // 获取流程发起人ID
            String userIdStr = (String) variables.get(TaskConstants.PROCESS_INITIATOR);
            identityService.setAuthenticatedUserId(TaskUtils.getUserId());
            for (Task task : tasks) {
                // 如果任务的处理人是流程发起人，则自动完成该任务
                if (StrUtil.equals(task.getAssignee(), userIdStr)) {
                    // 添加任务评论
                    taskService.addComment(task.getId(), processInstance.getProcessInstanceId(), FlowComment.NORMAL.getType(), TaskUtils.getNickName() + "发起流程申请");
                    // 完成任务
                    taskService.complete(task.getId(), variables);
                }
            }
        }
    }
}
