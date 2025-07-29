package com.ruoyi.approval.main.vo;

import lombok.Data;

@Data
public class ApprovalProcessVo {

    private Integer number;

    //节点名称
    private String nodeName;

    //节点状态
    private String status;

    //完成时间
    private String finishTime;

    //权限页面
    private String permissionPage;
}
