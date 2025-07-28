package com.ruoyi.approval.main.service.impl;

import com.ruoyi.approval.main.vo.ApprovalProcessVo;

import java.util.*;
import java.util.stream.Collectors;

public class ProcessMerger {

    public static List<ApprovalProcessVo> mergeDuplicateNodes(List<ApprovalProcessVo> processes) {
        // 1. 按照 nodeName 分组
        Map<String, List<ApprovalProcessVo>> groupedByName = processes.stream()
                .collect(Collectors.groupingBy(ApprovalProcessVo::getNodeName));

        // 2. 对每个分组进行合并
        return groupedByName.values().stream()
                .map(ProcessMerger::mergeProcesses)
                .collect(Collectors.toList());
    }

    private static ApprovalProcessVo mergeProcesses(List<ApprovalProcessVo> processes) {
        if (processes.isEmpty()) {
            return null;
        }

        // 3. 创建合并后的对象
        ApprovalProcessVo merged = new ApprovalProcessVo();
        merged.setNodeName(processes.get(0).getNodeName());

        // 4. 合并状态字段（按优先级：审批中 > 未开始 > 结束）
        Set<String> statuses = processes.stream()
                .map(ApprovalProcessVo::getStatus)
                .collect(Collectors.toSet());

        String mergedStatus;
        if (statuses.contains("进行中")) {
            mergedStatus = "进行中";
        } else if (statuses.contains("未开始") || statuses.contains("待审批")) {
            mergedStatus = "待审批";
        } else if (statuses.contains("已驳回")) {
            mergedStatus = "已驳回";
        } else  {
            mergedStatus = "结束";
        }
        merged.setStatus(mergedStatus);

        // 5. 合并完成时间（取最晚的时间）
        String latestFinishTime = processes.stream()
                .map(ApprovalProcessVo::getFinishTime)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        merged.setFinishTime(latestFinishTime);

        Integer number = processes.stream()
                .map(ApprovalProcessVo::getNumber)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        merged.setNumber(number);

        String permissionPage = processes.stream().map(ApprovalProcessVo::getPermissionPage)
                .filter(Objects::nonNull)
                .max(Comparator.naturalOrder())
                .orElse(null);
        merged.setPermissionPage(permissionPage);


        return merged;
    }
}