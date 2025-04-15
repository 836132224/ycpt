package com.ruoyi.api.control;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/price")
public class PriceController {

    @Autowired
    private CalculationServiceUtils calculationServiceUtils;


    /**
     * 毛利率测算接口
     * @param jsonString
     * @return
     */
    @PostMapping("/grossProfitCalculation")
    public AjaxResult grossProfitCalculation(@RequestBody String jsonString) {
        System.out.println("jsonString:"+jsonString);
        return AjaxResult.success(calculationServiceUtils.grossMargin(jsonString));
    }


    /**
     *
     * 二手价测算接口
     * @return
     *
     */
    @PostMapping("/secondHandPriceCalculation")
    public AjaxResult secondHandPriceCalculation(@RequestBody String jsonString) {
        System.out.println("jsonString:"+jsonString);
        Map<String, Object> stringObjectMap = calculationServiceUtils.secondHandPriceControl(jsonString);
        stringObjectMap.remove("value");
        return AjaxResult.success(stringObjectMap);
    }

}
