package com.ruoyi.flowable.utils;

import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.flowable.core.domain.ProcessQuery;
import org.flowable.common.engine.api.query.Query;
import org.flowable.common.engine.impl.db.SuspensionState;
import org.flowable.engine.history.HistoricProcessInstanceQuery;
import org.flowable.engine.repository.ProcessDefinitionQuery;
import org.flowable.task.api.TaskQuery;
import org.flowable.task.api.history.HistoricTaskInstanceQuery;

import java.util.Map;

/**
 * 流程工具类
 *
 */
public class ProcessUtils {

    public static void buildProcessSearch(Query<?, ?> query, ProcessQuery process) {
        if (query instanceof ProcessDefinitionQuery) {
            buildProcessDefinitionSearch((ProcessDefinitionQuery) query, process);
        } else if (query instanceof TaskQuery) {
            buildTaskSearch((TaskQuery) query, process);
        } else if (query instanceof HistoricTaskInstanceQuery) {
            buildHistoricTaskInstanceSearch((HistoricTaskInstanceQuery) query, process);
        } else if (query instanceof HistoricProcessInstanceQuery) {
            buildHistoricProcessInstanceSearch((HistoricProcessInstanceQuery) query, process);
        }
    }

    /**
     * 构建流程定义搜索
     */
    public static void buildProcessDefinitionSearch(ProcessDefinitionQuery query, ProcessQuery process) {
        // 流程标识
        if (StringUtils.isNotBlank(process.getProcessKey())) {
            query.processDefinitionKeyLike("%" + process.getProcessKey() + "%");
        }
        // 流程名称
        if (StringUtils.isNotBlank(process.getProcessName())) {
            query.processDefinitionNameLike("%" + process.getProcessName() + "%");
        }
        // 流程分类
        if (StringUtils.isNotBlank(process.getCategory())) {
            query.processDefinitionCategory(process.getCategory());
        }
        // 流程状态
        if (StringUtils.isNotBlank(process.getState())) {
            if (SuspensionState.ACTIVE.toString().equals(process.getState())) {
                query.active();
            } else if (SuspensionState.SUSPENDED.toString().equals(process.getState())) {
                query.suspended();
            }
        }
    }

    /**
     * 构建任务搜索
     */
    public static void buildTaskSearch(TaskQuery query, ProcessQuery process) {
        Map<String, Object> params = process.getParams();
        if (StringUtils.isNotBlank(process.getProcessKey())) {
            query.processDefinitionKeyLike("%" + process.getProcessKey() + "%");
        }
        if (StringUtils.isNotBlank(process.getProcessName())) {
            query.processDefinitionNameLike("%" + process.getProcessName() + "%");
        }
        if (params.get("beginTime") != null && params.get("endTime") != null) {
            query.taskCreatedAfter(DateUtils.parseDate(params.get("beginTime")));
            query.taskCreatedBefore(DateUtils.parseDate(params.get("endTime")));
        }
        // 添加表单过滤条件
        buildFormFilters(query, process.getFormFilters());
    }

    /**
     * 构建历史任务实例搜索
     */
    public static void buildHistoricTaskInstanceSearch(HistoricTaskInstanceQuery query, ProcessQuery process) {
        Map<String, Object> params = process.getParams();
        if (StringUtils.isNotBlank(process.getProcessKey())) {
            query.processDefinitionKeyLike("%" + process.getProcessKey() + "%");
        }
        if (StringUtils.isNotBlank(process.getProcessName())) {
            query.processDefinitionNameLike("%" + process.getProcessName() + "%");
        }
        if (params.get("beginTime") != null && params.get("endTime") != null) {
            query.taskCompletedAfter(DateUtils.parseDate(params.get("beginTime")));
            query.taskCompletedBefore(DateUtils.parseDate(params.get("endTime")));
        }
        // 添加表单过滤条件
        buildFormFilters(query, process.getFormFilters());
    }

