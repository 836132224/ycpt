package com.ruoyi.api.control;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.untils.service.impl.CalculationServiceUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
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
    public Map grossProfitCalculation(@RequestBody String jsonString) {
        HashMap<Object, Object> resultMap = new HashMap<>();
        Map<String, Object> stringObjectMap = calculationServiceUtils.grossMargin(jsonString);
        String status = stringObjectMap.get("status").toString();
        if (status.equals("error")){
            resultMap.put("status", "error");
            resultMap.put("message", stringObjectMap.get("message").toString());
        } else {
            resultMap.put("status", "success");
            resultMap.put("message", stringObjectMap.get("status").toString());
        }
        return resultMap;
    }


    /**
     *
     * 二手价测算接口
     * @return
     *
     */
    @PostMapping("/secondHandPriceCalculation")
    public AjaxResult secondHandPriceCalculation(@RequestBody String jsonString) {
        Map<String, Object> stringObjectMap = calculationServiceUtils.secondHandPriceControl(jsonString);
        return AjaxResult.success(stringObjectMap);
    }


}
