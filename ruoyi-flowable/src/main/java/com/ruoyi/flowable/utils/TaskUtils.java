package com.ruoyi.flowable.utils;

import cn.hutool.core.util.ObjectUtil;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.flowable.common.constant.TaskConstants;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 工作流任务工具类
 *
 * @author 殷瑜泰
 * @date 2025/12/20 15:20
 */
@Slf4j
public class TaskUtils {
    /**
     * 获取当前用户ID
     *
     * @return 用户ID，可能为null
     */
    public static String getUserId() {
        try {
            return SecurityUtils.getUserId();
        } catch (Exception e) {
            log.warn("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }
    /**
     * 获取用户候选组信息
     * 包括用户角色组和部门组
     *
     * @return 候选组列表，不会返回null
     */
    public static List<String> getCandidateGroup() {
        List<String> candidateGroups = new ArrayList<>();
        try {
            SysUser user = SecurityUtils.getLoginUser().getUser();
            if (ObjectUtil.isNull(user)) {
                log.warn("获取用户信息为空");
                return candidateGroups;
            }

            // 添加角色组
            if (ObjectUtil.isNotEmpty(user.getRoles())) {
                List<String> roleGroups = user.getRoles().stream()
                    .map(role -> TaskConstants.ROLE_GROUP_PREFIX + role.getRoleId())
                    .collect(Collectors.toList());
                candidateGroups.addAll(roleGroups);
            }

            // 添加部门组
            if (ObjectUtil.isNotNull(user.getDeptId())) {
                candidateGroups.add(TaskConstants.DEPT_GROUP_PREFIX + user.getDeptId());
            }
        } catch (Exception e) {
            log.error("获取用户候选组信息异常: {}", e.getMessage());
        }
        return candidateGroups;
    }

    /**
     * 获取用户登录名
     *
     * @return 用户登录名，失败时返回null
     */
    public static String getUsername() {
        try {
            return SecurityUtils.getUsername();
        } catch (Exception e) {
            log.warn("获取用户登录名失败: {}", e.getMessage());
            return null;
        }
    }

    public static String getNickName() {
        try {
            SysUser user = SecurityUtils.getLoginUser().getUser();
            return user.getNickName();
        } catch (Exception e) {
            log.warn("获取用户昵称失败: {}", e.getMessage());
            return null;
        }
    }


}
