package com.ruoyi.flowable.service;


import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfProcNodeVo;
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
     * 查询个人发起的流程列表
     * 查询当前用户发起的流程实例列表，包含流程状态、耗时等信息
     *
     * @param processQuery 流程查询条件，包含分页和筛选参数
     * @return 个人发起的流程列表，包含流程基本信息和状态
     */
    List<WfTaskVo> selectPageOwnProcessList(ProcessQuery processQuery);

    /**
     * 查询代办任务列表
     */
    List<WfTaskVo> selectPageTodoProcessList(ProcessQuery processQuery);

    /**
     * 查询用户相关的综合流程列表
     * 包含：我发起的、抄送我的、加签给我的、转交给我以及我有权限的所有流程数据
     *
     * @param processQuery 流程查询条件，包含分页和筛选参数
     * @return 用户相关的综合流程列表，按类型分类
     */
    List<WfTaskVo> selectPageUserRelatedProcessList(ProcessQuery processQuery);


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


    /**
     * 查询流程任务详情信息
     * @param procInsId 流程实例ID
     * @param taskId 任务ID
     */
    List<WfProcNodeVo> queryProcessDetail(String procInsId, String taskId);






}
