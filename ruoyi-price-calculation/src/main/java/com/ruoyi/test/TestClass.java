package com.ruoyi.test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.pricemechanismfillingmain.domain.PriceMechanismActivity;
import com.ruoyi.pricemechanismfillingmain.dto.PriceMechanismFillingRequestDto;
import com.ruoyi.pricemechanismfillingmain.service.IPriceMechanismActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.method.P;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/test")
public class TestClass {

    @Autowired
    private IPriceMechanismActivityService priceMechanismActivityService;

    @GetMapping
    @Anonymous
    public AjaxResult updateCalculation() throws JsonProcessingException {
        List<PriceMechanismActivity> priceMechanismActivities = priceMechanismActivityService.selectPriceMechanismActivityList(new PriceMechanismActivity());
        return AjaxResult.success(priceMechanismActivities);
    }

}
