package com.ruoyi.flowable.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskVo;
import com.ruoyi.flowable.service.IWfProcessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 流程表单过滤控制器
 * @author 殷瑜泰
 * @date 2025/12/20
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/workflow/process/form")
public class WfProcessFormController extends BaseController {

    private final IWfProcessService wfProcessService;

    private final IWfProcessService processService;

    /**
     * 验证并启动流程实例
     *
     *
     * @return AjaxResult结果对象
     */
    // 此方法已迁移到服务层，如需验证并启动流程，请直接调用 wfProcessService.validateAndStartProcess() 方法

    @RequestMapping("/getProcessList")
    public TableDataInfo getStartProcessList(ProcessQuery processQuery) {
        List<WfDefinitionVo> taskList = wfProcessService.selectPageStartProcessList(processQuery);
        return getDataTable(taskList);
    }
    /**
     * 根据表单字段过滤待办任务
     *
     * @param processKey 流程标识
     * @param formFilters 表单过滤条件
     * @return 过滤后的待办任务列表
     */
    @PostMapping("/todo/tasks")
    public TableDataInfo getTodoTasksByFormFilter(
            @RequestParam(required = false) String processKey,
            @RequestBody(required = false) Map<String, Object> formFilters) {
        ProcessQuery processQuery = new ProcessQuery();
        processQuery.setProcessKey(processKey);
        if (formFilters != null && !formFilters.isEmpty()) {
            processQuery.setFormFilters(formFilters);
            log.info("使用表单过滤条件: {}", formFilters);
        }
        List<WfTaskVo> taskList = wfProcessService.selectPageTodoProcessList(processQuery);
        return getDataTable(taskList);
    }


    /**
     * 根据流程定义id启动流程实例
     *
     * @param processDefId 流程定义id
     * @param variables 变量集合,json对象
     */
    // @PreAuthorize("@ss.hasPermi('workflow:process:start')")
    @PostMapping("/start/{processDefId}")
    public AjaxResult start(@PathVariable(value = "processDefId") String processDefId, @RequestBody Map<String, Object> variables) {
        String result = wfProcessService.validateAndStartProcess(processDefId, variables);
        if ("流程启动成功".equals(result)) {
            return AjaxResult.success(result);
        } else {
            return AjaxResult.error(result);
        }
    }


}