    /**
     * 构建历史流程实例搜索
     */
    public static void buildHistoricProcessInstanceSearch(HistoricProcessInstanceQuery query, ProcessQuery process) {
        Map<String, Object> params = process.getParams();
        // 流程标识
        if (StringUtils.isNotBlank(process.getProcessKey())) {
            query.processDefinitionKey(process.getProcessKey());
        }
        // 流程名称
        if (StringUtils.isNotBlank(process.getProcessName())) {
            query.processDefinitionName(process.getProcessName());
        }
        // 流程名称
        if (StringUtils.isNotBlank(process.getCategory())) {
            query.processDefinitionCategory(process.getCategory());
        }
        if (params.get("beginTime") != null && params.get("endTime") != null) {
            query.startedAfter(DateUtils.parseDate(params.get("beginTime")));
            query.startedBefore(DateUtils.parseDate(params.get("endTime")));
        }
        // 添加表单过滤条件
        buildFormFilters(query, process.getFormFilters());
    }


    /**
     * 构建表单过滤条件
     * 根据表单字段值对任务或流程实例进行过滤
     *
     * @param query 查询对象
     * @param formFilters 表单过滤条件
     */
    private static void buildFormFilters(Object query, Map<String, Object> formFilters) {
        if (formFilters == null || formFilters.isEmpty()) {
            return;
        }

        try {
            // 处理不同类型的查询对象
            if (query instanceof TaskQuery) {
                buildTaskFormFilters((TaskQuery) query, formFilters);
            } else if (query instanceof HistoricTaskInstanceQuery) {
                buildHistoricTaskFormFilters((HistoricTaskInstanceQuery) query, formFilters);
            } else if (query instanceof HistoricProcessInstanceQuery) {
                buildHistoricProcessFormFilters((HistoricProcessInstanceQuery) query, formFilters);
            }
        } catch (Exception e) {
            // 表单过滤出错时不影响主查询，只记录警告日志
            System.err.println("表单过滤条件构建失败: " + e.getMessage());
        }
    }

    /**
     * 构建任务查询的表单过滤
     */
    private static void buildTaskFormFilters(TaskQuery query, Map<String, Object> formFilters) {
        for (Map.Entry<String, Object> filter : formFilters.entrySet()) {
            String fieldName = filter.getKey();
            Object fieldValue = filter.getValue();

            // 根据字段值类型构建查询条件
            if (fieldValue instanceof String) {
                query.processVariableValueLike(fieldName, "%" + fieldValue + "%");
            } else {
                query.processVariableValueEquals(fieldName, fieldValue);
            }
        }
    }

    /**
     * 构建历史任务查询的表单过滤
     */
    private static void buildHistoricTaskFormFilters(HistoricTaskInstanceQuery query, Map<String, Object> formFilters) {
        for (Map.Entry<String, Object> filter : formFilters.entrySet()) {
            String fieldName = filter.getKey();
            Object fieldValue = filter.getValue();

            if (fieldValue instanceof String) {
                query.processVariableValueLike(fieldName, "%" + fieldValue + "%");
            } else {
                query.processVariableValueEquals(fieldName, fieldValue);
            }
        }
    }

    /**
     * 构建历史流程实例查询的表单过滤
     */
    private static void buildHistoricProcessFormFilters(HistoricProcessInstanceQuery query, Map<String, Object> formFilters) {
        for (Map.Entry<String, Object> filter : formFilters.entrySet()) {
            String fieldName = filter.getKey();
            Object fieldValue = filter.getValue();

            if (fieldValue instanceof String) {
                query.variableValueLike(fieldName, "%" + fieldValue + "%");
            } else {
                query.variableValueEquals(fieldName, fieldValue);
            }
        }
    }

    /**
     * 构建任务查询的表单过滤条件（公开方法，便于外部调用）
     */
    public static void buildTaskFormSearch(TaskQuery query, Map<String, Object> formFilters) {
        buildTaskFormFilters(query, formFilters);
    }

    /**
     * 构建历史任务查询的表单过滤条件（公开方法，便于外部调用）
     */
    public static void buildHistoricTaskFormSearch(HistoricTaskInstanceQuery query, Map<String, Object> formFilters) {
        buildHistoricTaskFormFilters(query, formFilters);
    }

    /**
     * 构建历史流程实例查询的表单过滤条件（公开方法，便于外部调用）
     */
    public static void buildHistoricProcessFormSearch(HistoricProcessInstanceQuery query, Map<String, Object> formFilters) {
        buildHistoricProcessFormFilters(query, formFilters);
    }
}
