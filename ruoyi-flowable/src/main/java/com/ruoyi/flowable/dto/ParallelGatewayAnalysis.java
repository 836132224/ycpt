package com.ruoyi.flowable.dto;

import lombok.Data;
import org.flowable.bpmn.model.FlowElement;
import org.flowable.bpmn.model.ParallelGateway;

import java.util.List;

@Data
public class ParallelGatewayAnalysis {
    private FlowElement currentElement;
    private ParallelGateway forkGateway;
    private ParallelGateway joinGateway;
    private List<BranchAnalysis> branches;
    private BranchAnalysis currentBranch;
}