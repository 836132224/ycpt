package com.ruoyi.flowable.service;

import com.ruoyi.flowable.domain.WfCurrentTaskInfo;
import com.ruoyi.flowable.domain.WfTaskBo;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.engine.runtime.ProcessInstance;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

/**
 * 工作流任务服务接口
 */
public interface IWfTaskService {

    /**
     * 审批任务
     *
     * @param task 请求实体参数
     */
    void complete(WfTaskBo task);

    /**
     * 拒绝任务操作，将流程强制终止并跳转到结束节点
     * 该方法执行完整的任务拒绝流程，包括验证、添加评论、设置流程状态、终止流程实例等
     * @param taskBo 任务业务对象，包含任务ID、流程实例ID、拒绝意见等信息
     *
     */
    void taskReject(WfTaskBo taskBo);


    /**
     * 退回任务
     * 将当前任务退回到指定的历史节点，允许按照流程定义的拓扑结构进行回退操作
     *
     * @param bo 任务业务对象，包含任务ID、目标节点Key、退回意见等信息
     * @throws ServiceException 当退回操作失败时抛出，包括任务不存在、节点不可达、流程结构验证失败等情况
     */
    void taskReturn(WfTaskBo bo);

    /**
     * 获取所有可回退的节点
     *
     * @param bo
     * @return
     */
    List<FlowElement> findReturnTaskList(WfTaskBo bo);

    /**
     * 删除任务
     *
     * @param bo 请求实体参数
     */
    void deleteTask(WfTaskBo bo);

    /**
     * 认领/签收任务
     *
     * @param bo 请求实体参数
     */
    void claim(WfTaskBo bo);

    /**
     * 取消认领/签收任务
     *
     * @param bo 请求实体参数
     */
    void unClaim(WfTaskBo bo);

    /**
     * 加签任务
     * 将当前任务加签给其他用户处理，原处理人成为任务的所有者
     *
     * @param bo 任务业务对象，包含任务ID、被加签用户ID、加签意见等信息
     * @throws ServiceException 当加签操作失败时抛出，包括任务不存在、用户不存在等情况
     */
    void delegateTask(WfTaskBo bo);


    /**
     * 转办任务
     * 将当前任务完全转移给其他用户处理，原处理人失去对任务的控制权
     * 与委托任务的区别：转办是不可撤销的，任务完全移交给新处理人
     *
     * @param bo 任务业务对象，包含任务ID、转办用户ID、转办意见等信息
     * @throws ServiceException 当转办操作失败时抛出，包括任务不存在、用户不存在等情况
     */
    void transferTask(WfTaskBo bo);

    /**
     * 取消申请
     * @param bo
     * @return
     */
    void stopProcess(WfTaskBo bo);

    /**
     * 撤回流程实例
     * 该方法允许用户撤回已经提交但尚未被下一节点处理的工作流任务
     *
     * @param bo 任务业务对象，包含任务ID、流程实例ID等信息
     * @throws ServiceException 当撤回操作失败时抛出，包括流程已结束、无权限或下一节点已处理等情况
     */
    void revokeProcess(WfTaskBo bo);

    /**
     * 获取流程过程图
     * @param processId
     * @return
     */
    InputStream diagram(String processId);

    /**
     * 获取流程变量
     * @param taskId 任务ID
     * @return 流程变量
     */
    Map<String, Object> getProcessVariables(String taskId);

    /**
     * 启动第一个任务
     * @param processInstance 流程实例
     * @param variables 流程参数
     */
    void startFirstTask(ProcessInstance processInstance, Map<String, Object> variables);

    /**
     * 根据流程实例ID查询当前所有活动任务信息
     *
     * @param procInsId 流程实例ID
     * @return 当前所有活动任务信息列表，包含任务ID、处理人等信息，如果流程已结束返回空列表
     */
    List<WfCurrentTaskInfo> getCurrentTasksByProcessInstanceId(String procInsId);


}
