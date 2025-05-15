package com.ruoyi.org.feishudept.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.org.feishudept.service.FeishuService;
import com.ruoyi.org.feishudept.service.impl.FeishuServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/org")
public class EmployeeController {
    
    @Autowired
    private FeishuServiceImpl feishuService;
    
    /**
     * 同步飞书组织架构
     */
    @PostMapping("/sync")
    public AjaxResult sync() {
        feishuService.syncOrganization();
        return AjaxResult.success("同步成功");
    }
}