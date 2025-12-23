package com.ruoyi.flowable.service;


import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskVo;

import java.util.List;
import java.util.Map;

public interface IWfProcessService {

    /**
     * 查询可发起流程列表
     * @return
     */
    List<WfDefinitionVo> selectPageStartProcessList(ProcessQuery processQuery);


    /**
     * 查询代办任务列表
     */
    List<WfTaskVo> selectPageTodoProcessList(ProcessQuery processQuery);


    /**
     * 启动流程实例
     * @param procDefId 流程定义ID
     * @param variables 扩展参数
     * @return 流程实例ID
     */
    String startProcessByDefId(String procDefId, Map<String, Object> variables);

    /**
     * 验证并启动流程实例
     *
     * @param processDefId 流程定义ID
     * @param variables 流程变量
     * @return 流程实例ID，成功时返回实例ID，失败时返回错误信息
     */
    String validateAndStartProcess(String processDefId, Map<String, Object> variables);



}
