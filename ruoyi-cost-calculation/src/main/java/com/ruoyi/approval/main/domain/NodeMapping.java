package com.ruoyi.approval.main.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NodeMapping implements Serializable {
    private String feishuNodeId;
    private String feishuNodeName;
    private String subject;
    private String businessNodeId;
    private String businessNodePhone;
}