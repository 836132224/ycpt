package com.ruoyi.feishu.controller;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.feishu.domain.DataTest;
import com.ruoyi.feishu.service.DataTestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dataTest")
public class DataTestController {

    @Autowired
    private DataTestService dataTestService;

    @RequestMapping("/test")
    public AjaxResult test() {
        DataTest dataTest = new DataTest();
        dataTest.setId(1);
        dataTest.setName("zhangsan");
        dataTest.setAge(25);
        dataTestService.addDataTest(dataTest);
        return AjaxResult.success(dataTest);
    }
}
