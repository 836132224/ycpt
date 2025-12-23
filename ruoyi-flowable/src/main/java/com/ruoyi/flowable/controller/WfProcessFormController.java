package com.ruoyi.flowable.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskBo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.service.IWfProcessService;
import com.ruoyi.flowable.service.IWfTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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


    /**
     * 根据表单字段过滤流程定义列表
     *
     * @param processQuery 流程查询条件，包含分页和过滤参数
     * @return 过滤后的流程定义列表（含分页信息）
     * @apiNote 该接口返回所有符合条件的流程定义，用于流程启动前的选择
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

}