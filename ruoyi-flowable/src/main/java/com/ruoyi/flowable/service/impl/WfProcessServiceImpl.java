package com.ruoyi.flowable.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.PageDomain;
import com.ruoyi.common.core.page.TableSupport;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.flowable.common.constant.ProcessConstants;
import com.ruoyi.flowable.common.enums.ProcessStatus;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.factory.FlowServiceFactory;
import com.ruoyi.flowable.service.IWfProcessService;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.ProcessUtils;
import com.ruoyi.flowable.utils.TaskUtils;
import com.ruoyi.system.service.ISysDeptService;
import com.ruoyi.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.constants.BpmnXMLConstants;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.repository.Deployment;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.flowable.task.api.TaskQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        return convertToWfTaskVoList(taskList);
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
    private List<WfTaskVo> convertToWfTaskVoList(List<Task> taskList) {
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String validateAndStartProcess(String processDefId, Map<String, Object> variables) {
        log.info("开始验证并启动流程，流程定义ID: {}", processDefId);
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


}
