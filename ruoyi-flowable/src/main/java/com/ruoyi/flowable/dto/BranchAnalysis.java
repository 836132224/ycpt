package com.ruoyi.flowable.dto;

import lombok.Data;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.UserTask;

import java.util.List;

@Data
public class BranchAnalysis {
    private String branchId;
    private FlowElement startElement;
    private List<UserTask> userTasks;
}