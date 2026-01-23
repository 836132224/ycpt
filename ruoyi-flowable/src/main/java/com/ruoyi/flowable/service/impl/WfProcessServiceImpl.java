package com.ruoyi.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.BetweenFormatter;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.flowable.common.constant.ProcessConstants;
import com.ruoyi.flowable.common.constant.TaskConstants;
import com.ruoyi.flowable.common.enums.ProcessStatus;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfProcNodeVo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.mapper.WfCopyMapper;
import com.ruoyi.flowable.service.IWfProcessService;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.ProcessUtils;
import com.ruoyi.flowable.utils.TaskUtils;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysRoleService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.constants.BpmnXMLConstants;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.engine.task.Comment;
import org.flowable.identitylink.api.history.HistoricIdentityLink;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.flowable.variable.api.history.HistoricVariableInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 *
 */
@RequiredArgsConstructor
@Service
@Slf4j
public class WfProcessServiceImpl extends FlowServiceFactory implements IWfProcessService {

    private final IWfTaskService wfTaskService;
    private final ISysUserService userService;
    private final ISysDeptService deptService;
    private final WfCopyMapper wfCopyMapper;
    private final ISysRoleService roleService;
    /**
     * 流程定义列表
     *
     * @return 流程定义分页列表数据
     */
    @Override
    public List<WfDefinitionVo> selectPageStartProcessList(ProcessQuery processQuery) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum() - 1;
        Integer pageSize = pageDomain.getPageSize();

        // 流程定义列表数据查询
        ProcessDefinitionQuery processDefinitionQuery = repositoryService.createProcessDefinitionQuery()
            .latestVersion()
            .active()
            .orderByProcessDefinitionKey()
            .asc();
        // 构建搜索条件

        ProcessUtils.buildProcessSearch(processDefinitionQuery, processQuery);
        List<ProcessDefinition> definitionList = processDefinitionQuery.listPage(pageNum, pageSize);
        List<WfDefinitionVo> definitionVoList = new ArrayList<>();
        for (ProcessDefinition processDefinition : definitionList) {
            String deploymentId = processDefinition.getDeploymentId();
            Deployment deployment = repositoryService.createDeploymentQuery().deploymentId(deploymentId).singleResult();
            WfDefinitionVo vo = new WfDefinitionVo();
            vo.setDefinitionId(processDefinition.getId());
            vo.setProcessKey(processDefinition.getKey());
            vo.setProcessName(processDefinition.getName());
            vo.setVersion(processDefinition.getVersion());
            vo.setDeploymentId(processDefinition.getDeploymentId());
            vo.setSuspended(processDefinition.isSuspended());
            // 流程定义时间
            vo.setCategory(deployment.getCategory());
            vo.setDeploymentTime(deployment.getDeploymentTime());
            definitionVoList.add(vo);
        }

