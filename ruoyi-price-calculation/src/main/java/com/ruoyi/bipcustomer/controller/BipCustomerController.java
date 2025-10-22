package com.ruoyi.bipcustomer.controller;

import com.ruoyi.bipcustomer.service.BipCustomerService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/bipcustomer")
public class BipCustomerController {

    @Autowired
    private BipCustomerService bipCustomerService;

    @GetMapping("/getCustomerList")
    @Anonymous
    public AjaxResult getCustomerList(String customerName) {
        return AjaxResult.success(bipCustomerService.selectByCustomerCode(customerName));
    }

    @GetMapping("/getMaterialList")
    @Anonymous
    public AjaxResult getMaterialList(String materialCode) {
        return AjaxResult.success(bipCustomerService.selectMaterList(materialCode));
    }



}
