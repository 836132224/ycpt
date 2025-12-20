package com.ruoyi.flowable.service;


import com.ruoyi.flowable.core.domain.ProcessQuery;
import com.ruoyi.flowable.domain.WfDefinitionVo;
import com.ruoyi.flowable.domain.WfTaskVo;

import java.util.List;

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




}
