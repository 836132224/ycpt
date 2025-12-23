package com.ruoyi.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.flowable.common.constant.ProcessConstants;
import com.ruoyi.flowable.common.constant.TaskConstants;
import com.ruoyi.flowable.common.enums.FlowComment;
import com.ruoyi.flowable.domain.WfCopy;
import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.mapper.WfCopyMapper;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.ModelUtils;
import com.ruoyi.flowable.utils.TaskUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.flowable.bpmn.constants.BpmnXMLConstants;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.DelegationState;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.*;

;

/**
 *
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class WfTaskServiceImpl extends FlowServiceFactory implements IWfTaskService {

    @Autowired
    private WfCopyMapper wfCopyMapper;


    @Override
    public void complete(WfTaskBo taskBo) {
        // 根据任务ID查询任务信息
        Task task = taskService.createTaskQuery().taskId(taskBo.getTaskId()).singleResult();
        if (Objects.isNull(task)) {
            throw new ServiceException("任务不存在");
        }
        // 获取BPMN模型，用于后续的任务处理
        BpmnModel bpmnModel = repositoryService.getBpmnModel(task.getProcessDefinitionId());
        // 设置当前认证用户ID，用于流程操作的权限验证
        identityService.setAuthenticatedUserId(TaskUtils.getUserId());
        // 判断任务是否处于委托状态
        if (DelegationState.PENDING.equals(task.getDelegationState())) {
            // 添加委托任务的评论
            taskService.addComment(taskBo.getTaskId(), taskBo.getProcInsId(), FlowComment.DELEGATE.getType(), taskBo.getComment());
            // 解决委托任务，将任务转交给委托人处理
            taskService.resolveTask(taskBo.getTaskId());
        } else {
            // 添加普通任务完成的评论
            taskService.addComment(taskBo.getTaskId(), taskBo.getProcInsId(), FlowComment.NORMAL.getType(), taskBo.getComment());
            // 设置当前用户为任务处理人
            taskService.setAssignee(taskBo.getTaskId(), TaskUtils.getUserId());

            // 检查是否有流程变量需要传递
            if (ObjectUtil.isNotEmpty(taskBo.getVariables())) {
                // 获取模型信息，判断是否使用本地作用域
                String localScopeValue = ModelUtils.getUserTaskAttributeValue(bpmnModel, task.getTaskDefinitionKey(), ProcessConstants.PROCESS_FORM_LOCAL_SCOPE);
                boolean localScope = Convert.toBool(localScopeValue, false);
                // 使用流程变量完成任务，根据localScope参数决定变量作用域
                taskService.complete(taskBo.getTaskId(), taskBo.getVariables(), localScope);
            } else {
                // 直接完成任务，不传递变量
                taskService.complete(taskBo.getTaskId());
            }
        }
        // 设置任务节点名称
        taskBo.setTaskName(task.getName());
        // 处理下一级审批人
        if (StringUtils.isNotBlank(taskBo.getNextUserIds())) {
            this.assignNextUsers(bpmnModel, taskBo.getProcInsId(), taskBo.getNextUserIds());
        }
        // 处理抄送用户
        if (!this.makeCopy(taskBo)) {
            throw new RuntimeException("抄送任务失败");
        }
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

    /**
     * 指派下一任务审批人
     * @param bpmnModel bpmn模型
     * @param processInsId 流程实例id
     * @param userIds 用户ids
     */
    private void assignNextUsers(BpmnModel bpmnModel, String processInsId, String userIds) {
        // 获取所有节点信息
        List<Task> list = taskService.createTaskQuery()
                .processInstanceId(processInsId)
                .list();
        if (list.size() == 0) {
            return;
        }
        Queue<String> assignIds = CollUtil.newLinkedList(userIds.split(","));
        if (list.size() == assignIds.size()) {
            for (Task task : list) {
                taskService.setAssignee(task.getId(), assignIds.poll());
            }
            return;
        }
        // 优先处理非多实例任务
        Iterator<Task> iterator = list.iterator();
        while (iterator.hasNext()) {
            Task task = iterator.next();
            if (!ModelUtils.isMultiInstance(bpmnModel, task.getTaskDefinitionKey())) {
                if (!assignIds.isEmpty()) {
                    taskService.setAssignee(task.getId(), assignIds.poll());
                }
                iterator.remove();
            }
        }
        // 若存在多实例任务，则进行动态加减签
        if (CollUtil.isNotEmpty(list)) {
            if (assignIds.isEmpty()) {
                // 动态减签
                for (Task task : list) {
                    runtimeService.deleteMultiInstanceExecution(task.getExecutionId(), true);
                }
            } else {
                // 动态加签
                for (String assignId : assignIds) {
                    Map<String, Object> assignVariables = Collections.singletonMap(BpmnXMLConstants.ATTRIBUTE_TASK_USER_ASSIGNEE, assignId);
                    runtimeService.addMultiInstanceExecution(list.get(0).getTaskDefinitionKey(), list.get(0).getProcessInstanceId(), assignVariables);
                }
            }
        }
    }



    private Boolean makeCopy(WfTaskBo taskBo) {
        // 检查抄送用户ID是否为空
        if (com.ruoyi.common.utils.StringUtils.isBlank(taskBo.getCopyUserIds())) {
            log.info("抄送用户ID为空，跳过处理");
            return true;
        }

        // 查询历史流程实例信息
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(taskBo.getProcInsId())
                .singleResult();
        if (historicProcessInstance == null) {
            log.error("找不到对应的历史流程实例: {}", taskBo.getProcInsId());
            throw new ServiceException("找不到对应的历史流程实例");
        }

        // 解析抄送用户ID列表
        String[] ids = taskBo.getCopyUserIds().split(",");
        List<WfCopy> copyList = new ArrayList<>(ids.length);

        // 获取发起人信息
        String originatorId = TaskUtils.getUserId();
        String originatorName = TaskUtils.getNickName();

        // 构建抄送标题: 流程定义名称-任务名称
        String title = String.format("%s-%s",
            historicProcessInstance.getProcessDefinitionName(),
            taskBo.getTaskName());

        // 获取当前时间
        Date nowDate = DateUtils.getNowDate();

        // 为每个抄送用户创建抄送记录
        for (String id : ids) {
            String userId = id.trim(); // 去除可能的空格

            WfCopy copy = new WfCopy();
            // 设置抄送基本信息
            copy.setTitle(title);
            copy.setProcessId(historicProcessInstance.getProcessDefinitionId());
            copy.setProcessName(historicProcessInstance.getProcessDefinitionName());
            copy.setDeploymentId(historicProcessInstance.getDeploymentId());

            // 设置任务相关信息
            copy.setInstanceId(taskBo.getProcInsId());
            copy.setTaskId(taskBo.getTaskId());
            copy.setUserId(userId);

            // 设置发起人信息
            copy.setOriginatorId(originatorId);
            copy.setOriginatorName(originatorName);

            // 设置系统字段
            copy.setDelFlag("0");
            String currentUserId = TaskUtils.getUserId();
            copy.setCreateBy(currentUserId);
            copy.setCreateTime(nowDate);
            copy.setUpdateBy(currentUserId);
            copy.setUpdateTime(nowDate);

            copyList.add(copy);
        }

        // 批量插入抄送记录并返回结果
        int affectedRows = wfCopyMapper.insertBatch(copyList);
        log.info("成功添加{}条抄送记录", affectedRows);
        return affectedRows > 0;
    }

}
