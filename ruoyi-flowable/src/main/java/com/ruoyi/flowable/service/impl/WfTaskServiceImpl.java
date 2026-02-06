package com.ruoyi.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ruoyi.common.constant.FlowableStatus;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.core.text.Convert;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.flowable.dto.BotMessageDTO;
import com.ruoyi.common.flowable.dto.InstanceDTO;
import com.ruoyi.common.flowable.utils.FeishulApprovalUtil;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.flowable.common.constant.ProcessConstants;
import com.ruoyi.flowable.common.constant.TaskConstants;
import com.ruoyi.flowable.common.enums.FlowComment;
import com.ruoyi.flowable.common.enums.ProcessStatus;
import com.ruoyi.flowable.config.SaveExecutionCmd;
import com.ruoyi.flowable.domain.WfCopy;
import com.ruoyi.flowable.domain.WfCurrentTaskInfo;
import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.dto.BranchAnalysis;
import com.ruoyi.flowable.dto.ParallelGatewayAnalysis;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.flow.FlowableUtils;
import com.ruoyi.flowable.mapper.WfCopyMapper;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.ModelUtils;
import com.ruoyi.flowable.utils.TaskUtils;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.flowable.bpmn.constants.BpmnXMLConstants;
import org.flowable.bpmn.model.*;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.api.FlowableObjectNotFoundException;
import org.flowable.common.engine.impl.cfg.IdGenerator;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.impl.cfg.ProcessEngineConfigurationImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntity;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityImpl;
import org.flowable.engine.impl.persistence.entity.ExecutionEntityManager;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.Execution;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.DelegationState;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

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

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Resource
    private FeishulApprovalUtil feishulApprovalUtil;

    @Value("${app.approvalCode}")
    private String approvalCode;

    @Autowired
    private ProcessEngineConfigurationImpl engineConfig;

    @Autowired
    private RedisCache redisCache;


    @Override
    @Transactional
    public void complete(WfTaskBo taskBo) {
        // 根据任务ID查询任务信息
        Task task = taskService.createTaskQuery().taskId(taskBo.getTaskId()).singleResult();

        if (Objects.isNull(task)) {
            throw new ServiceException("任务不存在");
        }
        //提前获取流程变量
        taskBo.setStatus(FlowableStatus.APPROVED);
        buildRunVar(taskBo);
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
            Boolean rollbackFlag = (Boolean) runtimeService.getVariable(taskBo.getProcInsId(), "rollbackFlag");
            String userId = (String) runtimeService.getVariable(taskBo.getProcInsId(), "userId");
            if (rollbackFlag != null && rollbackFlag && userId.contains(TaskUtils.getUserId())) {
                String sourceActivityId = (String) runtimeService.getVariable(taskBo.getProcInsId(), "rollbackSourceActivityId");
                String targetActivityId = (String) runtimeService.getVariable(taskBo.getProcInsId(), "rollbackTargetActivityId");
                Boolean parallelToBefore = (Boolean) runtimeService.getVariable(taskBo.getProcInsId(), "parallelToBefore");
                if (parallelToBefore != null && parallelToBefore) {
                    //  恢复暂停的并行任务
                    resumeSuspendedTasks(task.getProcessInstanceId());
                }
                // 跳回源节点
                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(taskBo.getProcInsId())
                        .moveActivityIdTo(targetActivityId, sourceActivityId).changeState();
                // 清除变量
                runtimeService.removeVariable(task.getProcessInstanceId(), "parallelToBefore");
                runtimeService.removeVariable(taskBo.getProcInsId(), "rollbackFlag");
                runtimeService.removeVariable(taskBo.getProcInsId(), "userId");
                runtimeService.removeVariable(taskBo.getProcInsId(), "rollbackSourceActivityId");
            } else {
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
        }

        //添加任务监听器配置的抄送人员，可以根据预留字段及不同条件添加抄送人员
        StringJoiner joinUser = new StringJoiner(",");
        String copyUserIds = taskBo.getCopyUserIds();
        if (StringUtils.isNotBlank(copyUserIds) && !"null".equals(copyUserIds)) {
            joinUser.add(taskBo.getCopyUserIds());
        }
        String ccUser = handleCcDataByTask(task, taskBo);
        if (StringUtils.isNotBlank(ccUser)) {
            joinUser.add(ccUser);
        }
        taskBo.setCopyUserIds(joinUser.toString());
        // 设置任务节点名称
        taskBo.setTaskName(task.getName());
        // 处理下一级审批人
        if (StringUtils.isNotBlank(taskBo.getNextUserIds())) {
            this.assignNextUsers(bpmnModel, taskBo.getProcInsId(), taskBo.getNextUserIds());
        }
        // 更新飞书三方审批实例
        updateFeishuInstance(task, taskBo);

        // 发送任务的通知
        sendTaskNotifications(task, taskBo);

        // 处理抄送用户
        if (!this.makeCopy(taskBo)) {
            throw new RuntimeException("抄送任务失败");
        }
    }

    /**
     * 恢复暂停的任务
     */
    private void resumeSuspendedTasks(String processInstanceId) {
        List<Task> allTasks = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .active()
                .list();

        for (Task task : allTasks) {
            Boolean suspendedByRollback = (Boolean) taskService.getVariable(task.getId(), "suspendedByRollback");

            if (Boolean.TRUE.equals(suspendedByRollback)) {
                // 恢复正常优先级
                taskService.setPriority(task.getId(), 50);

                // 清除暂停标记
                taskService.removeVariable(task.getId(), "suspendedByRollback");
                taskService.removeVariable(task.getId(), "rollbackStateId");
            }
        }
    }

    //获取运行时变量
    private void buildRunVar(WfTaskBo taskBo) {
        taskBo.getVariables().put("stratUserId", runtimeService.getVariable(taskBo.getProcInsId(), "stratUserId"));
        taskBo.getVariables().put("approvalNo", runtimeService.getVariable(taskBo.getProcInsId(), "approvalNo"));
        taskBo.getVariables().put("approvalCode", runtimeService.getVariable(taskBo.getProcInsId(), "approvalCode"));
        taskBo.getVariables().put("approvalName", runtimeService.getVariable(taskBo.getProcInsId(), "approvalName"));
        taskBo.getVariables().put("productName", runtimeService.getVariable(taskBo.getProcInsId(), "productName"));
        taskBo.getVariables().put("submitTime", runtimeService.getVariable(taskBo.getProcInsId(), "submitTime"));
        taskBo.getVariables().put("pcUrl", runtimeService.getVariable(taskBo.getProcInsId(), "pcUrl"));
        taskBo.getVariables().put("uuid", runtimeService.getVariable(taskBo.getProcInsId(), "uuid"));
        taskBo.getVariables().put("field101", runtimeService.getVariable(taskBo.getProcInsId(), "field101"));
        taskBo.getVariables().put("subject", runtimeService.getVariable(taskBo.getProcInsId(), "field105"));
        Object variable = runtimeService.getVariable(taskBo.getProcInsId(), "taskId");
        if (Objects.nonNull(variable)) {
            taskBo.getVariables().put("taskId", variable.toString());
        }
    }

    /**
     * 更新飞书实例状态
     */
    private void updateFeishuInstance(Task task, WfTaskBo taskBo) {
        Map<String, Object> variables = taskBo.getVariables();
        // 状态值初始化
        String status = taskBo.getStatus();
        String approvalName = variables.get("approvalName").toString();
        // 获取当前所有任务节点状态
        List<InstanceDTO.TaskNode> taskNodes = new ArrayList<>();
        //抄送用户
        List<String> ccUsers = new ArrayList<>();
        // 当前审批节点
        InstanceDTO.TaskNode comNode = new InstanceDTO.TaskNode();
        comNode.setId(task.getId());
        Object taskId = variables.get("taskId");
        if (Objects.nonNull(taskId)) {
            comNode.setId(taskId.toString());
        }
        comNode.setName(task.getName());
        comNode.setCustomNodeId(task.getTaskDefinitionKey());
        comNode.setUserId(task.getAssignee());
        comNode.setStartTime(task.getCreateTime().getTime());
        comNode.setEndTime(System.currentTimeMillis());
        comNode.setStatus(status);
        if (FlowableStatus.CANCELED.equals(status)||FlowableStatus.BACK.equals(status)) {
            comNode.setStatus(FlowableStatus.DONE);
        }
        if (FlowableStatus.COUNTERSIGN.equals(status)) {
            comNode.setStatus(FlowableStatus.PENDING);
        }
        taskNodes.add(comNode);

        if (StringUtils.isNotBlank(taskBo.getCopyUserIds())) {
            String copyUserIds = taskBo.getCopyUserIds();
            ccUsers.addAll(Arrays.asList(copyUserIds.split(",")));
        }
        // 下一审批节点
        List<Task> activeTasks = taskService.createTaskQuery().processInstanceId(task.getProcessInstanceId()).
                active().list();
        if (CollectionUtil.isNotEmpty(activeTasks)) {
            for (Task activeTask : activeTasks) {
                InstanceDTO.TaskNode taskNode = new InstanceDTO.TaskNode();
                taskNode.setId(activeTask.getId());
                if (task.getTaskDefinitionKey().equals(activeTask.getTaskDefinitionKey())) {
                    if (FlowableStatus.TRANSFERRED.equals(status) || FlowableStatus.COUNTERSIGN.equals(status)) {
                        String uuid = IdUtil.randomUUID();
                        taskNode.setId(uuid);
                        runtimeService.setVariable(task.getProcessInstanceId(), "taskId", uuid);
                    }
                }
                taskNode.setName(activeTask.getName());
                taskNode.setCustomNodeId(activeTask.getTaskDefinitionKey());
                taskNode.setUserId(activeTask.getAssignee());
                taskNode.setStatus(FlowableStatus.PENDING);
                taskNode.setStartTime(activeTask.getCreateTime().getTime());
                taskNodes.add(taskNode);
            }
            status=FlowableStatus.PENDING;
        } else if(!FlowableStatus.REJECTED.equals(status)){
            //流程结束抄送发起人
            ccUsers.add(variables.get("stratUserId").toString());
            Object productName = variables.get("productName");
            String msg;
            if (Objects.nonNull(productName)) {
                msg = "审批编号为:[" + variables.get("approvalNo") + "]的产品:[" + variables.get("productName") +
                        "]审批完成,请及时查看！";
            } else {
                msg = "审批编号为:[" + variables.get("approvalNo") + "]的审批流程已完成,请及时查看！";
            }

            feishulApprovalUtil.sendCcNotification(ccUsers, approvalName, msg,
                    variables.get("pcUrl").toString());
        }

        // 构建实例DTO
        InstanceDTO instanceDTO = new InstanceDTO();
        //instanceDTO.setApprovalCode(variables.get("approvalCode").toString());
        instanceDTO.setTitle(approvalName);
        instanceDTO.setUserId(variables.get("stratUserId").toString());
        instanceDTO.setStatus(status);
        instanceDTO.setInstanceId(task.getProcessInstanceId());
        instanceDTO.setStartTime(System.currentTimeMillis());
        instanceDTO.setPcUrl(variables.get("pcUrl").toString());
        instanceDTO.setEndTime(System.currentTimeMillis());
        instanceDTO.setTaskNodes(taskNodes);
        instanceDTO.setCcUsers(ccUsers);
        // 表单数据
        Map<String, Object> formData = new TreeMap<>();
        formData.put("审批编号", variables.get("approvalNo").toString());
        Object productName = variables.get("productName");
        if (Objects.nonNull(productName)) {
            formData.put("产品名称", productName.toString());
        }
        formData.put("需求提交时间", variables.get("submitTime").toString());
        instanceDTO.setFormData(formData);
        // 同步到飞书
        feishulApprovalUtil.syncInstance(instanceDTO);
    }

    /**
     * 发送任务通知
     */
    private void sendTaskNotifications(Task concurrentTask, WfTaskBo taskBo) {
        Map<String, Object> variables = taskBo.getVariables();
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(concurrentTask.getProcessInstanceId())
                .active()
                .list();
        if (CollectionUtil.isNotEmpty(tasks)) {
            for (Task task : tasks) {
                BotMessageDTO messageDTO = new BotMessageDTO();
                String assignee = task.getAssignee();
                if (StringUtils.isNotBlank(assignee)) {
                    messageDTO.setUuid(variables.get("uuid").toString());
                    if (concurrentTask.getTaskDefinitionKey().equals(task.getTaskDefinitionKey())) {
                        if (FlowableStatus.TRANSFERRED.equals(taskBo.getStatus()) || FlowableStatus.COUNTERSIGN.equals(taskBo.getStatus())) {
                            messageDTO.setUuid(IdUtil.fastSimpleUUID());
                        }
                    }
                    messageDTO.setUserId(assignee);
                    messageDTO.setTitle(variables.get("approvalName").toString());
                    String msg = "您有一个新的审批任务需要处理!\r\n审批编号:" + variables.get("approvalNo") + "\r\n产品名称:" + variables.get("productName");
                    messageDTO.setContent(msg);
                    messageDTO.setStatus("待审批");
                    messageDTO.setTaskUrl(variables.get("pcUrl").toString());
                    feishulApprovalUtil.sendBotMessage(messageDTO);
                }
            }
        }
    }

    /**
     * 获取监听器数据
     */
    public String handleCcDataByTask(Task task, WfTaskBo taskBo) {
        StringJoiner joiner = new StringJoiner(",");
        try {
            Object user = redisCache.getCacheObject(task.getProcessInstanceId() + "-ccUsers");
            if (Objects.nonNull(user)) {
                joiner.add(user.toString());
                redisCache.deleteObject(task.getProcessInstanceId() + "ccUsers");
            }
            //委外新品抄送对应人
            if ("2".equals(taskBo.getVariables().get("field101")) && "2".equals(taskBo.getVariables().get("subject"))) {
                Object wwUser = redisCache.getCacheObject(task.getProcessInstanceId() + "-brach1");
                if (Objects.nonNull(wwUser)) {
                    joiner.add(wwUser.toString());
                    redisCache.deleteObject(task.getProcessInstanceId() + "brach1");
                }
            }
        } catch (Exception e) {
            log.error("监听器数据获取失败: {}", e);
            throw new RuntimeException(e);
        }
        return StringUtils.isBlank(joiner.toString()) ? "" : joiner.toString();
    }


    /**
     *
     * 拒绝任务
     * @param taskBo
     *
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void taskReject(WfTaskBo taskBo) {
        log.info("开始拒绝任务，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId());

        try {
            // 查询并验证当前任务信息
            Task task = taskService.createTaskQuery().taskId(taskBo.getTaskId()).singleResult();
            if (ObjectUtil.isNull(task)) {
                throw new ServiceException("任务不存在，任务ID: " + taskBo.getTaskId());
            }
            // 检查任务是否被挂起
            if (task.isSuspended()) {
                throw new ServiceException("任务处于挂起状态，无法执行拒绝操作");
            }
            // 查询流程实例信息
            ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(taskBo.getProcInsId())
                    .singleResult();
            if (processInstance == null) {
                throw new ServiceException("流程实例不存在，流程实例ID: " + taskBo.getProcInsId());
            }
            //提前获取流程变量
            taskBo.setStatus(FlowableStatus.REJECTED);
            buildRunVar(taskBo);
            // 查询流程定义信息
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionId(task.getProcessDefinitionId())
                    .singleResult();

            // 设置当前认证用户，用于流程操作权限验证
            String userId = TaskUtils.getUserId();
            identityService.setAuthenticatedUserId(userId);

            // 添加拒绝审批的评论
            String comment = StringUtils.isNotBlank(taskBo.getComment()) ? taskBo.getComment() : "用户拒绝审批";
            taskService.addComment(taskBo.getTaskId(), taskBo.getProcInsId(), FlowComment.REJECT.getType(), comment);
            log.debug("添加拒绝评论成功，评论类型: {}, 内容: {}", FlowComment.REJECT.getType(), comment);

            // 设置流程状态为已终结，标记流程为终止状态
            runtimeService.setVariable(processInstance.getId(), ProcessConstants.PROCESS_STATUS_KEY, ProcessStatus.TERMINATED.getStatus());
            log.debug("设置流程状态为已终结，流程实例ID: {}", processInstance.getId());

            // 获取BPMN模型和结束事件节点
            BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());
            EndEvent endEvent = ModelUtils.getEndEvent(bpmnModel);
            if (endEvent == null) {
                throw new ServiceException("流程定义中未找到结束事件节点");
            }

            // 通过改变活动状态将流程强制终止到结束事件节点
            List<Execution> executions = runtimeService.createExecutionQuery()
                    .parentId(task.getProcessInstanceId())
                    .list();
            List<String> executionIds = executions.stream()
                    .map(Execution::getId)
                    .collect(Collectors.toList());

            log.debug("正在终止流程，执行实例数量: {}, 目标结束节点: {}", executionIds.size(), endEvent.getId());
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(task.getProcessInstanceId())
                    .moveExecutionsToSingleActivityId(executionIds, endEvent.getId())
                    .changeState();
            log.debug("流程终止操作完成");

            // 更新飞书三方审批实例
            updateFeishuInstance(task, taskBo);

            BotMessageDTO messageDTO = new BotMessageDTO();
            Map<String, Object> variables = taskBo.getVariables();
            messageDTO.setUserId(variables.get("stratUserId").toString());
            messageDTO.setUuid(IdUtil.fastSimpleUUID());
            messageDTO.setTitle(variables.get("approvalName").toString());
            String msg = "您提交审批任务被拒绝请及时查看!\r\n审批编号:" + variables.get("approvalNo") + "\r\n产品名称:" + variables.get("productName");
            messageDTO.setContent(msg);
            messageDTO.setStatus("拒绝");
            messageDTO.setTaskUrl(variables.get("pcUrl").toString());

            feishulApprovalUtil.sendBotMessage(messageDTO);

            // 处理抄送用户
            if (!this.makeCopy(taskBo)) {
                log.warn("抄送任务处理失败，但流程终止操作已完成");
            }

            log.info("任务拒绝成功，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId());
        } catch (ServiceException e) {
            log.error("任务拒绝业务异常，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId(), e);
            throw e;
        } catch (Exception e) {
            log.error("任务拒绝系统异常，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId(), e);
            throw new ServiceException("任务拒绝失败: " + e.getMessage());
        }
    }
    /**
     * 退回任务
     * 将当前任务退回到指定的历史节点，允许按照流程定义的拓扑结构进行回退操作
     *
     * @param bo 任务业务对象，包含任务ID、目标节点Key、退回意见等信息
     * @throws ServiceException 当退回操作失败时抛出，包括任务不存在、节点不可达、流程结构验证失败等情况
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void taskReturn(WfTaskBo bo) {
        log.info("开始退回任务，任务ID: {}, 目标节点Key: {}", bo.getTaskId(), bo.getTargetKey());

        try {
            //提前获取流程变量
            bo.setStatus(FlowableStatus.BACK);
            buildRunVar(bo);
            // 1. 参数验证
            validateTaskReturnParams(bo);

            // 2. 查询并验证任务信息
            Task task = queryAndValidateTask(bo.getTaskId());

            // 3. 验证流程结构和节点可达性
            validateProcessStructureAndReachability(bo, task);

            // 4. 执行退回操作
            String userId = performTaskReturnOperation(bo, task);

            // 更新飞书三方审批实例
            updateFeishuInstance(task, bo);

            Map<String, Object> variables = bo.getVariables();
            //任务退回单独发送消息通知
            for (String id : userId.split(",")) {
                BotMessageDTO messageDTO = new BotMessageDTO();
                messageDTO.setUserId(id);
                messageDTO.setUuid(IdUtil.fastSimpleUUID());
                messageDTO.setTitle(variables.get("approvalName").toString());
                String msg = "您的审批任务被退回请及时查看!\r\n审批编号:" + variables.get("approvalNo") + "\r\n产品名称:" + variables.get("productName");
                messageDTO.setContent(msg);
                messageDTO.setStatus("退回");
                messageDTO.setTaskUrl(variables.get("pcUrl").toString());
                feishulApprovalUtil.sendBotMessage(messageDTO);
            }

            log.info("任务退回成功，任务ID: {}, 目标节点: {}", bo.getTaskId(), bo.getTargetKey());

        } catch (ServiceException e) {
            log.error("任务退回业务异常，任务ID: {}, 目标节点: {}", bo.getTaskId(), bo.getTargetKey(), e);
            throw e;
        } catch (Exception e) {
            log.error("任务退回系统异常，任务ID: {}, 目标节点: {}", bo.getTaskId(), bo.getTargetKey(), e);
            throw new ServiceException("任务退回失败: " + e.getMessage());
        }
    }

    /**
     * 验证退回任务的参数
     *
     * @param bo 任务业务对象
     * @throws ServiceException 当参数不合法时抛出
     */
    private void validateTaskReturnParams(WfTaskBo bo) {
        if (ObjectUtil.isNull(bo)) {
            throw new ServiceException("任务业务对象不能为空");
        }
        if (StringUtils.isBlank(bo.getTaskId())) {
            throw new ServiceException("任务ID不能为空");
        }
        if (StringUtils.isBlank(bo.getTargetKey())) {
            throw new ServiceException("目标节点Key不能为空");
        }
        log.debug("退回任务参数验证通过，任务ID: {}, 目标节点: {}", bo.getTaskId(), bo.getTargetKey());
    }

    /**
     * 验证流程结构和节点可达性
     *
     * @param bo 任务业务对象
     * @param task 任务对象
     * @throws ServiceException 当流程结构验证失败时抛出
     */
    private void validateProcessStructureAndReachability(WfTaskBo bo, Task task) {
        // 获取流程定义信息
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(task.getProcessDefinitionId())
                .singleResult();
        if (processDefinition == null) {
            throw new ServiceException("流程定义不存在，定义ID: " + task.getProcessDefinitionId());
        }

        // 获取流程模型信息
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());
        if (bpmnModel == null) {
            throw new ServiceException("流程模型不存在，定义ID: " + processDefinition.getId());
        }

        // 获取当前任务节点元素
        FlowElement source = ModelUtils.getFlowElementById(bpmnModel, task.getTaskDefinitionKey());
        if (source == null) {
            throw new ServiceException("当前任务节点不存在，节点Key: " + task.getTaskDefinitionKey());
        }

        // 获取跳转的目标节点元素
        FlowElement target = ModelUtils.getFlowElementById(bpmnModel, bo.getTargetKey());
        if (target == null) {
            throw new ServiceException("目标节点不存在，节点Key: " + bo.getTargetKey());
        }
        log.debug("流程结构验证通过，节点可达性验证通过");
    }

    /**
     * 执行退回操作的核心逻辑
     *
     * @param bo 任务业务对象
     * @param task 任务对象
     */
    private String performTaskReturnOperation(WfTaskBo bo, Task task) {
        // 获取流程定义信息和模型
        ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery().processDefinitionId(task.getProcessDefinitionId()).singleResult();
        BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());

        // 检查目标节点的出节点是否为并行网关
        FlowNode targetNode = (FlowNode) bpmnModel.getFlowElement(bo.getTargetKey());
        // 如果是并行网关，先补全执行记录
        if (checkHasParallelGateway(targetNode)) {
            handleParallelGatewayRollback(task, bo.getTargetKey(), bpmnModel);
        }
        // 检查当前节点的出节点是否为并行网关
        FlowNode sourceNode = (FlowNode) bpmnModel.getFlowElement(task.getTaskDefinitionKey());
        boolean checked = checkHasParallelGateway(sourceNode);
        String assignee ="";
        if ("1".equals(bo.getReturnType())) {
            // 记录退回的源节点信息
            Map<String, Object> variables = new HashMap<>();
            UserTask userTask = (UserTask) bpmnModel.getFlowElement(bo.getTargetKey());
            assignee = userTask.getAssignee();
            if ("${assignee}".equals(assignee) || StringUtils.isEmpty(assignee)) {
                assignee = String.join(",", userTask.getCandidateUsers());
            }
            if ("${initiator}".equals(assignee)) {
                assignee = bo.getVariables().get("stratUserId").toString();
            }
            variables.put("userId", assignee);
            variables.put("rollbackSourceActivityId", task.getTaskDefinitionKey());
            variables.put("rollbackTargetActivityId", bo.getTargetKey());
            variables.put("rollbackFlag", true);
            runtimeService.setVariables(task.getProcessInstanceId(), variables);
            if (checked) {
                String comment = StringUtils.isNotBlank(bo.getComment()) ? bo.getComment() : "任务退回操作";
                taskService.addComment(task.getId(), bo.getProcInsId(), FlowComment.REBACK.getType(), comment);
                executeParallelToBeforeRollback(task, bo.getTargetKey(), bpmnModel);
            }else {
                moveTaskToTargetNode(bo, bpmnModel,checked,task);
            }
        } else {
            //执行标准退回操作
            moveTaskToTargetNode(bo, bpmnModel,checked,task);
        }
        // 设置任务节点名称
        bo.setTaskName(task.getName());
        log.debug("已设置任务节点名称: {}", task.getName());

        // 处理抄送用户
        if (!this.makeCopy(bo)) {
            log.warn("抄送任务处理失败，但退回操作已完成");
        }
        return assignee;
    }

    /**
     * 执行并行网关退回网关前节点
     */
    private void executeParallelToBeforeRollback(Task currentTask, String targetNodeId,BpmnModel bpmnModel) {
        try {
            // 分析网关信息
            ParallelGatewayAnalysis gatewayAnalysis = analyzeParallelGateway(currentTask, bpmnModel);

            // 暂停其他并行任务
            suspendOtherParallelTasks(gatewayAnalysis,currentTask.getProcessInstanceId());
            runtimeService.setVariable(currentTask.getProcessInstanceId(), "parallelToBefore",true);
            //  执行跳转
            runtimeService.createChangeActivityStateBuilder()
                    .processInstanceId(currentTask.getProcessInstanceId())
                    .moveActivityIdTo(currentTask.getTaskDefinitionKey(), targetNodeId)
                    .changeState();

        } catch (Exception e) {
            log.error("并行网关节点退回失败: " + e.getMessage());
        }
    }

    /**
     * 暂停其他并行任务
     */
    private void suspendOtherParallelTasks(ParallelGatewayAnalysis analysis,
                                           String processInstanceId) {
        // 暂停其他分支的任务
        for (BranchAnalysis branch : analysis.getBranches()) {
            // 跳过当前分支
            if (branch == analysis.getCurrentBranch()) {
                continue;
            }

            for (UserTask userTask : branch.getUserTasks()) {
                List<Task> tasks = taskService.createTaskQuery()
                        .processInstanceId(processInstanceId)
                        .taskDefinitionKey(userTask.getId())
                        .active()
                        .list();

                for (Task task : tasks) {
                    // 设置暂停标记
                    Map<String, Object> taskVars = new HashMap<>();
                    taskVars.put("suspendedByRollback", true);
                    taskVars.put("suspendedTime", new Date());
                    taskService.setVariables(task.getId(), taskVars);

                    // 降低优先级
                    taskService.setPriority(task.getId(), 0);
                }
            }
        }
    }

    /**
     * 分析并行网关
     */
    private ParallelGatewayAnalysis analyzeParallelGateway(Task task, BpmnModel bpmnModel) {
        ParallelGatewayAnalysis analysis = new ParallelGatewayAnalysis();

        // 获取当前节点
        FlowElement currentElement = bpmnModel.getFlowElement(task.getTaskDefinitionKey());
        analysis.setCurrentElement(currentElement);

        // 查找上游并行网关
        ParallelGateway forkGateway = findUpstreamParallelGateway(currentElement);
        if (forkGateway == null) {
            throw new RuntimeException("未找到并行网关");
        }
        analysis.setForkGateway(forkGateway);

        // 分析所有分支
        List<BranchAnalysis> branches = analyzeBranches(forkGateway, bpmnModel);
        analysis.setBranches(branches);

        // 找到当前分支
        BranchAnalysis currentBranch = findCurrentBranch(task, branches);
        analysis.setCurrentBranch(currentBranch);

        return analysis;
    }

    /**
     * 查找当前分支
     */
    private BranchAnalysis findCurrentBranch(Task task, List<BranchAnalysis> branches) {
        String currentTaskId = task.getTaskDefinitionKey();

        for (BranchAnalysis branch : branches) {
            for (UserTask userTask : branch.getUserTasks()) {
                if (userTask.getId().equals(currentTaskId)) {
                    return branch;
                }
            }
        }

        throw new RuntimeException("未找到当前任务所在分支");
    }

    /**
     * 查找上游并行网关
     */
    private ParallelGateway findUpstreamParallelGateway(FlowElement element) {
        if (element == null) {
            return null;
        }

        Queue<FlowElement> queue = new LinkedList<>();
        Set<String> visited = new HashSet<>();

        queue.add(element);

        while (!queue.isEmpty()) {
            FlowElement current = queue.poll();

            if (visited.contains(current.getId())) {
                continue;
            }
            visited.add(current.getId());

            if (current instanceof ParallelGateway) {
                return (ParallelGateway) current;
            }

            // 向上游查找
            if (current instanceof FlowNode) {
                FlowNode flowNode = (FlowNode) current;
                for (SequenceFlow incoming : flowNode.getIncomingFlows()) {
                    queue.add(incoming.getSourceFlowElement());
                }
            }
        }

        return null;
    }

    /**
     * 分析所有分支
     */
    private List<BranchAnalysis> analyzeBranches(ParallelGateway forkGateway, BpmnModel bpmnModel) {
        List<BranchAnalysis> branches = new ArrayList<>();

        for (SequenceFlow branchFlow : forkGateway.getOutgoingFlows()) {
            BranchAnalysis branch = new BranchAnalysis();
            branch.setStartElement(branchFlow.getTargetFlowElement());

            // 查找分支中的用户任务
            List<UserTask> userTasks = findUserTasksInBranch(branchFlow.getTargetFlowElement(),
                    bpmnModel, new HashSet<>());
            branch.setUserTasks(userTasks);

            branches.add(branch);
        }

        return branches;
    }

    /**
     * 查找分支中的用户任务
     */
    private List<UserTask> findUserTasksInBranch(FlowElement start, BpmnModel bpmnModel,
                                                 Set<String> visited) {
        List<UserTask> userTasks = new ArrayList<>();

        if (start == null || visited.contains(start.getId())) {
            return userTasks;
        }
        visited.add(start.getId());

        if (start instanceof UserTask) {
            userTasks.add((UserTask) start);
        }

        if (start instanceof FlowNode) {
            FlowNode flowNode = (FlowNode) start;

            for (SequenceFlow outgoing : flowNode.getOutgoingFlows()) {
                userTasks.addAll(findUserTasksInBranch(outgoing.getTargetFlowElement(), bpmnModel, visited));
            }
        }

        return userTasks;
    }


    private void moveTaskToTargetNode(WfTaskBo bo, BpmnModel bpmnModel,boolean checked, Task currentTask) {
        // 获取所有正常进行的任务
        List<Task> runTaskList = taskService.createTaskQuery()
                .processInstanceId(bo.getProcInsId())
                .list();
        List<String> runTaskKeyList = runTaskList.stream()
                .map(Task::getTaskDefinitionKey)
                .collect(Collectors.toList());

        // 获取需要退回的任务节点列表
        FlowElement target = ModelUtils.getFlowElementById(bpmnModel, bo.getTargetKey());
        List<UserTask> currentUserTaskList = FlowableUtils.iteratorFindChildUserTasks(target, runTaskKeyList, null, null);
        List<String> currentIds = currentUserTaskList.stream()
                .map(UserTask::getId)
                .collect(Collectors.toList());

        // 获取需要设置退回评论的任务ID列表
        List<String> currentTaskIds = new ArrayList<>();
        for (String currentId : currentIds) {
            for (Task runTask : runTaskList) {
                if (currentId.equals(runTask.getTaskDefinitionKey())) {
                    currentTaskIds.add(runTask.getId());
                    break;
                }
            }
        }

        // 设置当前认证用户
        identityService.setAuthenticatedUserId(TaskUtils.getUserId());

        // 设置退回意见
        String comment = StringUtils.isNotBlank(bo.getComment()) ? bo.getComment() : "任务退回操作";
        for (String currentTaskId : currentTaskIds) {
            taskService.addComment(currentTaskId, bo.getProcInsId(),
                    FlowComment.REBACK.getType(), comment);
        }
        log.debug("已添加退回评论，评论内容: {}", comment);

        try {
            // 执行退回操作：将当前任务回退到目标节点
            log.debug("执行退回操作，目标节点: {}, 需要退回的任务数量: {}", bo.getTargetKey(), currentIds.size());
            if (checked) {
                List<Execution> executions = runtimeService.createExecutionQuery()
                        .parentId(currentTask.getProcessInstanceId())
                        .list();
                List<String> executionIds = executions.stream()
                        .map(Execution::getId)
                        .collect(Collectors.toList());
                // 终止所有当前执行流
                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(currentTask.getProcessInstanceId())
                        .moveExecutionsToSingleActivityId(executionIds, bo.getTargetKey())
                        .changeState();
                taskService.deleteTasks(currentTaskIds, "Rollback to previous node");

            }else{
                runtimeService.createChangeActivityStateBuilder()
                        .processInstanceId(currentTask.getProcessInstanceId())
                        .moveActivityIdsToSingleActivityId(currentIds, bo.getTargetKey())
                        .changeState();
            }
            log.debug("退回操作执行成功");

        } catch (FlowableObjectNotFoundException e) {
            throw new ServiceException("未找到流程实例，流程可能已发生变化或已结束");
        } catch (FlowableException e) {
            throw new ServiceException("无法执行退回操作: " + e.getMessage());
        }
    }

    /**
     * 检查是否连接并行网关
     */
    private boolean checkHasParallelGateway(FlowNode node) {
        return node.getOutgoingFlows().stream()
                .map(SequenceFlow::getTargetFlowElement)
                .anyMatch(element -> element instanceof ParallelGateway);
    }

    /**
     * 处理并行节点退回时的执行记录补全
     */
    public void handleParallelGatewayRollback(Task currentTask, String targetActivityId, BpmnModel bpmnModel) {
        //  获取目标节点和出节点
        FlowNode targetNode = (FlowNode) bpmnModel.getFlowElement(targetActivityId);
        List<SequenceFlow> outgoingFlows = targetNode.getOutgoingFlows();

        for (SequenceFlow flow : outgoingFlows) {
            FlowElement targetElement = flow.getTargetFlowElement();
            // 判断是否为并行网关
            if (targetElement instanceof ParallelGateway) {
                ParallelGateway parallelGateway = (ParallelGateway) targetElement;
                handleParallelGatewayExecution(currentTask, parallelGateway, targetActivityId);
                break;
            }
        }
    }

    /**
     * 处理并行网关执行记录
     */
    private void handleParallelGatewayExecution(Task currentTask,
                                                ParallelGateway parallelGateway,
                                                String rollbackNodeId) {
        // 获取并行网关的所有入节点
        List<SequenceFlow> incomingFlows = parallelGateway.getIncomingFlows();
        List<FlowNode> incomingNodes = new ArrayList<>();

        for (SequenceFlow flow : incomingFlows) {
            FlowElement sourceElement = flow.getSourceFlowElement();
            if (sourceElement instanceof FlowNode) {
                incomingNodes.add((FlowNode) sourceElement);
            }
        }

        // 查询当前已有的执行记录
        List<Execution> existingExecutions = runtimeService.createExecutionQuery()
                .processInstanceId(currentTask.getProcessInstanceId())
                .activityId(parallelGateway.getId())
                .list();

        Set<String> existingActivityIds = existingExecutions.stream()
                .map(Execution::getActivityId)
                .collect(Collectors.toSet());

        // 为每个并行分支创建执行记录（除了回退的节点）
        for (FlowNode incomingNode : incomingNodes) {
            // 排除回退的节点本身
            if (!incomingNode.getId().equals(rollbackNodeId)) {
                // 检查是否已存在执行记录
                boolean exists = existingActivityIds.contains(incomingNode.getId());

                if (!exists) {
                    // 创建新的执行记录
                    saveExecution(currentTask,parallelGateway.getId());
                }
            }
        }
    }

    /**
     * 补act_ru_execution表数
     */
    void saveExecution(Task task,String id){
        ExecutionEntityManager executionEntityManager=engineConfig.getExecutionEntityManager();
        IdGenerator idGenerator = engineConfig.getIdGenerator();
        ExecutionEntity execution = executionEntityManager.create();
        execution.setId(idGenerator.getNextId());
        execution.setProcessDefinitionId(task.getProcessDefinitionId());
        execution.setParentId(task.getProcessInstanceId());
        execution.setProcessInstanceId(task.getProcessInstanceId());
        execution.setRootProcessInstanceId(task.getProcessInstanceId());
        execution.setActive(false);
        ((ExecutionEntityImpl) execution).setActivityId(id);
        execution.setSuspensionState(1);
        execution.setRevision(0);
        execution.setStartTime(new Date());
        execution.setTenantId(null);
        ((ExecutionEntityImpl) execution).setIsScope(false);
        ((ExecutionEntityImpl) execution).setCountEnabled(true);
        managementService.executeCommand(new SaveExecutionCmd(execution,idGenerator));
    }

    /**
     * 查询当前任务可退回的节点列表
     * 1. 验证任务是否存在
     * 2. 获取流程定义模型
     * 3. 查询历史已完成用户任务节点
     * 4. 验证节点可达性（串行关系）
     *
     * @param bo 任务业务对象，必须包含taskId和procInsId
     * @return 可退回的节点列表（UserTask类型）
     * @throws ServiceException 当参数无效或任务不存在时抛出
     */
    @Override
    public List<FlowElement> findReturnTaskList(WfTaskBo bo) {
        log.info("查询可退回节点列表，任务ID: {}, 流程实例ID: {}", bo.getTaskId(), bo.getProcInsId());

        try {
            // 1. 参数验证
            if (StringUtils.isBlank(bo.getTaskId())) {
                throw new ServiceException("任务ID不能为空");
            }

            // 2. 查询当前任务
            Task task = taskService.createTaskQuery()
                    .taskId(bo.getTaskId())
                    .singleResult();
            if (task == null) {
                throw new ServiceException("任务不存在或已结束");
            }

            // 3. 获取流程定义信息
            ProcessDefinition processDefinition = repositoryService
                    .createProcessDefinitionQuery()
                    .processDefinitionId(task.getProcessDefinitionId())
                    .singleResult();
            if (processDefinition == null) {
                throw new ServiceException("流程定义不存在");
            }

            // 4. 获取流程模型信息
            BpmnModel bpmnModel = repositoryService.getBpmnModel(processDefinition.getId());
            if (bpmnModel == null) {
                throw new ServiceException("流程模型不存在");
            }

            // 5. 查询历史已完成用户任务节点
            List<HistoricActivityInstance> activityInstanceList = historyService
                    .createHistoricActivityInstanceQuery()
                    .processInstanceId(task.getProcessInstanceId())
                    .activityType(BpmnXMLConstants.ELEMENT_TASK_USER)
                    .finished()
                    .orderByHistoricActivityInstanceEndTime().asc()
                    .list();

            // 6. 过滤掉当前任务节点
            List<String> activityIdList = activityInstanceList.stream()
                    .map(HistoricActivityInstance::getActivityId)
                    .filter(activityId -> !StringUtils.equals(activityId, task.getTaskDefinitionKey()))
                    .distinct()
                    .collect(Collectors.toList());

            // 7. 获取当前任务节点元素
            FlowElement source = ModelUtils.getFlowElementById(bpmnModel, task.getTaskDefinitionKey());
            List<FlowElement> elementList = new ArrayList<>();

            // 8. 验证每个历史节点的可达性
            for (String activityId : activityIdList) {
//                FlowElement target = ModelUtils.getFlowElementById(bpmnModel, activityId);
//                if (target != null && ModelUtils.isSequentialReachable(source, target, new HashSet<>())) {
//                    elementList.add(target);
//                }
                FlowElement target = ModelUtils.getFlowElementById(bpmnModel, activityId);
                elementList.add(target);
            }

            log.info("找到{}个可退回节点", elementList.size());
                return elementList;

        } catch (ServiceException e) {
            log.error("查询可退回节点业务异常", e);
            throw e;
        } catch (Exception e) {
            log.error("查询可退回节点系统异常", e);
            throw new ServiceException("查询可退回节点失败: " + e.getMessage());
        }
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




    /**
     *
     * 加签任务
     * 将当前任务加签给其他用户处理，原处理人成为任务的所有者
     *
     * @param bo 任务业务对象，包含任务ID、被加签用户ID、加签意见等信息
     * @throws ServiceException 当加签操作失败时抛出，包括任务不存在、用户不存在等情况
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delegateTask(WfTaskBo bo) {
        log.info("开始加签任务，任务ID: {}, 加签给用户ID: {}", bo.getTaskId(), bo.getUserId());

        try {
            //提前获取流程变量
            bo.setStatus(FlowableStatus.COUNTERSIGN);
            buildRunVar(bo);
            // 1. 参数验证
            validateDelegateParams(bo);

            // 2. 查询并验证相关数据
            Task task = queryAndValidateTask(bo.getTaskId());
            SysUser targetUser = queryAndValidateUser(bo.getUserId());

            // 3. 执行加签操作
            performDelegateOperation(bo, task, targetUser);

            // 更新飞书三方审批实例
            updateFeishuInstance(task, bo);

            // 发送任务的通知
            sendTaskNotifications(task, bo);

            log.info("任务加签成功，任务ID: {}, 原处理人: {}, 新处理人: {}",
                    bo.getTaskId(), TaskUtils.getUserId(), bo.getUserId());

        } catch (ServiceException e) {
            log.error("任务加签业务异常，任务ID: {}, 目标用户ID: {}", bo.getTaskId(), bo.getUserId(), e);
            throw e;
        } catch (Exception e) {
            log.error("任务加签系统异常，任务ID: {}, 目标用户ID: {}", bo.getTaskId(), bo.getUserId(), e);
            throw new ServiceException("任务委派失败: " + e.getMessage());
        }
    }

    /**
     * 验证委派操作的参数
     *
     * @param bo 任务业务对象
     * @throws ServiceException 当参数不合法时抛出
     */
    private void validateDelegateParams(WfTaskBo bo) {
        if (ObjectUtil.isNull(bo)) {
            throw new ServiceException("任务业务对象不能为空");
        }
        if (StringUtils.isBlank(bo.getTaskId())) {
            throw new ServiceException("任务ID不能为空");
        }
        if (StringUtils.isBlank(bo.getUserId())) {
            throw new ServiceException("被委派用户ID不能为空");
        }

        // 检查是否将任务委派给自己
        String currentUserId = TaskUtils.getUserId();
        if (StringUtils.equals(bo.getUserId(), currentUserId)) {
            throw new ServiceException("不能将任务委派给自己");
        }
    }

    /**
     * 查询并验证任务信息
     *
     * @param taskId 任务ID
     * @return 任务对象
     * @throws ServiceException 当任务不存在或已被挂起时抛出
     */
    private Task queryAndValidateTask(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (ObjectUtil.isEmpty(task)) {
            throw new ServiceException("任务不存在，任务ID: " + taskId);
        }

        // 检查任务是否被挂起
        if (task.isSuspended()) {
            throw new ServiceException("任务处于挂起状态，无法执行委派操作");
        }

        log.debug("任务验证通过，任务定义: {}, 流程实例: {}", task.getTaskDefinitionKey(), task.getProcessInstanceId());
        return task;
    }

    /**
     * 查询并验证用户信息
     *
     * @param userId 用户ID
     * @return 用户对象
     * @throws ServiceException 当用户不存在时抛出
     */
    private SysUser queryAndValidateUser(String userId) {
        SysUser sysUser = sysUserMapper.selectUserById(userId);
        if (sysUser == null) {
            throw new ServiceException("被委派用户不存在，用户ID: " + userId);
        }

        log.debug("用户验证通过，用户昵称: {}, 用户ID: {}", sysUser.getNickName(), userId);
        return sysUser;
    }

    /**
     * 执行委派操作的核心逻辑
     *
     * @param bo 任务业务对象
     * @param task 任务对象
     * @param targetUser 被委派用户对象
     */
    private void performDelegateOperation(WfTaskBo bo, Task task, SysUser targetUser) {
        // 设置当前认证用户，用于流程操作权限验证
        String currentUserId = TaskUtils.getUserId();
        identityService.setAuthenticatedUserId(currentUserId);

        // 构建委派评论，格式: 原处理人->被委派人: 委派意见
        String delegateComment = buildDelegateComment(currentUserId, targetUser, bo.getComment());
        log.debug("构建委派评论: {}", delegateComment);

        // 添加委派审批意见
        taskService.addComment(bo.getTaskId(), task.getProcessInstanceId(),
                FlowComment.DELEGATE.getType(), delegateComment);
        log.debug("已添加委派评论");

        // 设置任务所有者（原处理人保持对任务的所有权）
        //taskService.setOwner(bo.getTaskId(), currentUserId);
        log.debug("已设置任务所有者: {}", currentUserId);

        // 执行委派操作
        taskService.delegateTask(bo.getTaskId(), bo.getUserId());
        log.debug("已执行委派，新处理人: {}", bo.getUserId());

        // 设置任务节点名称
        bo.setTaskName(task.getName());
        log.debug("已设置任务节点名称: {}", task.getName());

        // 处理抄送用户
        if (!this.makeCopy(bo)) {
            log.warn("抄送任务处理失败，但委派操作已完成");
        }
    }

    /**
     * 构建委派评论
     *
     * @param currentUserId 当前用户ID
     * @param targetUser 目标用户对象
     * @param comment 委派意见
     * @return 完整的委派评论
     */
    private String buildDelegateComment(String currentUserId, SysUser targetUser, String comment) {
        StringBuilder commentBuilder = new StringBuilder();
        String currentUserName = TaskUtils.getNickName();
        String targetUserName = targetUser.getNickName();

        // 格式: 原处理人昵称->被委派人昵称: 委派意见
        commentBuilder.append(currentUserName).append("->").append(targetUserName);

        if (StringUtils.isNotBlank(comment)) {
            commentBuilder.append(": ").append(comment);
        } else {
            commentBuilder.append(": 任务加签");
        }

        return commentBuilder.toString();
    }

    /**
     * 转办任务
     * 将当前任务完全转移给其他用户处理，原处理人失去对任务的控制权
     * 与委托任务的区别：转办是不可撤销的，任务完全移交给新处理人
     *
     * @param bo 任务业务对象，包含任务ID、转办用户ID、转办意见等信息
     * @throws ServiceException 当转办操作失败时抛出，包括任务不存在、用户不存在等情况
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferTask(WfTaskBo bo) {
        log.info("开始转办任务，任务ID: {}, 转办给用户ID: {}", bo.getTaskId(), bo.getUserId());

        try {
            //提前获取流程变量
            bo.setStatus(FlowableStatus.TRANSFERRED);
            buildRunVar(bo);
            // 1. 参数验证
            validateTransferParams(bo);

            // 2. 查询并验证相关数据
            Task task = queryAndValidateTask(bo.getTaskId());
            SysUser targetUser = queryAndValidateUser(bo.getUserId());

            // 3. 执行转办操作
            performTransferOperation(bo, task, targetUser);

            // 更新飞书三方审批实例
            updateFeishuInstance(task, bo);

            // 发送任务的通知
            sendTaskNotifications(task, bo);

            log.info("任务转办成功，任务ID: {}, 原处理人: {}, 新处理人: {}",
                    bo.getTaskId(), TaskUtils.getUserId(), bo.getUserId());

        } catch (ServiceException e) {
            log.error("任务转办业务异常，任务ID: {}, 目标用户ID: {}", bo.getTaskId(), bo.getUserId(), e);
            throw e;
        } catch (Exception e) {
            log.error("任务转办系统异常，任务ID: {}, 目标用户ID: {}", bo.getTaskId(), bo.getUserId(), e);
            throw new ServiceException("任务转办失败: " + e.getMessage());
        }
    }

    /**
     * 验证转办操作的参数
     *
     * @param bo 任务业务对象
     * @throws ServiceException 当参数不合法时抛出
     */
    private void validateTransferParams(WfTaskBo bo) {
        if (ObjectUtil.isNull(bo)) {
            throw new ServiceException("任务业务对象不能为空");
        }
        if (StringUtils.isBlank(bo.getTaskId())) {
            throw new ServiceException("任务ID不能为空");
        }
        if (StringUtils.isBlank(bo.getUserId())) {
            throw new ServiceException("转办用户ID不能为空");
        }

        // 检查是否将任务转办给自己
        String currentUserId = TaskUtils.getUserId();
        if (StringUtils.equals(bo.getUserId(), currentUserId)) {
            throw new ServiceException("不能将任务转办给自己");
        }

        log.debug("转办参数验证通过，当前用户: {}, 目标用户: {}", currentUserId, bo.getUserId());
    }

    /**
     * 执行转办操作的核心逻辑
     *
     * @param bo 任务业务对象
     * @param task 任务对象
     * @param targetUser 转办用户对象
     */
    private void performTransferOperation(WfTaskBo bo, Task task, SysUser targetUser) {
        // 设置当前认证用户，用于流程操作权限验证
        String currentUserId = TaskUtils.getUserId();
        identityService.setAuthenticatedUserId(currentUserId);

        // 构建转办评论，格式: 原处理人->转办用户: 转办意见
        String transferComment = buildTransferComment(currentUserId, targetUser, bo.getComment());
        log.debug("构建转办评论: {}", transferComment);

        // 添加转办审批意见
        taskService.addComment(bo.getTaskId(), task.getProcessInstanceId(),
                FlowComment.TRANSFER.getType(), transferComment);
        log.debug("已添加转办评论");

        // 设置任务所有者（原处理人保持对任务的所有权，便于追溯）
        //taskService.setOwner(bo.getTaskId(), currentUserId);
        //log.debug("已设置任务所有者: {}", currentUserId);

        // 执行转办操作，任务完全转移给新处理人
        taskService.setAssignee(bo.getTaskId(), bo.getUserId());
        log.debug("已完成任务转办，新处理人: {}", bo.getUserId());

        // 设置任务节点名称，便于后续操作
        bo.setTaskName(task.getName());
        log.debug("已设置任务节点名称: {}", task.getName());

        // 处理抄送用户
        if (!this.makeCopy(bo)) {
            log.warn("抄送任务处理失败，但转办操作已完成");
        }
    }

    /**
     * 构建转办评论
     * 转办评论格式：原处理人昵称->转办用户昵称: 转办意见
     *
     * @param currentUserId 当前用户ID
     * @param targetUser 目标用户对象
     * @param comment 转办意见
     * @return 完整的转办评论
     */
    private String buildTransferComment(String currentUserId, SysUser targetUser, String comment) {
        StringBuilder commentBuilder = new StringBuilder();
        String currentUserName = TaskUtils.getNickName();
        String targetUserName = targetUser.getNickName();

        // 格式: 原处理人昵称->转办用户昵称: 转办意见
        commentBuilder.append(currentUserName).append("->").append(targetUserName);

        if (StringUtils.isNotBlank(comment)) {
            commentBuilder.append(": ").append(comment);
        } else {
            commentBuilder.append(": 任务转办");
        }

        return commentBuilder.toString();
    }

    @Override
    public void stopProcess(WfTaskBo bo) {

    }



    /**
     * 撤回流程实例
     * 该方法允许用户撤回已经提交但尚未被下一节点处理的工作流任务
     *
     * @param taskBo 任务业务对象，包含任务ID、流程实例ID等信息
     * @throws ServiceException 当撤回操作失败时抛出，包括流程已结束、无权限或下一节点已处理等情况
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void revokeProcess(WfTaskBo taskBo) {
        log.info("开始撤回流程，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId());

        try {
            Task task = taskService.createTaskQuery().taskId(taskBo.getTaskId()).singleResult();
            if (ObjectUtil.isNull(task)) {
                throw new ServiceException("任务不存在，任务ID: " + taskBo.getTaskId());
            }
            //提前获取流程变量
            taskBo.setStatus(FlowableStatus.CANCELED);
            buildRunVar(taskBo);
            // 1. 参数验证
            validateRevokeParams(taskBo);
            String userId = TaskUtils.getUserId();
            // 2. 验证用户权限（是否为流程发起人）
            if (!isProcessInitiator(task.getProcessInstanceId(), userId)) {
                throw new ServiceException("只有流程发起人才能撤回");
            }
            // 2. 检查下一审批人是否已审批
            if (isNextApproverProcessed(task)) {
                throw new ServiceException("下一审批人已处理，无法撤回");
            }

            taskService.addComment(task.getId(), task.getProcessInstanceId(), FlowComment.REVOKE.getType(),"流程被发起人撤回");
            //执行撤回，删除任务
            runtimeService.deleteProcessInstance(task.getProcessInstanceId(),"审批撤回");

            // 更新飞书三方审批实例
            updateFeishuInstance(task, taskBo);
            log.info("流程撤回成功，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId());

        } catch (ServiceException e) {
            log.error("流程撤回业务异常，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId(), e);
            throw e;
        } catch (Exception e) {
            log.error("流程撤回系统异常，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId(), e);
            throw new ServiceException("流程撤回失败: " + e.getMessage());
        }
    }


    /**
     * 检查用户是否为流程发起人
     */
    private boolean isProcessInitiator(String processInstanceId, String userId) {
        HistoricProcessInstance processInstance = historyService
                .createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        return userId.equals(processInstance.getStartUserId());
    }

    /**
     * 检查下一审批人是否已处理
     */
    private boolean isNextApproverProcessed(Task currentTask) {
        // 获取当前任务的后续任务
        List<HistoricTaskInstance> subsequentTasks = historyService
                .createHistoricTaskInstanceQuery()
                .processInstanceId(currentTask.getProcessInstanceId())
                .taskCreatedAfter(currentTask.getCreateTime())
                .orderByTaskCreateTime()
                .asc()
                .list();

        // 如果有后续任务且已完成，说明下一审批人已处理
        return subsequentTasks.stream()
                .anyMatch(task -> task.getEndTime() != null);
    }


    /**
     * 验证撤回操作的参数
     *
     * @param taskBo 任务业务对象
     * @throws ServiceException 当参数不合法时抛出
     */
    private void validateRevokeParams(WfTaskBo taskBo) {
        if (ObjectUtil.isNull(taskBo)) {
            throw new ServiceException("任务业务对象不能为空");
        }
        if (StringUtils.isBlank(taskBo.getTaskId())) {
            throw new ServiceException("任务ID不能为空");
        }
        if (StringUtils.isBlank(taskBo.getProcInsId())) {
            throw new ServiceException("流程实例ID不能为空");
        }
    }

    /**
     * 验证流程实例是否处于活动状态
     *
     * @param taskBo 任务业务对象
     * @return 流程实例对象
     * @throws ServiceException 当流程实例不存在或已结束时抛出
     */
    /**
     * 验证流程实例是否处于活动状态
     *
     * @param taskBo 任务业务对象，包含流程实例ID等信息
     * @return ProcessInstance 活动的流程实例对象
     * @throws ServiceException 当流程实例不存在或已结束时抛出
     */
    private ProcessInstance validateProcessInstanceActive(WfTaskBo taskBo) {
        // 查询指定流程实例ID的活动实例
        ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                .processInstanceId(taskBo.getProcInsId())
                .active()
                .singleResult();
        if (ObjectUtil.isNull(processInstance)) {
            throw new ServiceException("流程已结束或已挂起，无法执行撤回操作，流程实例ID: " + taskBo.getProcInsId());
        }
        log.debug("流程实例验证通过，当前状态: 活动");
        return processInstance;
    }

    /**
     * 验证用户撤回权限
     *
     * @param taskBo 任务业务对象
     * @return 历史任务实例对象
     * @throws ServiceException 当用户无权限或任务不存在时抛出
     */
    private HistoricTaskInstance validateUserPermissions(WfTaskBo taskBo) {
        HistoricTaskInstance currentTask = historyService.createHistoricTaskInstanceQuery()
                .taskId(taskBo.getTaskId())
                .taskAssignee(TaskUtils.getUserId())
                .singleResult();
        if (ObjectUtil.isNull(currentTask)) {
            throw new ServiceException("当前任务不存在或您无权操作此任务，无法执行撤回操作，任务ID: " + taskBo.getTaskId());
        }
        log.debug("用户权限验证通过，当前用户: {}", TaskUtils.getUserId());
        return currentTask;
    }

    /**
     * 验证业务逻辑完整性
     *
     * @param taskBo 任务业务对象
     * @param currentTask 当前任务实例
     * @param bpmnModel BPMN模型
     * @throws ServiceException 当业务逻辑不允许撤回时抛出
     */
    private void validateBusinessLogic(WfTaskBo taskBo, HistoricTaskInstance currentTask, BpmnModel bpmnModel) {
        // 获取当前用户任务节点
        UserTask currentUserTask = ModelUtils.getUserTaskByKey(bpmnModel, currentTask.getTaskDefinitionKey());
        if (currentUserTask == null) {
            throw new ServiceException("无法找到对应的用户任务节点");
        }

        // 查找当前任务节点的下一级用户任务列表
        List<UserTask> nextUserTaskList = ModelUtils.findNextUserTasks(currentUserTask);
        List<String> nextUserTaskKeys = nextUserTaskList.stream()
                .map(UserTask::getId)
                .collect(Collectors.toList());

        // 检查下一级任务是否已经处理，已处理的任务不允许撤回
        List<HistoricTaskInstance> finishedTaskList = historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(taskBo.getProcInsId())
                .taskCreatedAfter(currentTask.getEndTime())
                .finished()
                .list();

        for (HistoricTaskInstance finishedTask : finishedTaskList) {
            if (CollUtil.contains(nextUserTaskKeys, finishedTask.getTaskDefinitionKey())) {
                throw new ServiceException("下一流程节点已处理，无法执行撤回操作，已处理节点: " + finishedTask.getTaskDefinitionKey());
            }
        }

        log.debug("业务逻辑验证通过，下一节点尚未处理");
    }

    /**
     * 执行撤回操作的核心逻辑
     *
     * @param taskBo 任务业务对象
     * @param processInstance 流程实例对象
     * @param currentTask 当前任务实例
     * @param bpmnModel BPMN模型
     */
    private void performRevokeOperation(WfTaskBo taskBo, ProcessInstance processInstance,
                                       HistoricTaskInstance currentTask, BpmnModel bpmnModel) {
        // 设置当前操作用户身份
        String currentUserId = TaskUtils.getUserId();
        identityService.setAuthenticatedUserId(currentUserId);

        // 获取当前流程实例的所有激活任务
        List<Task> activateTaskList = taskService.createTaskQuery()
                .processInstanceId(taskBo.getProcInsId())
                .list();

        log.debug("当前激活任务数量: {}", activateTaskList.size());

        // 终止所有激活的任务
        for (Task task : activateTaskList) {
            try {
                log.debug("正在终止任务: {}, 任务定义: {}", task.getId(), task.getTaskDefinitionKey());
                runtimeService.deleteProcessInstance(taskBo.getProcInsId(),
                    StringUtils.isNotBlank(taskBo.getComment()) ? taskBo.getComment() : "用户主动撤回");
                break; // 终止流程实例后无需继续处理其他任务
            } catch (Exception e) {
                log.warn("终止任务失败: {}", task.getId(), e);
                throw new ServiceException("撤回操作失败: " + e.getMessage());
            }
        }

        // 添加撤回操作的评论
        String comment = StringUtils.isNotBlank(taskBo.getComment()) ? taskBo.getComment() : "用户主动撤回流程";
        taskService.addComment(taskBo.getTaskId(), taskBo.getProcInsId(), FlowComment.NORMAL.getType(), comment);
        log.debug("已添加撤回评论: {}", comment);

        // 设置流程状态
        runtimeService.setVariable(processInstance.getId(), ProcessConstants.PROCESS_STATUS_KEY, ProcessStatus.CANCELED.getStatus());
        log.debug("已设置流程状态为已取消");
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

    /**
     * 根据流程实例ID查询当前所有活动任务信息
     *
     * @param procInsId 流程实例ID
     * @return 当前所有活动任务信息列表，包含任务ID、处理人等信息，如果流程已结束返回空列表
     */
    @Override
    public List<WfCurrentTaskInfo> getCurrentTasksByProcessInstanceId(String procInsId) {
        log.info("根据流程实例ID查询当前所有活动任务信息，procInsId: {}", procInsId);

        try {
            if (StringUtils.isBlank(procInsId)) {
                throw new ServiceException("流程实例ID不能为空");
            }

            // 验证流程实例是否存在且未结束
            ProcessInstance processInstance = runtimeService.createProcessInstanceQuery()
                    .processInstanceId(procInsId)
                    .singleResult();

            if (processInstance == null) {
                log.warn("流程实例不存在或已结束，procInsId: {}", procInsId);
                return Collections.emptyList();
            }

            // 查询当前所有活动的任务（按创建时间排序）
            List<Task> activeTasks = taskService.createTaskQuery()
                    .processInstanceId(procInsId)
                    .active()
                    .orderByTaskCreateTime()
                    .asc() // 按创建时间升序，保持任务顺序
                    .list();

            if (CollUtil.isEmpty(activeTasks)) {
                log.warn("流程实例没有活动的任务，procInsId: {}", procInsId);
                return Collections.emptyList();
            }

            List<WfCurrentTaskInfo> taskInfoList = new ArrayList<>();

            // 处理所有活动任务
            for (Task task : activeTasks) {
                // 构建完整任务信息对象
                WfCurrentTaskInfo taskInfo = buildCurrentTaskInfo(task, procInsId);

                // 查询并设置候选用户和审批组信息
                enrichCandidateInfo(taskInfo, task);

                taskInfoList.add(taskInfo);

                log.info("找到活动任务信息，任务ID: {}, 任务名称: {}, 处理人: {} ({}), 候选用户: {}, 候选组: {}",
                        taskInfo.getTaskId(),
                        taskInfo.getTaskName(),
                        taskInfo.getAssigneeId(),
                        taskInfo.getAssigneeName(),
                        taskInfo.getCandidateUserIds() != null ? taskInfo.getCandidateUserIds().size() : 0,
                        taskInfo.getCandidateGroupIds() != null ? taskInfo.getCandidateGroupIds().size() : 0);
            }

            log.info("共找到 {} 个活动任务，procInsId: {}", taskInfoList.size(), procInsId);
            return taskInfoList;

        } catch (ServiceException e) {
            log.error("查询当前任务业务异常，procInsId: {}", procInsId, e);
            throw e;
        } catch (Exception e) {
            log.error("查询当前任务系统异常，procInsId: {}", procInsId, e);
            throw new ServiceException("查询当前任务失败: " + e.getMessage());
        }
    }
    /**
     *
     * 构建当前任务信息对象
     * @param task 任务对象
     * @param procInsId 流程实例ID
     * @return 当前任务信息对象
     *
     */
    private WfCurrentTaskInfo buildCurrentTaskInfo(Task task, String procInsId) {
        WfCurrentTaskInfo taskInfo = new WfCurrentTaskInfo();

        // 设置基本信息
        taskInfo.setTaskId(task.getId());
        taskInfo.setTaskName(task.getName());
        taskInfo.setTaskDefKey(task.getTaskDefinitionKey());
        taskInfo.setAssigneeId(task.getAssignee());
        taskInfo.setProcInsId(procInsId);
        taskInfo.setCreateTime(task.getCreateTime());

        // 根据处理人ID获取处理人名称
        if (StringUtils.isNotBlank(task.getAssignee())) {
            try {
                SysUser assignee = sysUserMapper.selectUserById(task.getAssignee());
                if (assignee != null) {
                    taskInfo.setAssigneeName(assignee.getNickName());
                } else {
                    taskInfo.setAssigneeName("未知用户");
                }
            } catch (Exception e) {
                log.warn("获取处理人名称失败，用户ID: {}", task.getAssignee(), e);
                taskInfo.setAssigneeName("查询失败");
            }
        }

        // 设置任务描述
        taskInfo.setDescription(String.format("当前任务: %s (处理人: %s)",
                task.getName(),
                StringUtils.isNotBlank(taskInfo.getAssigneeName()) ? taskInfo.getAssigneeName() : "未分配"));

        return taskInfo;
    }

    /**
     * 丰富候选用户和审批组信息
     * @param taskInfo 任务信息对象
     * @param task 任务对象
     */
    private void enrichCandidateInfo(WfCurrentTaskInfo taskInfo, Task task) {
        try {
            // 查询候选用户信息
            List<String> candidateUserIds = taskService.getIdentityLinksForTask(task.getId()).stream()
                    .filter(identityLink -> identityLink.getUserId() != null)
                    .map(identityLink -> identityLink.getUserId())
                    .distinct()
                    .collect(Collectors.toList());

            // 查询候选用户组信息
            List<String> candidateGroupIds = taskService.getIdentityLinksForTask(task.getId()).stream()
                    .filter(identityLink -> identityLink.getGroupId() != null)
                    .map(identityLink -> identityLink.getGroupId())
                    .distinct()
                    .collect(Collectors.toList());

            // 设置候选用户信息
            if (CollUtil.isNotEmpty(candidateUserIds)) {
                // 设置List类型用户ID列表
                taskInfo.setCandidateUserIds(candidateUserIds);
                // 设置String类型用户ID列表（兼容）
                taskInfo.setCandidateUserIdsStr(String.join(",", candidateUserIds));

                // 查询候选用户姓名
                List<String> candidateUserNames = new ArrayList<>();
                for (String userId : candidateUserIds) {
                    try {
                        SysUser user = sysUserMapper.selectUserById(userId);
                        if (user != null) {
                            candidateUserNames.add(user.getNickName());
                        } else {
                            candidateUserNames.add("未知用户(" + userId + ")");
                        }
                    } catch (Exception e) {
                        log.warn("查询候选用户名称失败，用户ID: {}", userId, e);
                        candidateUserNames.add("查询失败(" + userId + ")");
                    }
                }
                // 设置List类型用户名称列表
                taskInfo.setCandidateUserNames(candidateUserNames);
                // 设置String类型用户名称列表（兼容）
                taskInfo.setCandidateUserNamesStr(String.join(",", candidateUserNames));
            }

            // 设置候选用户组信息
            if (CollUtil.isNotEmpty(candidateGroupIds)) {
                // 设置List类型组ID列表
                taskInfo.setCandidateGroupIds(candidateGroupIds);
                // 设置String类型组ID列表（兼容）
                taskInfo.setCandidateGroupIdsStr(String.join(",", candidateGroupIds));
                // 设置用户组名称（暂用ID代替）
                taskInfo.setCandidateGroupNames(String.join(",", candidateGroupIds));
            }

            // 统一候选用户ID列表（候选用户 + 角色对应的用户）
            Set<String> unifiedUserIds = new HashSet<>();
            List<String> unifiedUserNames = new ArrayList<>();

            // 添加候选用户
            if (CollUtil.isNotEmpty(candidateUserIds)) {
                unifiedUserIds.addAll(candidateUserIds);
            }

            // 添加角色对应的用户
            if (CollUtil.isNotEmpty(candidateGroupIds)) {
                for (String roleId : candidateGroupIds) {
                    try {
                        // 根据角色ID查询对应的用户ID列表
                        List<String> userIdsByRole = sysUserRoleMapper.selectUserRoleByRoleId(roleId.replace(TaskConstants.ROLE_GROUP_PREFIX, ""));
                        if (CollUtil.isNotEmpty(userIdsByRole)) {
                            unifiedUserIds.addAll(userIdsByRole);
                        }
                    } catch (Exception e) {
                        log.warn("根据角色ID查询用户失败，角色ID: {}", roleId, e);
                    }
                }
            }

            // 设置统一的候选用户ID列表
            if (CollUtil.isNotEmpty(unifiedUserIds)) {
                List<String> unifiedUserList = new ArrayList<>(unifiedUserIds);
                taskInfo.setUnifiedCandidateUserIds(unifiedUserList);
                taskInfo.setUnifiedCandidateUserIdsStr(String.join(",", unifiedUserList));

                // 查询统一候选用户的名称
//                for (String userId : unifiedUserList) {
//                    try {
//                        SysUser user = sysUserMapper.selectUserById(userId);
//                        if (user != null) {
//                            unifiedUserNames.add(user.getNickName());
//                        } else {
//                            unifiedUserNames.add("未知用户(" + userId + ")");
//                        }
//                    } catch (Exception e) {
//                        log.warn("查询统一候选用户名称失败，用户ID: {}", userId, e);
//                        unifiedUserNames.add("查询失败(" + userId + ")");
//                    }
//                }
              //  taskInfo.setUnifiedCandidateUserNamesStr(String.join(",", unifiedUserNames));
            }

            log.debug("候选信息填充完成，候选用户数量: {}, 候选组数量: {}, 统一候选用户数量: {}",
                    candidateUserIds.size(), candidateGroupIds.size(), unifiedUserIds.size());

        } catch (Exception e) {
            log.warn("填充候选信息失败，任务ID: {}", task.getId(), e);
            // 失败时设置空值，不影响主要功能
            taskInfo.setCandidateUserIds(Collections.emptyList());
            taskInfo.setCandidateUserIdsStr("");
            taskInfo.setCandidateUserNames(Collections.emptyList());
            taskInfo.setCandidateUserNamesStr("");
            taskInfo.setCandidateGroupIds(Collections.emptyList());
            taskInfo.setCandidateGroupIdsStr("");
            taskInfo.setCandidateGroupNames("");
            taskInfo.setUnifiedCandidateUserIds(Collections.emptyList());
            taskInfo.setUnifiedCandidateUserIdsStr("");
            taskInfo.setUnifiedCandidateUserNamesStr("");
        }
    }

    /**
     * 根据角色ID获取用户ID列表
     *
     * @param roleId 角色ID
     * @return 用户ID列表
     */
    private List<String> getUsersByRoleId(String roleId) {
        List<String> userIds = new ArrayList<>();
        try {

            // 方案：通过用户服务查询有该角色的用户
            List<SysUser> users = sysUserMapper.selectUserList(new SysUser());

            for (SysUser user : users) {
                if (user.getRoles() != null) {
                    for (SysRole role : user.getRoles()) {
                        if (roleId.equals(String.valueOf(role.getRoleId()))) {
                            userIds.add(user.getUserId());
                            break;
                        }
                    }
                }
            }

            log.debug("根据角色ID: {} 查询到{}个用户", roleId, userIds.size());

        } catch (Exception e) {
            log.warn("通过角色ID查询用户失败，角色ID: {}", roleId, e);
        }
        return userIds;
    }
}
