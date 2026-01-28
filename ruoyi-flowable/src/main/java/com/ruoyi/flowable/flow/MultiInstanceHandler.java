package com.ruoyi.flowable.flow;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.flowable.common.constant.ProcessConstants;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.mapper.SysUserRoleMapper;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.UserTask;
import org.flowable.engine.delegate.DelegateExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 多实例任务处理器
 */
@Component
public class MultiInstanceHandler {

    @Autowired
    private SysUserRoleMapper sysUserRoleMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    /**
     * 获取多实例任务的处理人ID列表
     * @param execution 流程执行上下文
     * @return 处理人ID列表
     */
    public Set<String> getUserIds(DelegateExecution execution) {
        Set<String> candidateUserIds = new LinkedHashSet<>();
        FlowElement flowElement = execution.getCurrentFlowElement();
        if (ObjectUtil.isNotEmpty(flowElement) && flowElement instanceof UserTask) {
            UserTask userTask = (UserTask) flowElement;
            String dataType = userTask.getAttributeValue(ProcessConstants.NAMASPASE, ProcessConstants.PROCESS_CUSTOM_DATA_TYPE);
            if ("USERS".equals(dataType) && CollUtil.isNotEmpty(userTask.getCandidateUsers())) {
                // 添加候选用户id
                candidateUserIds.addAll(userTask.getCandidateUsers());
            } else if (CollUtil.isNotEmpty(userTask.getCandidateGroups())) {
                // 获取组的ID，角色ID集合或部门ID集合
                List<String> groups = userTask.getCandidateGroups().stream()
                        .map(item -> item.substring(4))
                        .collect(Collectors.toList());
                List<String> userIds = new ArrayList<>();
                if ("ROLES".equals(dataType)) {
                    // 通过角色id，获取所有用户id集合
                    for (String roleId : groups) {
                        List<String> userRoles = sysUserRoleMapper.selectUserRoleByRoleId(roleId);
                        userIds.addAll(userRoles);
                    }
                } else if ("DEPTS".equals(dataType)) {
                    // 通过部门id，获取所有用户id集合
                    for (String deptId : groups) {
                        List<SysUser> users = sysUserMapper.selectUsersByDeptid(deptId);
                        userIds.addAll(users.stream()
                            .map(SysUser::getUserId)
                            .collect(Collectors.toList()));
                    }
                }
                // 添加候选用户id
                candidateUserIds.addAll(userIds);
            }
        }
        return candidateUserIds;

    }
}