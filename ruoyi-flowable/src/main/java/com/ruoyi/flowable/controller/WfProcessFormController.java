package com.ruoyi.flowable.controller;

import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfProcNodeVo;
import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.service.IWfProcessService;
import com.ruoyi.flowable.service.IWfTaskService;
import com.ruoyi.flowable.utils.TaskUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.Process;
import org.flowable.bpmn.model.UserTask;
import org.flowable.common.engine.api.io.InputStreamProvider;
import org.flowable.engine.RepositoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.util.*;

/**
 * 流程表单过滤控制器
 * 提供流程定义查询、待办任务过滤、流程实例启动和任务审批等功能
 *
 * @author 殷瑜泰
 * @date 2025/12/20
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/workflow/process/form")
@Validated
public class WfProcessFormController extends BaseController {

    @Autowired
    private IWfProcessService wfProcessService;
    @Autowired
    private IWfTaskService flowTaskService;

    @Autowired
    protected RepositoryService repositoryService;


    /**
     *
     * 根据表单字段过滤流程定义列表
     *
     * @param processQuery 流程查询条件，包含分页和过滤参数
     * @return 过滤后的流程定义列表（含分页信息）
     * @apiNote 该接口返回所有符合条件的流程定义，用于流程启动前的选择
     *
     */
    @RequestMapping("/getProcessList")
    public TableDataInfo getStartProcessList(@Validated ProcessQuery processQuery) {
        log.info("查询流程定义列表，查询条件: {}", processQuery);
        try {
            List<WfDefinitionVo> taskList = wfProcessService.selectPageStartProcessList(processQuery);
            log.info("成功查询到{}条流程定义", taskList.size());
            return getDataTable(taskList);
        } catch (Exception e) {
            log.error("查询流程定义列表失败", e);
            throw new ServiceException("查询流程定义列表失败: " + e.getMessage());
        }

    }


    @RequestMapping("/testxml/{modelId}")
    @Anonymous
    public AjaxResult getStartProcessList(@PathVariable String modelId) {
        try {
            // 获取流程定义的XML文件
            byte[] modelEditorSource = repositoryService.getModelEditorSource(modelId);
            if (modelEditorSource == null) {
                return AjaxResult.error("流程模型不存在");
            }

            // 使用BpmnXMLConverter解析XML
            BpmnModel bpmnModel = new BpmnXMLConverter().convertToBpmnModel(
                (InputStreamProvider) () -> new ByteArrayInputStream(modelEditorSource),
                false,
                false);

            // 收集所有用户任务节点及其审批人
            List<Map<String, String>> taskNodes = new ArrayList<>();
            for (Process process : bpmnModel.getProcesses()) {
                for (FlowElement element : process.getFlowElements()) {
                    if (element instanceof UserTask) {
                        UserTask userTask = (UserTask) element;
                        Map<String, String> taskInfo = new HashMap<>();
                        taskInfo.put("taskId", userTask.getId());
                        taskInfo.put("taskName", userTask.getName());
                        taskInfo.put("assignee", userTask.getAssignee());
                        taskInfo.put("candidateUsers", String.join(",", userTask.getCandidateUsers()));
                        taskInfo.put("candidateGroups", String.join(",", userTask.getCandidateGroups()));
                        taskNodes.add(taskInfo);
                    }
                }
            }

            return AjaxResult.success(taskNodes);
        } catch (Exception e) {
            log.error("获取流程节点信息失败", e);
            return AjaxResult.error("获取流程节点信息失败: " + e.getMessage());
        }
    }







    /**
     * 查询用户相关的综合流程列表
     * 获取当前用户所有相关的流程数据，包含：我发起的、抄送我的、加签给我的、转交给我的以及我有权限处理的流程
     *
     * @param processQuery 流程查询条件，支持分页和条件筛选
     * @return 用户相关的综合流程列表数据（含分页信息）
     * @apiNote 返回结果按流程类型分类，包含流程状态、创建时间、完成时间、耗时、部署信息等详细信息
     */
    @GetMapping(value = "/own/tasks")
    public TableDataInfo userRelatedProcessList(ProcessQuery processQuery) {
        log.info("查询用户相关的综合流程列表，用户ID: {}, 查询条件: {}", TaskUtils.getUserId(), processQuery);
        try {
            List<WfTaskVo> wfTaskVos = wfProcessService.selectPageUserRelatedProcessList(processQuery);
            log.info("成功返回{}条用户相关的流程记录", wfTaskVos.size());
            return getDataTable(wfTaskVos);
        } catch (Exception e) {
            log.error("查询用户相关的综合流程列表失败，用户ID: {}", TaskUtils.getUserId(), e);
            throw new ServiceException("查询用户相关的综合流程列表失败: " + e.getMessage());
        }
    }


    /**
     * 根据表单字段过滤待办任务列表
     *
     * @param processKey 流程标识，用于指定特定流程类型
     * @param formFilters 表单过滤条件，JSON格式的键值对
     * @return 过滤后的待办任务列表（含分页信息）
     * @apiNote 支持根据流程标识和表单字段进行多维度的任务过滤
     */
    @PostMapping("/todo/tasks")
    public TableDataInfo getTodoTasksByFormFilter(
            @RequestParam(required = false) String processKey,
            @RequestBody(required = false) Map<String, Object> formFilters) {
        log.info("查询待办任务，流程标识: {}, 表单过滤条件: {}", processKey, formFilters);

        ProcessQuery processQuery = new ProcessQuery();
        processQuery.setProcessKey(processKey);

        if (formFilters != null && !formFilters.isEmpty()) {
            processQuery.setFormFilters(formFilters);
            log.info("应用表单过滤条件: {}", formFilters);
        }

        try {
            List<WfTaskVo> taskList = wfProcessService.selectPageTodoProcessList(processQuery);
            log.info("成功查询到{}条待办任务", taskList.size());
            return getDataTable(taskList);
        } catch (Exception e) {
            log.error("查询待办任务失败", e);
            throw new ServiceException("查询待办任务失败: " + e.getMessage());
        }
    }

    /**
     * 根据流程定义ID启动流程实例
     *
     * @param processDefId 流程定义ID，唯一标识一个流程定义
     * @param variables 流程变量集合，JSON对象格式，用于传递启动参数
     * @return 启动结果，成功时返回流程实例ID，失败时返回错误信息
     * @apiNote 启动前会进行流程定义验证，确保流程定义存在且未被挂起
     */
    // @PreAuthorize("@ss.hasPermi('workflow:process:start')")
    @PostMapping("/start/{processDefId}")
    public AjaxResult start(@PathVariable(value = "processDefId") String processDefId,
                           @RequestBody Map<String, Object> variables) {
        log.info("启动流程实例，流程定义ID: {}, 变量数量: {}", processDefId, variables != null ? variables.size() : 0);

        try {
            String result = wfProcessService.validateAndStartProcess(processDefId, variables);

            // 判断返回的是流程实例ID还是错误信息
            if (result.equals("流程定义不存在") || result.equals("流程定义已挂起")) {
                log.warn("流程启动失败: {}", result);
                return AjaxResult.error(result);
            } else {
                // 返回的是流程实例ID
                log.info("流程启动成功: {}, 流程实例ID: {}", processDefId, result);
                return AjaxResult.success("流程启动成功", result);
            }
        } catch (ServiceException e) {
            log.error("流程启动业务异常: {}", processDefId, e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("流程启动系统异常: {}", processDefId, e);
            return AjaxResult.error("流程启动失败: " + e.getMessage());
        }
    }


    /**
     * 审批任务
     * 完成指定工作流任务的审批操作，包括任务提交、抄送处理等
     *
     * @param bo 任务业务对象，包含任务ID、流程实例ID、审批意见等必要信息
     * @return 审批结果，成功返回成功信息，失败返回错误信息
     * @apiNote 该方法会处理任务完成的所有逻辑，包括变量传递、下一节点指派等
     */
    @PostMapping(value = "/complete")
    public AjaxResult complete(@RequestBody @Validated WfTaskBo bo) {
        log.info("开始审批任务，任务ID: {}, 流程实例ID: {}", bo.getTaskId(), bo.getProcInsId());

        if (bo.getTaskId() == null || bo.getTaskId().trim().isEmpty()) {
            log.warn("任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (bo.getProcInsId() == null || bo.getProcInsId().trim().isEmpty()) {
            log.warn("流程实例ID不能为空");
            return AjaxResult.error("流程实例ID不能为空");
        }

        try {
            flowTaskService.complete(bo);
            log.info("任务审批成功，任务ID: {}", bo.getTaskId());
            return AjaxResult.success("任务审批成功");
        } catch (ServiceException e) {
            log.error("任务审批业务异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("任务审批系统异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error("任务审批失败: " + e.getMessage());
        }
    }



    /**
     * 拒绝任务操作，将工作流任务强制终止
     * 该方法处理任务的拒绝审批操作，会将流程终止到结束节点并记录拒绝原因
     *
     * @param taskBo 任务业务对象，包含任务ID、流程实例ID、拒绝意见等信息
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     * @apiNote 该操作需要确保任务存在且未被挂起，流程实例和定义信息均正常
     */
    @PostMapping(value = "/reject")
    public AjaxResult taskReject(@RequestBody @Validated WfTaskBo taskBo) {
        log.info("开始处理任务拒绝请求，任务ID: {}, 流程实例ID: {}", taskBo.getTaskId(), taskBo.getProcInsId());

        if (taskBo.getTaskId() == null || taskBo.getTaskId().trim().isEmpty()) {
            log.warn("任务拒绝失败：任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (taskBo.getProcInsId() == null || taskBo.getProcInsId().trim().isEmpty()) {
            log.warn("任务拒绝失败：流程实例ID不能为空");
            return AjaxResult.error("流程实例ID不能为空");
        }

        try {
            flowTaskService.taskReject(taskBo);
            log.info("任务拒绝操作成功，任务ID: {}", taskBo.getTaskId());
            return AjaxResult.success("任务拒绝成功");
        } catch (ServiceException e) {
            log.error("任务拒绝业务异常，任务ID: {}", taskBo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("任务拒绝系统异常，任务ID: {}", taskBo.getTaskId(), e);
            return AjaxResult.error("任务拒绝失败: " + e.getMessage());
        }
    }



    /**
     * 撤回流程实例
     * 该接口允许用户撤回已提交但尚未被下一节点处理的工作流任务
     *
     * @param bo 任务业务对象，包含任务ID、流程实例ID、撤回意见等信息
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     * @apiNote 撤回操作需满足以下条件：1) 流程未结束 2) 用户有操作权限 3) 下一节点尚未处理
     */
    @PostMapping(value = "/revokeProcess")
    public AjaxResult revokeProcess(@RequestBody @Validated WfTaskBo bo) {
        log.info("开始处理流程撤回请求，任务ID: {}, 流程实例ID: {}", bo.getTaskId(), bo.getProcInsId());

        if (bo.getTaskId() == null || bo.getTaskId().trim().isEmpty()) {
            log.warn("流程撤回失败：任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (bo.getProcInsId() == null || bo.getProcInsId().trim().isEmpty()) {
            log.warn("流程撤回失败：流程实例ID不能为空");
            return AjaxResult.error("流程实例ID不能为空");
        }

        try {
            flowTaskService.revokeProcess(bo);
            log.info("流程撤回操作成功，任务ID: {}", bo.getTaskId());
            return AjaxResult.success("流程撤回成功");
        } catch (ServiceException e) {
            log.error("流程撤回业务异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("流程撤回系统异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error("流程撤回失败: " + e.getMessage());
        }
    }



    /**
     *
     * 加签任务
     * 将当前任务加签给其他用户处理，原处理人保持对任务的所有权
     *
     * @param bo 任务业务对象，包含任务ID、被加签用户ID、加签意见等信息
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     * @apiNote 加签操作需满足：1) 任务存在且未挂起 2) 被加签用户存在 3) 不能加签给自己
     */
    @PostMapping(value = "/delegate")
    public AjaxResult delegate(@RequestBody @Validated WfTaskBo bo) {
        log.info("开始处理任务加签请求，任务ID: {}, 加签给用户ID: {}", bo.getTaskId(), bo.getUsersId());

        if (bo.getTaskId() == null || bo.getTaskId().trim().isEmpty()) {
            log.warn("任务加签失败：任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (bo.getUsersId() == null || bo.getUsersId().trim().isEmpty()) {
            log.warn("任务加签失败：被加签用户ID不能为空");
            return AjaxResult.error("被加签用户ID不能为空");
        }

        // 检查是否将任务加签给自己
        String currentUserId = TaskUtils.getUserId();
        if (StringUtils.equals(bo.getUsersId(), currentUserId)) {
            log.warn("任务加签失败：不能将任务加签给自己");
            return AjaxResult.error("不能将任务加签给自己");
        }

        try {
            flowTaskService.delegateTask(bo);
            log.info("任务加签操作成功，任务ID: {}", bo.getTaskId());
            return AjaxResult.success("任务委派成功");
        } catch (ServiceException e) {
            log.error("任务委派业务异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("任务委派系统异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error("任务委派失败: " + e.getMessage());
        }
    }




    /**
     * 转办任务
     * 将当前任务完全转移给其他用户处理，原处理人失去对任务的控制权
     * 与委托任务的区别：转办不可撤销，任务完全移交给新处理人
     *
     * @param bo 任务业务对象，包含任务ID、转办用户ID、转办意见等信息
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     * @apiNote 转办操作需满足：1) 任务存在且未挂起 2) 转办用户存在 3) 不能转办给自己
     */
    @PostMapping(value = "/transfer")
    public AjaxResult transfer(@RequestBody @Validated WfTaskBo bo) {
        log.info("开始处理任务转办请求，任务ID: {}, 转办给用户ID: {}", bo.getTaskId(), bo.getUserId());

        if (bo.getTaskId() == null || bo.getTaskId().trim().isEmpty()) {
            log.warn("任务转办失败：任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (bo.getUserId() == null || bo.getUserId().trim().isEmpty()) {
            log.warn("任务转办失败：转办用户ID不能为空");
            return AjaxResult.error("转办用户ID不能为空");
        }

        // 检查是否将任务转办给自己
        String currentUserId = TaskUtils.getUserId();
        if (StringUtils.equals(bo.getUserId(), currentUserId)) {
            log.warn("任务转办失败：不能将任务转办给自己");
            return AjaxResult.error("不能将任务转办给自己");
        }

        try {
            flowTaskService.transferTask(bo);
            log.info("任务转办操作成功，任务ID: {}", bo.getTaskId());
            return AjaxResult.success("任务转办成功");
        } catch (ServiceException e) {
            log.error("任务转办业务异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("任务转办系统异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error("任务转办失败: " + e.getMessage());
        }
    }


    /**
     * 退回任务
     * 将当前任务退回到指定的历史节点，支持按照流程定义的拓扑结构进行回退操作
     *
     * @param bo 任务业务对象，包含任务ID、目标节点Key、退回意见等信息
     * @return 操作结果，成功返回成功信息，失败返回错误信息
     * @apiNote 退回操作需满足：1) 任务存在且未挂起 2) 目标节点存在且可达 3) 节点间属于串行关系
     */
    @PostMapping(value = "/return")
    public AjaxResult taskReturn(@RequestBody @Validated WfTaskBo bo) {
        log.info("开始处理任务退回请求，任务ID: {}, 目标节点Key: {}", bo.getTaskId(), bo.getTargetKey());

        if (bo.getTaskId() == null || bo.getTaskId().trim().isEmpty()) {
            log.warn("任务退回失败：任务ID不能为空");
            return AjaxResult.error("任务ID不能为空");
        }

        if (bo.getTargetKey() == null || bo.getTargetKey().trim().isEmpty()) {
            log.warn("任务退回失败：目标节点Key不能为空");
            return AjaxResult.error("目标节点Key不能为空");
        }

        try {
            flowTaskService.taskReturn(bo);
            log.info("任务退回操作成功，任务ID: {}", bo.getTaskId());
            return AjaxResult.success("任务退回成功");
        } catch (ServiceException e) {
            log.error("任务退回业务异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error(e.getMessage());
        } catch (Exception e) {
            log.error("任务退回系统异常，任务ID: {}", bo.getTaskId(), e);
            return AjaxResult.error("任务退回失败: " + e.getMessage());
        }
    }



    /**
     * 获取当前任务可退回的节点列表
     * 该方法查询指定流程任务可退回的上游节点列表，用于前端展示退回操作选项
     *
     * 业务流程:
     * 1. 参数验证 - 检查任务ID和流程实例ID的有效性
     * 2. 节点查询 - 调用服务层查询可退回节点
     * 3. 结果转换 - 将Flowable节点对象转换为前端友好的格式
     * 4. 响应返回 - 封装为AjaxResult返回给前端
     * @param bo 任务业务对象，必须包含:
     *           - taskId: 任务ID
     *           - procInsId: 流程实例ID
     * @return 包含可退回节点列表的统一响应对象
     * @see IWfTaskService#findReturnTaskList(WfTaskBo)
     */
    @PostMapping(value = "/returnList")
    public AjaxResult findReturnTaskList(@RequestBody WfTaskBo bo) {
        log.info("【可退回节点查询】开始处理请求，任务ID: {}, 流程实例ID: {}",
                bo.getTaskId(), bo.getProcInsId());

        try {
            // 1. 参数验证
            if (StringUtils.isBlank(bo.getTaskId())) {
                log.warn("【参数验证失败】任务ID为空");
                return AjaxResult.error("任务ID不能为空");
            }
            if (StringUtils.isBlank(bo.getProcInsId())) {
                log.warn("【参数验证失败】流程实例ID为空");
                return AjaxResult.error("流程实例ID不能为空");
            }

            log.debug("【参数验证通过】开始查询可退回节点");

            // 2. 调用服务层查询可退回节点
            List<FlowElement> returnTaskList = flowTaskService.findReturnTaskList(bo);
            if (CollectionUtils.isEmpty(returnTaskList)) {
                log.info("【查询成功】未找到可退回节点");
                return AjaxResult.success("无可用退回节点", Collections.emptyList());
            }
            log.info("【查询成功】共找到{}个可退回节点", returnTaskList.size());
            // 3. 封装响应数据
            return AjaxResult.success("查询成功", returnTaskList);

        } catch (ServiceException e) {
            log.error("【业务异常】可退回节点查询失败，任务ID: {}, 原因: {}",
                     bo.getTaskId(), e.getMessage(), e);
            return AjaxResult.error(e.getMessage());

        } catch (Exception e) {
            log.error("【系统异常】可退回节点查询发生未知错误，任务ID: {}, 异常信息: {}",
                     bo.getTaskId(), e.getMessage(), e);
            return AjaxResult.error("系统内部错误，请稍后重试");
        }
    }



    /**
     * 查询流程实例详情和节点信息
     *
     * 功能描述：
     * 1. 获取指定流程实例的完整节点信息
     * 2. 包括当前任务节点、历史节点和未来待处理节点
     * 3. 显示每个节点的状态、处理人、处理时间等详细信息
     *
     * 业务场景：
     * - 流程跟踪：查看流程执行进度
     * - 任务处理：了解当前任务上下文
     * - 审计追溯：查看历史审批记录
     *
     * @param procInsId 流程实例ID，必需的路径参数，标识要查询的流程实例
     * @param taskId 任务ID，可选的查询参数，用于高亮显示当前任务节点
     * @return 流程节点信息列表，包含所有节点的详细信息
     * @see IWfProcessService#queryProcessDetail(String, String)
     */
    @GetMapping("/detail")
    public AjaxResult detail(
            @RequestParam(value = "procInsId") String procInsId,
            @RequestParam(value = "taskId", required = false) String taskId) {

        log.info("【流程详情查询】开始处理请求，流程实例ID: {}, 任务ID: {}", procInsId, taskId);

        try {
            // 1. 参数验证
            if (StringUtils.isBlank(procInsId)) {
                log.warn("【参数验证失败】流程实例ID不能为空");
                return AjaxResult.error("流程实例ID不能为空");
            }
            log.debug("【参数验证通过】开始查询流程详情");
            // 2. 调用服务层查询流程详情
            List<WfProcNodeVo> wfProcNodeVo = wfProcessService.queryProcessDetail(procInsId, taskId);

            // 3. 返回查询结果
            return AjaxResult.success("查询成功", wfProcNodeVo);
        } catch (ServiceException e) {
            log.error("【业务异常】流程详情查询失败，流程实例ID: {}, 原因: {}",
                     procInsId, e.getMessage(), e);
            return AjaxResult.error(e.getMessage());

        } catch (Exception e) {
            log.error("【系统异常】流程详情查询发生未知错误，流程实例ID: {}, 异常信息: {}",
                     procInsId, e.getMessage(), e);
            return AjaxResult.error("系统内部错误，请稍后重试");
        }
    }















}