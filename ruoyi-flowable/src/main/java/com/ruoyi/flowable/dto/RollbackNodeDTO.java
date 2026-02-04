package com.ruoyi.flowable.dto;

import lombok.Data;

import java.util.Date;

@Data
public class RollbackNodeDTO {
    private String nodeId;
    private String nodeName;
    private String nodeType;
    private Date lastExecuteTime;
    private int executeCount;
    private boolean canRollback;
    private String description;
}