        return definitionVoList;
    }

    /**
     * 查询个人发起的流程列表
     * 查询当前用户发起的流程实例列表，包含流程状态、耗时等信息
     *
     * @param processQuery 流程查询条件，包含分页和筛选参数
     * @return 个人发起的流程列表，包含流程基本信息和状态
     */
    @Override
    public List<WfTaskVo> selectPageOwnProcessList(ProcessQuery processQuery) {
        log.info("查询个人发起的流程列表，用户ID: {}, 查询条件: {}", TaskUtils.getUserId(), processQuery);

        try {
            // 1. 构建分页参数
            PageDomain pageDomain = TableSupport.buildPageRequest();
            Integer pageNum = pageDomain.getPageNum() - 1;
            Integer pageSize = pageDomain.getPageSize();

            // 2. 查询用户发起的流程实例
            List<HistoricProcessInstance> historicProcessInstances = queryUserProcessInstances(processQuery, pageNum, pageSize);

            // 3. 转换为业务对象列表
            List<WfTaskVo> taskVoList = convertToWfTaskVoList(historicProcessInstances);

            log.info("成功查询到{}条个人发起的流程记录", taskVoList.size());
            return taskVoList;

        } catch (Exception e) {
            log.error("查询个人发起的流程列表失败，用户ID: {}", TaskUtils.getUserId(), e);
            throw new ServiceException("查询个人发起的流程列表失败: " + e.getMessage());
        }
    }

    /**
     * 查询用户相关的综合流程列表
     * 包含：我发起的、抄送我的、加签给我的、转交给我以及我有权限的所有流程数据
     *
     * @param processQuery 流程查询条件，包含分页和筛选参数
     * @return 用户相关的综合流程列表，按类型分类
     */
    @Override
    public List<WfTaskVo> selectPageUserRelatedProcessList(ProcessQuery processQuery) {
        log.info("查询用户相关的综合流程列表，用户ID: {}, 查询条件: {}", TaskUtils.getUserId(), processQuery);

        try {
            List<WfTaskVo> allProcessList = new ArrayList<>();

            // 1. 查询我发起的流程
            List<WfTaskVo> ownProcessList = getOwnProcesses(processQuery);
            log.info("查询到我发起的流程数量: {}", ownProcessList.size());

            // 2. 查询抄送我的流程
//            List<WfTaskVo> copyProcessList = getCopyProcesses(processQuery);
//            log.info("查询到抄送我的流程数量: {}", copyProcessList.size());

            // 3. 查询待办流程（包含加签和转交）
            List<WfTaskVo> todoProcessList = getTodoProcesses(processQuery);
            log.info("查询到待办流程数量: {}", todoProcessList.size());

            // 4. 合并所有流程列表
            allProcessList.addAll(ownProcessList);
            //allProcessList.addAll(copyProcessList);
            allProcessList.addAll(todoProcessList);

            // 5. 按创建时间降序排序
            allProcessList.sort((a, b) -> {
                Date dateA = a.getCreateTime() != null ? a.getCreateTime() : new Date(0);
                Date dateB = b.getCreateTime() != null ? b.getCreateTime() : new Date(0);
                return dateB.compareTo(dateA);
            });
            log.info("综合查询完成，总计流程数量: {}", allProcessList.size());
            return allProcessList;

        } catch (Exception e) {
            log.error("查询用户相关的综合流程列表失败，用户ID: {}", TaskUtils.getUserId(), e);
            throw new ServiceException("查询用户相关的综合流程列表失败: " + e.getMessage());
        }
    }

    /**
     * 查询我发起的流程
     */
    private List<WfTaskVo> getOwnProcesses(ProcessQuery processQuery) {
        List<WfTaskVo> ownProcessList = selectPageOwnProcessList(processQuery);
        // 标记流程类型
        ownProcessList.forEach(task -> task.setFlowType("OWN"));
        return ownProcessList;
    }

    /**
     * 查询抄送我的流程
     */
    private List<WfTaskVo> getCopyProcesses(ProcessQuery processQuery) {
        List<WfTaskVo> copyProcessList = new ArrayList<>();
        String currentUserId = TaskUtils.getUserId();

        try {
            // 查询抄送记录
            List<com.ruoyi.flowable.domain.WfCopy> copyRecords = wfCopyMapper.selectCopyProcessListByUserId(currentUserId);

            for (com.ruoyi.flowable.domain.WfCopy copyRecord : copyRecords) {
                WfTaskVo taskVo = convertCopyRecordToWfTaskVo(copyRecord);
                if (taskVo != null) {
                    copyProcessList.add(taskVo);
                }
            }

            // 标记流程类型
            copyProcessList.forEach(task -> task.setFlowType("COPY"));

        } catch (Exception e) {
            log.error("查询抄送流程失败，用户ID: {}", currentUserId, e);
        }

        return copyProcessList;
    }

    /**
     * 将抄送记录转换为任务视图对象
     */
    private WfTaskVo convertCopyRecordToWfTaskVo(com.ruoyi.flowable.domain.WfCopy copyRecord) {
        try {
            WfTaskVo taskVo = new WfTaskVo();

            // 设置基本信息
            taskVo.setFlowType("COPY");
            taskVo.setProcInsId(copyRecord.getInstanceId());
            taskVo.setProcDefId(copyRecord.getProcessId());
            taskVo.setProcDefName(copyRecord.getProcessName());
            taskVo.setDeployId(copyRecord.getDeploymentId());
            taskVo.setTaskName(copyRecord.getTitle());
            taskVo.setCreateTime(copyRecord.getCreateTime());

            // 尝试查询流程实例详细信息
            HistoricProcessInstance processInstance = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(copyRecord.getInstanceId())
                    .singleResult();

            if (processInstance != null) {
                taskVo.setStartUserId(processInstance.getStartUserId());
                taskVo.setCreateTime(processInstance.getStartTime());
                taskVo.setFinishTime(processInstance.getEndTime());

                // 计算耗时
                if (processInstance.getEndTime() != null) {
                    taskVo.setDuration(DateUtils.timeDistance(processInstance.getEndTime(), processInstance.getStartTime()));
                } else {
                    taskVo.setDuration(DateUtils.timeDistance(DateUtils.getNowDate(), processInstance.getStartTime()));
                }

                // 设置流程状态
                HistoricVariableInstance statusVariable = historyService.createHistoricVariableInstanceQuery()
                        .processInstanceId(copyRecord.getInstanceId())
                        .variableName(ProcessConstants.PROCESS_STATUS_KEY)
                        .singleResult();

                if (statusVariable != null) {
                    taskVo.setProcessStatus(Convert.toStr(statusVariable.getValue()));
                } else {
                    taskVo.setProcessStatus(processInstance.getEndTime() != null ?
                            ProcessStatus.COMPLETED.getStatus() : ProcessStatus.RUNNING.getStatus());
                }
            }

            return taskVo;

        } catch (Exception e) {
            log.error("转换抄送记录失败，流程实例ID: {}", copyRecord.getInstanceId(), e);
            return null;
        }
    }

    /**
     * 查询待办流程（包含加签和转交）
     */
    private List<WfTaskVo> getTodoProcesses(ProcessQuery processQuery) {
        List<WfTaskVo> todoProcessList = selectPageTodoProcessList(processQuery);

        // 标记流程类型为待办（包含加签和转交的任务都会在待办列表中，通过assignee可以区分）
        todoProcessList.forEach(task -> {
            if (task.getAssigneeId() != null && task.getAssigneeId().equals(TaskUtils.getUserId())) {
                task.setFlowType("TODO");
            } else {
                task.setFlowType("TODO");
            }
        });

        return todoProcessList;
    }



    /**
     * 查询用户发起的流程实例列表
     *
     * @param processQuery 查询条件
     * @param pageNum 页码（从0开始）
     * @param pageSize 每页大小
     * @return 历史流程实例列表
     */
    private List<HistoricProcessInstance> queryUserProcessInstances(ProcessQuery processQuery, int pageNum, int pageSize) {
        String userId = TaskUtils.getUserId();

        // 构建历史流程实例查询
        HistoricProcessInstanceQuery historicProcessInstanceQuery = historyService.createHistoricProcessInstanceQuery()
                .startedBy(userId)
                .orderByProcessInstanceStartTime()
                .desc();

        // 应用查询条件
        ProcessUtils.buildProcessSearch(historicProcessInstanceQuery, processQuery);

        // 应用数据权限过滤
        applyDataScopeToHistoricQuery(historicProcessInstanceQuery, userId);

        log.debug("查询条件已应用，用户ID: {}", userId);

        // 执行分页查询
        List<HistoricProcessInstance> historicProcessInstances = historicProcessInstanceQuery
                .listPage(pageNum, pageSize);

        log.debug("查询到{}条流程实例记录", historicProcessInstances.size());
        return historicProcessInstances;
    }

    /**
     * 将历史流程实例列表转换为业务对象列表
     *
     * @param historicProcessInstances 历史流程实例列表
     * @return 流程任务视图对象列表
     */
    private List<WfTaskVo> convertToWfTaskVoList(List<HistoricProcessInstance> historicProcessInstances) {
        List<WfTaskVo> taskVoList = new ArrayList<>(historicProcessInstances.size());

        for (HistoricProcessInstance hisIns : historicProcessInstances) {
            WfTaskVo taskVo = convertHistoricProcessInstanceToWfTaskVo(hisIns);
            taskVoList.add(taskVo);
        }

        return taskVoList;
    }

    /**
     * 将单个历史流程实例转换为流程任务视图对象
     *
     * @param hisIns 历史流程实例
     * @return 流程任务视图对象
     */
    private WfTaskVo convertHistoricProcessInstanceToWfTaskVo(HistoricProcessInstance hisIns) {
        WfTaskVo taskVo = new WfTaskVo();

        // 设置流程状态信息
        setProcessStatus(taskVo, hisIns);

        // 设置基础时间信息
        setBasicTimeInfo(taskVo, hisIns);

        // 设置流程部署信息
        setDeploymentInfo(taskVo, hisIns);

        // 设置当前任务信息
        setCurrentTaskInfo(taskVo, hisIns);

        log.debug("流程实例转换完成，流程ID: {}, 流程定义: {}", hisIns.getId(), hisIns.getProcessDefinitionName());
        return taskVo;
    }

    /**
     * 设置流程状态信息
     *
     * @param taskVo 任务视图对象
     * @param hisIns 历史流程实例
     */
    private void setProcessStatus(WfTaskVo taskVo, HistoricProcessInstance hisIns) {
        // 从流程变量中获取流程状态
        HistoricVariableInstance processStatusVariable = historyService.createHistoricVariableInstanceQuery()
                .processInstanceId(hisIns.getId())
                .variableName(ProcessConstants.PROCESS_STATUS_KEY)
                .singleResult();

        String processStatus = null;
        if (ObjectUtil.isNotNull(processStatusVariable)) {
            processStatus = Convert.toStr(processStatusVariable.getValue());
        }

        // 兼容旧流程：如果没有设置流程状态变量，根据结束时间判断状态
        if (processStatus == null) {
            processStatus = ObjectUtil.isNull(hisIns.getEndTime()) ?
                    ProcessStatus.RUNNING.getStatus() : ProcessStatus.COMPLETED.getStatus();
        }

        taskVo.setProcessStatus(processStatus);
        log.debug("设置流程状态: {}，流程ID: {}", processStatus, hisIns.getId());
    }

    /**
     * 设置基础时间信息
     *
     * @param taskVo 任务视图对象
     * @param hisIns 历史流程实例
     */
    private void setBasicTimeInfo(WfTaskVo taskVo, HistoricProcessInstance hisIns) {
        taskVo.setProcInsId(hisIns.getId());
        taskVo.setCreateTime(hisIns.getStartTime());
        taskVo.setFinishTime(hisIns.getEndTime());

        // 计算流程耗时
        if (Objects.nonNull(hisIns.getEndTime())) {
            taskVo.setDuration(DateUtils.timeDistance(hisIns.getEndTime(), hisIns.getStartTime()));
        } else {
            taskVo.setDuration(DateUtils.timeDistance(DateUtils.getNowDate(), hisIns.getStartTime()));
        }

        log.debug("流程耗时计算完成: {}，流程ID: {}", taskVo.getDuration(), hisIns.getId());
    }

    /**
     * 设置流程部署信息
     *
     * @param taskVo 任务视图对象
     * @param hisIns 历史流程实例
     */
    private void setDeploymentInfo(WfTaskVo taskVo, HistoricProcessInstance hisIns) {
        // 查询部署信息
        Deployment deployment = repositoryService.createDeploymentQuery()
                .deploymentId(hisIns.getDeploymentId())
                .singleResult();

        if (deployment != null) {
            taskVo.setDeployId(hisIns.getDeploymentId());
            taskVo.setProcDefId(hisIns.getProcessDefinitionId());
            taskVo.setProcDefName(hisIns.getProcessDefinitionName());
            taskVo.setProcDefVersion(hisIns.getProcessDefinitionVersion());
            taskVo.setCategory(deployment.getCategory());

            log.debug("部署信息设置完成，部署ID: {}, 分类: {}", hisIns.getDeploymentId(), deployment.getCategory());
        } else {
            log.warn("未找到流程部署信息，部署ID: {}", hisIns.getDeploymentId());
        }
    }

    /**
     * 设置当前任务信息
     *
     * @param taskVo 任务视图对象
     * @param hisIns 历史流程实例
     */
    private void setCurrentTaskInfo(WfTaskVo taskVo, HistoricProcessInstance hisIns) {
        // 查询流程实例的当前活动任务
        List<Task> taskList = taskService.createTaskQuery()
                .processInstanceId(hisIns.getId())
                .includeIdentityLinks()
                .list();

        if (CollUtil.isNotEmpty(taskList)) {
            // 合并所有任务名称，用逗号分隔
            String taskNames = taskList.stream()
                    .map(Task::getName)
                    .filter(StringUtils::isNotEmpty)
                    .collect(Collectors.joining(","));
            taskVo.setTaskName(taskNames);
            log.debug("设置当前任务名称: {}，流程ID: {}", taskNames, hisIns.getId());
        } else {
            log.debug("流程实例暂无活动任务，流程ID: {}", hisIns.getId());
        }
    }


    /**
     * 查询待办任务列表
     * @param processQuery
     * @return
     */
    @Override
    public List<WfTaskVo> selectPageTodoProcessList(ProcessQuery processQuery) {
        PageDomain pageDomain = TableSupport.buildPageRequest();
        Integer pageNum = pageDomain.getPageNum() - 1;
        Integer pageSize = pageDomain.getPageSize();

        // 构建任务查询条件
        TaskQuery taskQuery = buildTaskQuery(processQuery);
        // 分页查询任务列表
        List<Task> taskList = taskQuery.listPage(pageNum, pageSize);
        // 转换为实体列表
        return convertTaskListToWfTaskVoList(taskList);
    }


    /**
     * 根据流程定义ID启动流程实例
     *
     * @param procDefId 流程定义ID，用于标识特定的流程定义
     * @param variables 流程变量，用于在流程启动时传递参数
     * @return 流程实例ID
     * @throws ServiceException 当流程启动失败时抛出异常
     */
    @Transactional(rollbackFor = Exception.class)
    public String startProcessByDefId(String procDefId, Map<String, Object> variables) {
        try {
            // 根据流程定义ID查询流程定义信息
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionId(procDefId).singleResult();

            String processInstanceId = startProcess(processDefinition, variables);
            return processInstanceId;

        } catch (Exception e) {
            log.error("启动流程实例失败: {}", procDefId, e);
            throw new ServiceException("流程启动错误: " + e.getMessage());
        }
    }




    /**
     * 启动流程实例的内部方法
     * 
     * @param procDef 流程定义对象，包含流程的定义信息
     * @param variables 启动流程时需要传递的变量集合
     * @return 流程实例ID
     * @throws ServiceException 当流程已被挂起时抛出异常
     */
    private String startProcess(ProcessDefinition procDef, Map<String, Object> variables) {
        // 检查流程定义是否存在且未被挂起
        if (ObjectUtil.isNotNull(procDef) && procDef.isSuspended()) {
            throw new ServiceException("流程已被挂起，请先激活流程");
        }
        // 设置流程发起人Id到流程中
        String userIdStr = TaskUtils.getUserId();
        identityService.setAuthenticatedUserId(userIdStr);
        variables.put(BpmnXMLConstants.ATTRIBUTE_EVENT_START_INITIATOR, userIdStr);
        // 设置流程状态为进行中
        variables.put(ProcessConstants.PROCESS_STATUS_KEY, ProcessStatus.RUNNING.getStatus());
        // 发起流程实例
        ProcessInstance processInstance = runtimeService.startProcessInstanceById(procDef.getId(), variables);
        // 第一个用户任务为发起人，则自动完成任务
        wfTaskService.startFirstTask(processInstance, variables);

        return processInstance.getProcessInstanceId();
    }


    /**
     * 构建任务查询条件
     */
    private TaskQuery buildTaskQuery(ProcessQuery processQuery) {
        log.debug("开始构建任务查询，参数: {}", processQuery);

        long startTime = System.currentTimeMillis();
        String userId = TaskUtils.getUserId();

        TaskQuery taskQuery = taskService.createTaskQuery()
                .active()
                .includeProcessVariables()
                .orderByTaskCreateTime().desc();

        // 判断管理员权限和数据权限
        boolean isAdmin = SecurityUtils.isAdmin(userId);

        if (isAdmin) {
            log.debug("管理员模式：查询所有任务");
            // 管理员可以查看所有任务，无需额外过滤
        } else {
            // 普通用户应用标准流程权限
            taskQuery.taskCandidateOrAssigned(userId)
                    .taskCandidateGroupIn(TaskUtils.getCandidateGroup());
            log.debug("应用标准流程权限：用户ID={}, 候选组数量={}", userId,
                     TaskUtils.getCandidateGroup() != null ? TaskUtils.getCandidateGroup().size() : 0);

            // 应用数据权限过滤
            //applyDataScopeFilter(taskQuery, userId);
            log.debug("已应用数据权限过滤");
        }

        // ProcessUtils.buildProcessSearch方法负责将ProcessQuery中的查询条件应用到TaskQuery中
        ProcessUtils.buildProcessSearch(taskQuery, processQuery);

        // 执行count操作触发SQL生成并记录相关信息
        long count = taskQuery.count();
        long endTime = System.currentTimeMillis();

        log.debug("任务查询完成，预计结果数: {}, 构建耗时: {}ms", count, endTime - startTime);
        log.debug("查询条件详情 - 用户ID: {}, 管理员: {}, 候选组数量: {}, 流程标识: {}, 流程名称: {}",
                 userId,
                 isAdmin,
                 TaskUtils.getCandidateGroup() != null ? TaskUtils.getCandidateGroup().size() : 0,
                 processQuery.getProcessKey(),
                 processQuery.getProcessName());

        return taskQuery;
    }

    /**
     * 将任务列表转换为WfTaskVo列表
     */
    private List<WfTaskVo> convertTaskListToWfTaskVoList(List<Task> taskList) {
        List<WfTaskVo> flowList = new ArrayList<>(taskList.size());
        for (Task task : taskList) {
            //将单个任务转换为WfTaskVo
            WfTaskVo flowTask = convertTaskToWfTaskVo(task);
            flowList.add(flowTask);
        }
        return flowList;
    }

    /**
     * 将单个任务转换为WfTaskVo
     */
    private WfTaskVo convertTaskToWfTaskVo(Task task) {
        WfTaskVo flowTask = new WfTaskVo();
        // 设置任务基本信息
        setTaskBasicInfo(flowTask, task);
        // 设置流程定义信息
        setProcessDefinitionInfo(flowTask, task);
        // 设置流程发起人信息
        setProcessInitiatorInfo(flowTask, task);
        // 设置流程变量
        flowTask.setProcVars(task.getProcessVariables());

        return flowTask;
    }

    /**
     * 设置任务基本信息
     */
    private void setTaskBasicInfo(WfTaskVo flowTask, Task task) {
        flowTask.setTaskId(task.getId());
        flowTask.setTaskDefKey(task.getTaskDefinitionKey());
        flowTask.setCreateTime(task.getCreateTime());
        flowTask.setProcDefId(task.getProcessDefinitionId());
        flowTask.setTaskName(task.getName());
        flowTask.setProcInsId(task.getProcessInstanceId());
    }

    /**
     * 设置流程定义信息
     */
    private void setProcessDefinitionInfo(WfTaskVo flowTask, Task task) {
        ProcessDefinition pd = repositoryService.createProcessDefinitionQuery()
                .processDefinitionId(task.getProcessDefinitionId())
                .singleResult();

        if (pd != null) {
            flowTask.setDeployId(pd.getDeploymentId());
            flowTask.setProcDefName(pd.getName());
            flowTask.setProcDefVersion(pd.getVersion());
        }
    }

    /**
     * 设置流程发起人信息
     */
    private void setProcessInitiatorInfo(WfTaskVo flowTask, Task task) {
        HistoricProcessInstance historicProcessInstance = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(task.getProcessInstanceId())
                .singleResult();

        if (historicProcessInstance != null) {
            String userId = historicProcessInstance.getStartUserId();
            SysUser sysUser = userService.selectUserById(userId);
            if (sysUser != null) {
                flowTask.setStartUserId(userId);
                flowTask.setStartUserName(sysUser.getNickName());
            }
        }
    }



    /**
     * 应用数据权限过滤到任务查询
     * 根据用户的角色数据权限范围进行过滤
     */
    private void applyDataScopeFilter(TaskQuery taskQuery, String userId) {
        try {
            SysUser user = userService.selectUserById(userId);
            if (user == null || user.getRoles() == null) {
                log.debug("用户信息或角色信息为空，跳过数据权限过滤");
                return;
            }

            // 获取用户最高数据权限
            String dataScope = user.getRoles().stream()
                    .map(role -> role.getDataScope())
                    .filter(scope -> scope != null && !scope.trim().isEmpty())
                    .min(String::compareTo)
                    .orElse("5"); // 默认仅本人权限

            log.debug("用户数据权限: {}", getDataScopeDescription(dataScope));

            // 根据数据权限应用不同的过滤条件
            switch (dataScope) {
                case "1": // 全部数据权限
                    log.debug("用户拥有全部数据权限，无需额外过滤");
                    break;
                case "2": // 自定义数据权限
                    // todo 待优化
                    applyCustomDataScope(taskQuery, user);
                    break;
                case "3": // 本部门数据权限
                    applyDeptDataScope(taskQuery, user);
                    break;
                case "4": // 本部门及以下数据权限
                    applyDeptAndChildDataScope(taskQuery, user);
                    break;
                case "5": // 仅本人数据权限
                    applySelfDataScope(taskQuery, user);
                    break;
                default:
                    log.warn("未知数据权限范围: {}, 应用默认权限", dataScope);
                    applySelfDataScope(taskQuery, user);
                    break;
            }
        } catch (Exception e) {
            log.error("应用数据权限过滤失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 获取数据权限描述
     */
    private String getDataScopeDescription(String dataScope) {
        switch (dataScope) {
            case "1": return "全部数据权限";
            case "2": return "自定义数据权限";
            case "3": return "本部门数据权限";
            case "4": return "本部门及以下数据权限";
            case "5": return "仅本人数据权限";
            default: return "未知权限";
        }
    }

    /**
     * 应用自定义数据权限
     * 根据角色配置的部门权限进行过滤
     */
    private void applyCustomDataScope(TaskQuery taskQuery, SysUser user) {
        log.debug("应用自定义数据权限，用户ID: {}", user.getUserId());

        // 获取用户所有角色的自定义部门权限
        List<String> authorizedDeptIds = new ArrayList<>();
        for (SysRole role : user.getRoles()) {
            if ("2".equals(role.getDataScope())) { // 只处理自定义权限角色
                List<String> roleDeptIds = getRoleDeptIds(role.getRoleId());
                authorizedDeptIds.addAll(roleDeptIds);
                log.debug("角色ID: {} 有{}个自定义权限部门", role.getRoleId(), roleDeptIds.size());
            }
        }

        if (authorizedDeptIds.isEmpty()) {
            log.warn("用户没有配置自定义权限部门，默认仅查看本部门");
            taskQuery.processVariableValueEquals("deptId", user.getDeptId());
            return;
        }

        // 添加OR条件查询所有授权部门的流程
        taskQuery.or()
                .processVariableValueEquals("deptId", user.getDeptId()); // 包含本部门

        for (String deptId : authorizedDeptIds) {
            taskQuery.processVariableValueEquals("deptId", deptId);
        }

        taskQuery.endOr();
        log.debug("已添加{}个自定义权限部门的过滤条件", authorizedDeptIds.size());
    }

    /**
     * 获取角色配置的部门ID列表
     */
    private List<String> getRoleDeptIds(Long roleId) {
        // 查询角色部门关联，直接返回部门ID列表
        List<String> deptIds = deptService.selectDeptListByRoleId(roleId);
        if (deptIds == null) {
            deptIds = new ArrayList<>();
        }
        log.debug("角色ID: {} 配置了{}个部门权限", roleId, deptIds.size());
        return deptIds;
    }

    /**
     * 应用本部门数据权限
     */
    private void applyDeptDataScope(TaskQuery taskQuery, SysUser user) {
        log.debug("应用本部门数据权限，部门ID: {}", user.getDeptId());
        taskQuery.processVariableValueEquals("deptId", user.getDeptId());
    }

    /**
     * 应用本部门及以下数据权限
     */
    private void applyDeptAndChildDataScope(TaskQuery taskQuery, SysUser user) {
        log.debug("应用本部门及以下数据权限，部门ID: {}", user.getDeptId());

        // 获取本部门及所有子部门ID
        List<String> deptIds = getDeptAndChildIds(user.getDeptId());

        if (deptIds.isEmpty()) {
            log.warn("未找到部门ID: {} 的子部门，仅按本部门过滤", user.getDeptId());
            taskQuery.processVariableValueEquals("deptId", user.getDeptId());
        } else {
            // 使用OR条件查询本部门及子部门的流程
            taskQuery.or()
                    .processVariableValueEquals("deptId", user.getDeptId());

            for (String deptId : deptIds) {
                taskQuery.processVariableValueEquals("deptId", deptId);
            }

            taskQuery.endOr();
            log.debug("已添加部门及{}个子部门的过滤条件", deptIds.size());
        }
    }

    /**
     * 获取部门及其所有子部门ID列表
     */
    private List<String> getDeptAndChildIds(String deptId) {
        List<String> deptIds = new ArrayList<>();
        deptIds.add(deptId); // 包含本部门

        // 查询本部门信息
        SysDept dept = deptService.selectDeptById(deptId);
        if (dept == null) {
            log.warn("部门ID: {} 不存在", deptId);
            return deptIds;
        }

        // 查询所有子部门(递归查询)
        List<SysDept> childDepts = deptService.selectDeptList(new SysDept());
        childDepts.stream()
                .filter(d -> d.getParentId().equals(deptId))
                .map(SysDept::getDeptId)
                .forEach(deptIds::add);

        log.debug("找到部门ID: {} 及{}个子部门", deptId, deptIds.size()-1);
        return deptIds;
    }

    /**
     * 应用仅本人数据权限
     */
    private void applySelfDataScope(TaskQuery taskQuery, SysUser user) {
        log.debug("应用仅本人数据权限，用户ID: {}", user.getUserId());
        // 标准流程权限已经处理了本人权限，这里不需要额外过滤
    }

    /**
     * 将数据权限应用到历史流程实例查询
     * @param query 历史流程实例查询对象
     * @param userId 用户ID
     */
    private void applyDataScopeToHistoricQuery(HistoricProcessInstanceQuery query, String userId) {
        try {
            SysUser user = userService.selectUserById(userId);
            if (user == null || user.getRoles() == null) {
                log.debug("用户信息或角色信息为空，跳过数据权限过滤");
                return;
            }

            // 获取用户最高数据权限
            String dataScope = user.getRoles().stream()
                    .map(role -> role.getDataScope())
                    .filter(scope -> scope != null && !scope.trim().isEmpty())
                    .min(String::compareTo)
                    .orElse("5"); // 默认仅本人权限

            log.debug("应用历史流程数据权限: {}", getDataScopeDescription(dataScope));

            // 根据数据权限应用不同的过滤条件
            switch (dataScope) {
                case "1": // 全部数据权限
                    log.debug("用户拥有全部数据权限，无需额外过滤");
                    break;
                case "2": // 自定义数据权限
                    applyCustomDataScopeToHistoric(query, user);
                    break;
                case "3": // 本部门数据权限
                    query.variableValueEquals("deptId", user.getDeptId());
                    break;
                case "4": // 本部门及以下数据权限
                    applyDeptAndChildDataScopeToHistoric(query, user);
                    break;
                case "5": // 仅本人数据权限
                    // 历史查询已经通过startedBy过滤，无需额外处理
                    break;
                default:
                    log.warn("未知数据权限范围: {}, 应用默认权限", dataScope);
                    break;
            }
        } catch (Exception e) {
            log.error("应用历史流程数据权限失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 应用自定义数据权限到历史流程查询
     */
    private void applyCustomDataScopeToHistoric(HistoricProcessInstanceQuery query, SysUser user) {
        log.debug("应用自定义数据权限到历史流程查询，用户ID: {}", user.getUserId());

        // 获取用户所有角色的自定义部门权限
        List<String> authorizedDeptIds = new ArrayList<>();
        for (SysRole role : user.getRoles()) {
            if ("2".equals(role.getDataScope())) { // 只处理自定义权限角色
                List<String> roleDeptIds = getRoleDeptIds(role.getRoleId());
                authorizedDeptIds.addAll(roleDeptIds);
                log.debug("角色ID: {} 有{}个自定义权限部门", role.getRoleId(), roleDeptIds.size());
            }
        }

        if (authorizedDeptIds.isEmpty()) {
            log.warn("用户没有配置自定义权限部门，默认仅查看本部门");
            query.variableValueEquals("deptId", user.getDeptId());
            return;
        }

        // 添加OR条件查询所有授权部门的流程
        query.or()
            .variableValueEquals("deptId", user.getDeptId()); // 包含本部门

        for (String deptId : authorizedDeptIds) {
            query.variableValueEquals("deptId", deptId);
        }

        query.endOr();
        log.debug("已添加{}个自定义权限部门的过滤条件", authorizedDeptIds.size());
    }

    /**
     * 应用本部门及以下数据权限到历史流程查询
     */
    private void applyDeptAndChildDataScopeToHistoric(HistoricProcessInstanceQuery query, SysUser user) {
        log.debug("应用本部门及以下数据权限到历史流程查询，部门ID: {}", user.getDeptId());

        // 获取本部门及所有子部门ID
        List<String> deptIds = getDeptAndChildIds(user.getDeptId());

        if (deptIds.isEmpty()) {
            log.warn("未找到部门ID: {} 的子部门，仅按本部门过滤", user.getDeptId());
            query.variableValueEquals("deptId", user.getDeptId());
        } else {
            // 使用OR条件查询本部门及子部门的流程
            query.or()
                .variableValueEquals("deptId", user.getDeptId());

            for (String deptId : deptIds) {
                query.variableValueEquals("deptId", deptId);
            }

            query.endOr();
            log.debug("已添加部门及{}个子部门的过滤条件", deptIds.size());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String validateAndStartProcess(String processDefId, Map<String, Object> variables) {
        log.info("开始验证并启动流程，流程定义ID: {}", processDefId);
        log.info("开始验证并启动流程，流程定参数: {}", variables.toString());

        try {
            // 查询流程定义
            ProcessDefinition processDefinition = repositoryService.createProcessDefinitionQuery()
                    .processDefinitionKey(processDefId)
                    .latestVersion()
                    .singleResult();
            if (processDefinition == null) {
                log.warn("流程定义不存在: {}", processDefId);
                throw new ServiceException("流程定义不存在");
            }
            // 检查流程定义是否挂起
            if (processDefinition.isSuspended()) {
                log.warn("流程定义已挂起: {}", processDefId);
                throw new ServiceException("流程定义已挂起");
            }
            log.info("验证通过，开始启动流程: {} - {}", processDefId, processDefinition.getName());

            // 启动流程并获取流程实例ID
            String processInstanceId = startProcessByDefId(processDefinition.getId(), variables);

            log.info("流程启动成功: {}, 流程实例ID: {}", processDefId, processInstanceId);
            return processInstanceId;
        } catch (ServiceException e) {
            log.error("流程启动失败: {}", processDefId, e);
            throw e;
        } catch (Exception e) {
            log.error("验证并启动流程时发生未知错误: {}", processDefId, e);
            throw new ServiceException("流程启动失败: " + e.getMessage());
        }
    }



    /**
     * 查询流程实例的详细节点信息
     *
     * 功能描述：
     * 1. 获取指定流程实例的完整历史信息
     * 2. 可选地验证指定任务的有效性
     * 3. 构建流程节点详情列表
     * 4. 返回包含节点状态、处理人、时间等信息的视图对象列表
     *
     * 核心步骤：
     * - 查询流程实例历史信息（包含流程变量）
     * - 如果提供了任务ID，验证任务是否存在
     * - 调用历史节点列表构建方法生成详情视图
     *
     * 业务场景：
     * - 流程详情页面展示
     * - 审批历史查看
     * - 流程审计和追溯
     *
     * @param procInsId 流程实例ID，必需参数，用于标识要查询的流程实例
     * @param taskId 任务ID，可选参数，用于验证特定任务的有效性
     * @return 流程节点详情视图对象列表，包含每个节点的完整信息
     * @throws ServiceException 当流程实例不存在或任务验证失败时抛出
     * @see #historyProcNodeList(HistoricProcessInstance)
     */
    @Override
    public List<WfProcNodeVo> queryProcessDetail(String procInsId, String taskId) {
        log.info("【流程详情查询】开始处理，流程实例ID: {}, 任务ID: {}", procInsId, taskId);

        try {
            // 1. 参数验证
            if (StringUtils.isBlank(procInsId)) {
                throw new ServiceException("流程实例ID不能为空");
            }

            log.debug("【参数验证通过】开始查询流程实例信息");

            // 2. 查询流程实例历史信息
            HistoricProcessInstance historicProcIns = historyService.createHistoricProcessInstanceQuery()
                    .processInstanceId(procInsId)
                    .includeProcessVariables()  // 包含流程变量，用于后续处理
                    .singleResult();

            if (historicProcIns == null) {
                log.warn("【查询失败】流程实例不存在，ID: {}", procInsId);
                throw new ServiceException("流程实例不存在或已删除");
            }

            log.debug("【流程实例查询成功】流程定义ID: {}, 流程状态: {}",
                     historicProcIns.getProcessDefinitionId(), historicProcIns.getEndTime() != null ? "已完成" : "进行中");

            // 3. 如果提供了任务ID，验证任务有效性
            if (StringUtils.isNotBlank(taskId)) {
                log.debug("【任务验证】开始验证任务有效性，任务ID: {}", taskId);

                HistoricTaskInstance taskIns = historyService.createHistoricTaskInstanceQuery()
                        .taskId(taskId)
                        .includeIdentityLinks()        // 包含身份链接信息
                        .includeProcessVariables()     // 包含流程变量
                        .includeTaskLocalVariables()   // 包含任务局部变量
                        .singleResult();

                if (taskIns == null) {
                    log.warn("【任务验证失败】任务不存在，任务ID: {}", taskId);
                    throw new ServiceException("指定的任务不存在");
                }

                // 验证任务是否属于当前流程实例
                if (!procInsId.equals(taskIns.getProcessInstanceId())) {
                    log.warn("【任务验证失败】任务不属于当前流程实例，任务ID: {}, 流程实例ID: {}",
                            taskId, taskIns.getProcessInstanceId());
                    throw new ServiceException("任务不属于当前流程实例");
                }

                log.debug("【任务验证成功】任务名称: {}, 处理人: {}",
                         taskIns.getName(), taskIns.getAssignee());
            }

            // 4. 构建流程节点详情列表
            log.debug("【开始构建节点详情】调用historyProcNodeList方法");
            List<WfProcNodeVo> detailVo = historyProcNodeList(historicProcIns);
            return detailVo;

        } catch (ServiceException e) {
            log.error("【业务异常】流程详情查询失败，流程实例ID: {}, 原因: {}", procInsId, e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("【系统异常】流程详情查询发生错误，流程实例ID: {}, 异常信息: {}", procInsId, e.getMessage(), e);
            throw new ServiceException("查询流程详情失败: " + e.getMessage());
        }
    }

    private List<WfProcNodeVo> historyProcNodeList(HistoricProcessInstance historicProcIns) {
        String procInsId = historicProcIns.getId();
        List<HistoricActivityInstance> historicActivityInstanceList =  historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(procInsId)
                .activityTypes(CollUtil.newHashSet(BpmnXMLConstants.ELEMENT_EVENT_START, BpmnXMLConstants.ELEMENT_EVENT_END, BpmnXMLConstants.ELEMENT_TASK_USER))
                .orderByHistoricActivityInstanceStartTime().desc()
                .orderByHistoricActivityInstanceEndTime().desc()
                .list();

        List<Comment> commentList = taskService.getProcessInstanceComments(procInsId);
        // 全局评论去重 - 根据评论内容和任务ID进行去重
        commentList = deduplicateCommentsGlobally(commentList);

        List<Comment> result = new ArrayList<>();
        List<WfProcNodeVo> elementVoList = new ArrayList<>();
        for (HistoricActivityInstance activityInstance : historicActivityInstanceList) {
            WfProcNodeVo elementVo = new WfProcNodeVo();
            elementVo.setProcDefId(activityInstance.getProcessDefinitionId());
            elementVo.setActivityId(activityInstance.getActivityId());
            elementVo.setActivityName(activityInstance.getActivityName());
            elementVo.setActivityType(activityInstance.getActivityType());
            elementVo.setCreateTime(activityInstance.getStartTime());
            elementVo.setEndTime(activityInstance.getEndTime());
            if (ObjectUtil.isNotNull(activityInstance.getDurationInMillis())) {
                elementVo.setDuration(DateUtil.formatBetween(activityInstance.getDurationInMillis(), BetweenFormatter.Level.SECOND));
            }

            if (BpmnXMLConstants.ELEMENT_EVENT_START.equals(activityInstance.getActivityType())) {
                if (ObjectUtil.isNotNull(historicProcIns)) {
                    String userId = historicProcIns.getStartUserId();
                    SysUser sysUser = userService.selectUserById(userId);
                    String nickName =sysUser.getNickName();
                    if (nickName != null) {
                        elementVo.setAssigneeId(userId);
                        elementVo.setAssigneeName(nickName);
                    }
                }
            } else if (BpmnXMLConstants.ELEMENT_TASK_USER.equals(activityInstance.getActivityType())) {
                if (StringUtils.isNotBlank(activityInstance.getAssignee())) {
                    String userId = activityInstance.getAssignee();
                    SysUser sysUser = userService.selectUserById(userId);
                    String nickName =sysUser.getNickName();

                    elementVo.setAssigneeId(userId);
                    elementVo.setAssigneeName(nickName);
                }
                // 展示审批人员
                List<HistoricIdentityLink> linksForTask = historyService.getHistoricIdentityLinksForTask(activityInstance.getTaskId());
                StringBuilder stringBuilder = new StringBuilder();
                for (HistoricIdentityLink identityLink : linksForTask) {
                    if ("candidate".equals(identityLink.getType())) {
                        if (StringUtils.isNotBlank(identityLink.getUserId())) {
                            String userId = identityLink.getUserId();
                            SysUser sysUser = userService.selectUserById(userId);
                            String nickName =sysUser.getNickName();

                            stringBuilder.append(nickName).append(",");
                        }
                        if (StringUtils.isNotBlank(identityLink.getGroupId())) {
                            if (identityLink.getGroupId().startsWith(TaskConstants.ROLE_GROUP_PREFIX)) {
                                String roleId = StringUtils.stripStart(identityLink.getGroupId(), TaskConstants.ROLE_GROUP_PREFIX);
                                SysRole role = roleService.selectRoleById(Long.valueOf(roleId));
                                stringBuilder.append(role.getRoleName()).append(",");
                            } else if (identityLink.getGroupId().startsWith(TaskConstants.DEPT_GROUP_PREFIX)) {
                                String deptId = StringUtils.stripStart(identityLink.getGroupId(), TaskConstants.DEPT_GROUP_PREFIX);
                                SysDept dept = deptService.selectDeptById(deptId);
                                stringBuilder.append(dept.getDeptName()).append(",");
                            }
                        }
                    }
                }
                if (StringUtils.isNotBlank(stringBuilder)) {
                    elementVo.setCandidate(stringBuilder.substring(0, stringBuilder.length() - 1));
                }
                // 获取意见评论内容
                if (CollUtil.isNotEmpty(commentList)) {
                    List<Comment> comments = new ArrayList<>();
                    Set<String> processedCommentIds = new HashSet<>(); // 用于跟踪已处理的评论ID
                    for (Comment comment : commentList) {

                        if (comment.getTaskId().equals(activityInstance.getTaskId())) {
                            // 根据评论ID进行去重
                            if (!processedCommentIds.contains(comment.getId())) {
                                comments.add(comment);
                                processedCommentIds.add(comment.getId());
                                if ("3".equals(comment.getType())){
                                    result.add(comment);
                                }
                            }
                        }

                    }
                    elementVo.setCommentList(comments);
                }
            }
            elementVoList.add(elementVo);
        }
        elementVoList.forEach(e->{
            if ("endEvent".equals(e.getActivityType()) && CollectionUtil.isNotEmpty(result)) {
                e.setCommentList(result);
            }
        });
        return elementVoList;
    }



    /**
     * 全局评论去重 - 根据评论内容和任务ID进行去重
     * 解决相同内容评论重复创建的问题
     */
    private List<Comment> deduplicateCommentsGlobally(List<Comment> commentList) {
        if (CollUtil.isEmpty(commentList)) {
            return commentList;
        }

        List<Comment> deduplicatedComments = new ArrayList<>();
        Set<String> processedCommentKeys = new HashSet<>(); // 用于跟踪已处理的评论Key

        for (Comment comment : commentList) {
            // 创建评论的唯一标识：任务ID + 评论内容 + 用户ID + 时间戳
            String commentKey = buildCommentKey(comment);

            if (!processedCommentKeys.contains(commentKey)) {
                deduplicatedComments.add(comment);
                processedCommentKeys.add(commentKey);
            } else {
                log.debug("检测到重复评论，已过滤: 任务ID={}",
                         comment.getTaskId());
            }
        }

        log.info("评论去重完成: 原始数量={}, 去重后数量={}", commentList.size(), deduplicatedComments.size());
        return deduplicatedComments;
    }

    /**
     * 构建评论的唯一标识Key
     */
    private String buildCommentKey(Comment comment) {
        // 使用任务ID、评论内容、用户ID和时间戳（精确到秒）构建唯一Key
        String timeKey = comment.getTime() != null
            ? DateUtil.format(comment.getTime(), "yyyy-MM-dd HH:mm:ss")
            : "";

        // 安全获取评论内容，避免空指针异常
        String messageContent = "";
        try {
            // 根据JSON数据结构
            if (comment.getFullMessage()!= null) {
                messageContent = comment.getFullMessage();
            }
        } catch (Exception e) {
            log.warn("获取评论内容失败，使用空字符串代替", e);
            messageContent = "";
        }

        return String.format("%s|%s|%s|%s",
            comment.getTaskId() != null ? comment.getTaskId() : "",
            messageContent,
            comment.getUserId() != null ? comment.getUserId() : "",
            timeKey);
    }
}
